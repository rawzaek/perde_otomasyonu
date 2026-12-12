import { apiDelete, apiGet, apiPost, apiPut } from './istemci.ts'
import type { UrunAilesi } from './katalog.ts'
import type { AdresResponse, Yetki } from './uyelik.ts'

// Arka uçtaki com.java.perde.siparis DTO'larının karşılıkları.

// Siparişin durumları (arka uçtaki SiparisDurumKodu enum'u)
export type SiparisDurumKodu = 'TALEP_ALINDI' | 'OLCU_BEKLIYOR' | 'ONAY_BEKLIYOR' | 'TESLIM_EDILDI'
// Stor türü: zebrada kumaş iki kat gider. Jaluzide gönderilmez (null).
export type StorTuru = 'NORMAL' | 'ZEBRA'

/** GET /api/siparisler: patron, sipariş görüntüleme ya da ölçü yetkili eleman. */
export const SIPARIS_GOREN_YETKILER: Yetki[] = ['SIPARIS_GORUNTULEME', 'OLCU_GIRME_DUZENLEME']

/** Durumlar sırasıyla; her biri bir sonrakine geçmek için gereken yetkiyi ve düğme yazısını bilir. */
export const DURUMLAR: { kod: SiparisDurumKodu; ad: string; ilerletYetkisi: Yetki | null; ilerlet: string | null }[] = [
  { kod: 'TALEP_ALINDI', ad: 'Talep alındı', ilerletYetkisi: 'SIPARIS_OLUSTURMA', ilerlet: 'Ölçüye gönder' },
  { kod: 'OLCU_BEKLIYOR', ad: 'Ölçü bekliyor', ilerletYetkisi: 'OLCU_GIRME_DUZENLEME', ilerlet: 'Müşteri onayına gönder' },
  { kod: 'ONAY_BEKLIYOR', ad: 'Onay bekliyor', ilerletYetkisi: 'TESLIM_VE_MONTAJ', ilerlet: 'Teslim edildi olarak işaretle' },
  { kod: 'TESLIM_EDILDI', ad: 'Teslim edildi', ilerletYetkisi: null, ilerlet: null },
]
// Durum kodundan adını, gereken yetkiyi ve düğme yazısını bulur
export const durumBilgisi = (kod: SiparisDurumKodu) => DURUMLAR.find((d) => d.kod === kod)!

/** Kalem eklenip silinebilen durumlar (TalepAlindi, OlcuBekliyor). */
export const kalemDegisebilir = (d: SiparisDurumKodu) => d === 'TALEP_ALINDI' || d === 'OLCU_BEKLIYOR'

// Bir camın ölçüsü (cm). Korniş boy istemez, pile oranı yalnız kumaşlı üründe.
export type OlcuIstegi = { en: number; boy: number | null; pileOrani: number | null; camAciklamasi: string | null }
// Siparişe eklenecek bir ürün; her oda için sunucuda ayrı kalem açılır
export type SiparisKalemiIstegi = {
  urunTuruId: number
  katalogKalemiId: number
  odalar: string[]
  storTuru: StorTuru | null
  olculer: OlcuIstegi[]
}
// Yeni sipariş isteği: müşteri, adresi ve kalemler
export type SiparisOlusturRequest = { musteriId: number; adresId: number; kalemler: SiparisKalemiIstegi[] }

// Cevaptaki ölçü; kesinOlcu: evde alındıysa true, dükkanda söylenen tahminse false
export type OlcuResponse = OlcuIstegi & { id: number; kesinOlcu: boolean }
export type SiparisKalemiResponse = {
  id: number
  urunTuruId: number
  urunTuruAd: string
  aile: UrunAilesi
  katalogKalemiId: number
  katalogKalemiAd: string
  odaAdi: string
  storTuru: StorTuru | null
  kumasMetresi: number | null
  /** Alış, işçilik ve kâr yalnız patrona dolu gelir. */
  alisFiyati: number | null
  iscilikUcreti: number | null
  karTutari: number | null
  satisFiyati: number | null
  olculer: OlcuResponse[]
}
// Siparişin tamamı: başlık, adres, kalemler, ölçüler ve uyarılar
export type SiparisResponse = {
  id: number
  musteriId: number
  musteriAdSoyad: string
  adresId: number
  /** Siparişin adresi; ölçüye giden eleman müşteri kaydını göremese de buradan görür. */
  adres: AdresResponse
  durum: SiparisDurumKodu
  tahminiUcret: number | null
  olcuyuAlanId: number | null
  olcuyuAlanAdSoyad: string | null
  kalemler: SiparisKalemiResponse[]
  uyarilar: string[]
}
// Sipariş listesindeki bir satır
export type SiparisOzetResponse = {
  id: number
  musteriId: number
  musteriAdSoyad: string
  durum: SiparisDurumKodu
  tahminiUcret: number | null
  kalemSayisi: number
  olusturulmaZamani: string
}
// Durum ilerletme cevabı: hangi durumdan hangisine geçildi
export type SiparisDurumResponse = { siparisId: number; oncekiDurum: SiparisDurumKodu; yeniDurum: SiparisDurumKodu }

// Liste süzgeci: durum, müşteri adında arama, teslim edilenler (yalnız patron)
export type ListeFiltresi = { durum?: SiparisDurumKodu; musteri?: string; teslimEdilenler?: boolean }

// Bütün sipariş adreslerinin ortak başı
const S = '/siparisler'

// GET /api/siparisler — teslim edilenler varsayılan olarak gelmez (yalnız patron isteyebilir).
export function siparisListele(f: ListeFiltresi = {}) {
  const p = new URLSearchParams()
  if (f.durum) p.set('durum', f.durum)
  if (f.musteri?.trim()) p.set('musteri', f.musteri.trim())
  if (f.teslimEdilenler) p.set('teslimEdilenler', 'true')
  const q = p.toString()
  return apiGet<SiparisOzetResponse[]>(`${S}${q ? `?${q}` : ''}`)
}
// GET /api/siparisler/{id}: tek siparişin ayrıntısı
export const siparisGetir = (id: number) => apiGet<SiparisResponse>(`${S}/${id}`)
// POST /api/siparisler: yeni sipariş
export const siparisOlustur = (istek: SiparisOlusturRequest) => apiPost<SiparisResponse>(S, istek)
// PUT .../olculer: kalemin bütün ölçülerini evde alınanlarla değiştirir, fiyatı yeniden hesaplar
export const olculeriKaydet = (id: number, kalemId: number, olculer: OlcuIstegi[]) =>
  apiPut<SiparisResponse>(`${S}/${id}/kalemler/${kalemId}/olculer`, { olculer })
// POST .../kalemler: var olan siparişe kalem ekler
export const kalemEkle = (id: number, kalemler: SiparisKalemiIstegi[]) =>
  apiPost<SiparisResponse>(`${S}/${id}/kalemler`, { kalemler })
// DELETE .../kalemler/{kalemId}: kalemi ve ölçülerini siler (son kalem silinemez)
export const kalemSil = (id: number, kalemId: number) => apiDelete<SiparisResponse>(`${S}/${id}/kalemler/${kalemId}`)
// PUT .../durum/ilerlet: siparişi bir sonraki duruma geçirir (gövde yok)
export const durumIlerlet = (id: number) => apiPut<SiparisDurumResponse>(`${S}/${id}/durum/ilerlet`)
