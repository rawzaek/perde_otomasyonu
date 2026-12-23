// Tüm arka uç çağrıları bu dosyadaki yardımcılardan geçer.
// Giriş yapılmışsa token "Authorization: Bearer ..." başlığıyla eklenir.
// İstekler aynı adrese (/api) gider; geliştirmede Vite bunları Spring Boot'a (localhost:8080) yönlendirir.
// (Arka uçta artık CORS ayarı da var, ama proxy ile tarayıcı izin sormaya gerek kalmaz.)

// Giriş token'ının tarayıcıda (localStorage) saklandığı anahtar
const TOKEN_ANAHTARI = 'perde.token'

// Saklanan token'ı okur; giriş yapılmamışsa null
export function tokenOku(): string | null {
  return localStorage.getItem(TOKEN_ANAHTARI)
}

// Token'ı saklar; null verilirse siler (çıkış)
export function tokenYaz(token: string | null) {
  if (token) localStorage.setItem(TOKEN_ANAHTARI, token)
  else localStorage.removeItem(TOKEN_ANAHTARI)
}

/**
 * Arka ucun hata gövdesi (HataCevabi):
 * { zaman, durum, mesaj, alanHatalari: { alan: mesaj } | null }
 */
export class ApiHatasi extends Error {
  readonly durumKodu: number
  readonly alanlar: Record<string, string>

  constructor(durumKodu: number, mesaj: string, alanlar: Record<string, string> = {}) {
    super(mesaj)
    this.durumKodu = durumKodu
    this.alanlar = alanlar
  }
}

// Token geçersiz ya da süresi dolmuşsa oturum bağlamı bu olayı dinleyip çıkış yapar.
export const OTURUM_DUSTU = 'perde:oturum-dustu'

// Ortak istek fonksiyonu: başlıkları ekler, isteği atar, hatayı ApiHatasi'na çevirir
async function gonder(yontem: string, yol: string, govde?: unknown): Promise<Response> {
  const basliklar: Record<string, string> = { Accept: 'application/json' }
  // Giriş yapılmışsa token her isteğe eklenir
  const token = tokenOku()
  if (token) basliklar.Authorization = `Bearer ${token}`
  // Dosya taşıyan gövde (FormData) olduğu gibi gider, başlığını tarayıcı yazar; diğerleri JSON olarak gönderilir
  const dosyali = govde instanceof FormData
  if (govde !== undefined && !dosyali) basliklar['Content-Type'] = 'application/json'

  let yanit: Response
  try {
    yanit = await fetch(`/api${yol}`, {
      method: yontem,
      headers: basliklar,
      body: govde === undefined ? undefined : dosyali ? govde : JSON.stringify(govde),
    })
  } catch {
    // fetch'in kendisi hata verirse arka uç kapalı ya da ağ yoktur
    throw new ApiHatasi(0, 'Sunucuya ulaşılamadı. Arka uç çalışıyor mu?')
  }

  if (!yanit.ok) {
    // Token reddedildi: oturumu kapatması için uygulamaya haber ver
    if (yanit.status === 401 && token) {
      window.dispatchEvent(new Event(OTURUM_DUSTU))
    }
    // Hata gövdesi JSON değilse (ör. boş) varsayılan mesaj kullanılır
    const detay = await yanit.json().catch(() => null)
    throw new ApiHatasi(
      yanit.status,
      detay?.mesaj ?? varsayilanMesaj(yanit.status),
      detay?.alanHatalari ?? {},
    )
  }
  return yanit
}

// Cevabı JSON olan istekler (dosya indirme dışında hepsi)
async function istek<T>(yontem: string, yol: string, govde?: unknown): Promise<T> {
  const yanit = await gonder(yontem, yol, govde)
  // 204: başarılı ama gövde yok
  if (yanit.status === 204) return undefined as T
  return (await yanit.json()) as T
}

// Arka uç mesaj göndermediğinde ekranda gösterilecek metin
function varsayilanMesaj(durum: number): string {
  if (durum === 401) return 'Oturumunuz kapandı, lütfen yeniden giriş yapın.'
  if (durum === 403) return 'Bu işlem için yetkiniz yok.'
  return `İstek başarısız (${durum}).`
}

// HTTP yöntemlerine göre kısa yardımcılar; T: beklenen cevap tipi
export const apiGet = <T>(yol: string) => istek<T>('GET', yol)
export const apiPost = <T>(yol: string, govde: unknown) => istek<T>('POST', yol, govde)
export const apiPut = <T>(yol: string, govde?: unknown) => istek<T>('PUT', yol, govde)
export const apiDelete = <T>(yol: string) => istek<T>('DELETE', yol)
// Dosya indirir (ör. kumaş fotoğrafı)
export const apiDosya = async (yol: string) => (await gonder('GET', yol)).blob()

/** Hata nesnesinden ekranda gösterilecek mesajı çıkarır. */
export const hataMesaji = (e: unknown, yedek = 'Bir hata oluştu.') =>
  e instanceof ApiHatasi ? e.message : yedek

/** Arka ucun alan hatalarını ("kalemler[0].odalar": "...") düz liste olarak verir. */
export const alanHatalariListesi = (e: unknown): string[] =>
  e instanceof ApiHatasi ? Object.values(e.alanlar) : []
