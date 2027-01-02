import { apiDelete, apiPut } from './istemci.ts'
import type { SiparisDurumKodu, SiparisOzetResponse } from './siparis.ts'
import type { Yetki } from './uyelik.ts'

// Müşterinin evine gidilerek yapılan işler (arka uçtaki SahaIsiTuru enum'u)
export type SahaIsiTuru = 'OLCU' | 'MONTAJ'
// Bir işin randevusu ve gideni; belli olmayan alan null
export type SahaIsi = {
  tur: SahaIsiTuru
  randevuZamani: string | null
  gidenId: number | null
  gidenAdSoyad: string | null
}

/** İşin ekrandaki adı ve gidecek elemanda bulunması gereken yetki. */
export const SAHA_ISI: Record<SahaIsiTuru, { yere: string; yetki: Yetki }> = {
  OLCU: { yere: 'Ölçüye', yetki: 'OLCU_GIRME_DUZENLEME' },
  MONTAJ: { yere: 'Montaja', yetki: 'TESLIM_VE_MONTAJ' },
}

/** Müşterinin evine gidebilen elemanın yetkileri; biri varsa 'İşlerim' sayfasını görür. */
export const EVE_GIDEN_YETKILER: Yetki[] = Object.values(SAHA_ISI).map((i) => i.yetki)

/** Siparişin şu an beklediği ev işi; yoksa null (arka uçta durum sınıfları söyler). */
export const beklenenSahaIsi = (d: SiparisDurumKodu): SahaIsiTuru | null =>
  d === 'OLCU_BEKLIYOR' ? 'OLCU' : d === 'MONTAJ_BEKLIYOR' ? 'MONTAJ' : null

/** Randevuyu yazar: uzun '30 Aralık Çarşamba 14:00', kısa '30 Ara 14:00'. */
export const randevuYazisi = (zaman: string, kisa = false) =>
  new Date(zaman).toLocaleString('tr-TR', {
    day: 'numeric', month: kisa ? 'short' : 'long', weekday: kisa ? undefined : 'long', hour: '2-digit', minute: '2-digit',
  })

/** Sipariş listesindeki satır yazısı (ör. 'Ölçüye Ahmet Yılmaz gidiyor, 30 Ara 14:00'); eve gidilmeyen durumlarda null. */
export function sahaIsiOzeti(durum: SiparisDurumKodu, is: SahaIsi | null): string | null {
  const tur = beklenenSahaIsi(durum)
  if (!tur) return null
  const kim = is?.gidenAdSoyad ? `${SAHA_ISI[tur].yere} ${is.gidenAdSoyad} gidiyor` : `${SAHA_ISI[tur].yere} gidecek kişi belli değil`
  return is?.randevuZamani ? `${kim}, ${randevuYazisi(is.randevuZamani, true)}` : kim
}

// En yakın randevu başta, randevusuzlar sonda; eşitlikte eski sipariş önce gelir
const randevuSirasi = (a: SiparisOzetResponse, b: SiparisOzetResponse) => {
  const zaman = (s: SiparisOzetResponse) => (s.sahaIsi?.randevuZamani ? Date.parse(s.sahaIsi.randevuZamani) : Number.MAX_SAFE_INTEGER)
  return zaman(a) - zaman(b) || a.id - b.id
}

/** Bu çalışana verilen ya da onun üstlendiği ölçü ve montajlar, randevu sırasıyla. */
export const banaVerilenler = (siparisler: SiparisOzetResponse[], calisanId: number) =>
  siparisler.filter((s) => beklenenSahaIsi(s.durum) && s.sahaIsi?.gidenId === calisanId).sort(randevuSirasi)

/** Gidecek kişisi belli olmayan ve verilen yetkiyle yapılabilen ölçü ve montajlar, randevu sırasıyla. */
export const bostaOlanlar = (siparisler: SiparisOzetResponse[], yetkiVar: (yetki: Yetki) => boolean) =>
  siparisler.filter((s) => {
    const tur = beklenenSahaIsi(s.durum)
    return tur !== null && (s.sahaIsi?.gidenId ?? null) === null && yetkiVar(SAHA_ISI[tur].yetki)
  }).sort(randevuSirasi)

// Hepsi /api/siparisler/{id}/saha-isleri/{tur}/... altındadır ve işin yeni hâlini döner
const adres = (siparisId: number, tur: SahaIsiTuru) => `/siparisler/${siparisId}/saha-isleri/${tur}`
// Randevu: patron ya da RANDEVU_OLUSTURMA yetkili eleman
export const randevuVer = (siparisId: number, tur: SahaIsiTuru, zaman: string) =>
  apiPut<SahaIsi>(`${adres(siparisId, tur)}/randevu`, { zaman })
export const randevuKaldir = (siparisId: number, tur: SahaIsiTuru) => apiDelete<SahaIsi>(`${adres(siparisId, tur)}/randevu`)
// 'Ben gidiyorum': IS_USTLENME yetkili eleman
export const isiUstlen = (siparisId: number, tur: SahaIsiTuru) => apiPut<SahaIsi>(`${adres(siparisId, tur)}/ustlen`)
// Gideni seçme yalnız patron; bırakma giden kişi ya da patron
export const gideniSec = (siparisId: number, tur: SahaIsiTuru, calisanId: number) =>
  apiPut<SahaIsi>(`${adres(siparisId, tur)}/giden`, { calisanId })
export const isiBirak = (siparisId: number, tur: SahaIsiTuru) => apiDelete<SahaIsi>(`${adres(siparisId, tur)}/giden`)
