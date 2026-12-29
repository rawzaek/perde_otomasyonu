import { apiDelete, apiGet, apiPost, apiPut } from './istemci.ts'
import type { UrunAilesi } from './katalog.ts'
import type { SahaIsi } from './sahaIsi.ts'
import type { TadilatResponse } from './tadilat.ts'
import type { AdresResponse, Yetki } from './uyelik.ts'

// Arka uçtaki com.java.perde.siparis DTO'larının karşılıkları.

// Siparişin durumları (arka uçtaki SiparisDurumKodu enum'u)
export type SiparisDurumKodu =
  | 'TALEP_ALINDI' | 'OLCU_BEKLIYOR' | 'ONAY_BEKLIYOR' | 'HAZIRLANIYOR'
  | 'MONTAJ_BEKLIYOR' | 'DUKKANDAN_TESLIM_BEKLIYOR' | 'TESLIM_EDILDI' | 'IPTAL_EDILDI'
// Hazır ürün müşteriye nasıl ulaşacak; Hazırlanıyor durumundan çıkarken seçilir
export type TeslimSekli = 'MONTAJ' | 'DUKKANDAN_TESLIM'
// Stor türü: zebrada kumaş iki kat gider. Jaluzide gönderilmez (null).
export type StorTuru = 'NORMAL' | 'ZEBRA'
// Stor türünün ekranda görünen adı
export const STOR_ADI: Record<StorTuru, string> = { NORMAL: 'normal stor', ZEBRA: 'zebra stor' }

/** GET /api/siparisler: patron, görüntüleme yetkilisi ve sipariş üzerinde iş yapabilen eleman. */
export const SIPARIS_GOREN_YETKILER: Yetki[] = [
  'SIPARIS_GORUNTULEME', 'SIPARIS_OLUSTURMA', 'OLCU_GIRME_DUZENLEME', 'MUSTERI_FIYAT_ONAYI',
  'URUN_DURUMU_GUNCELLEME', 'TESLIM_VE_MONTAJ', 'SIPARIS_IPTAL', 'RANDEVU_OLUSTURMA', 'IS_USTLENME',
]

// Durumu ilerleten bir düğme; teslimSekli yalnız Hazırlanıyor durumundaki iki düğmede dolu
export type IlerletDugmesi = { yazi: string; teslimSekli?: TeslimSekli }

/** Durumlar sırasıyla; her biri bir sonrakine geçmek için gereken yetkiyi ve düğmelerini bilir. */
export const DURUMLAR: { kod: SiparisDurumKodu; ad: string; ilerletYetkisi: Yetki | null; ilerlet: IlerletDugmesi[] }[] = [
  { kod: 'TALEP_ALINDI', ad: 'Talep alındı', ilerletYetkisi: 'SIPARIS_OLUSTURMA', ilerlet: [{ yazi: 'Ölçüye gönder' }] },
  { kod: 'OLCU_BEKLIYOR', ad: 'Ölçü bekliyor', ilerletYetkisi: 'OLCU_GIRME_DUZENLEME', ilerlet: [{ yazi: 'Müşteri onayına gönder' }] },
  { kod: 'ONAY_BEKLIYOR', ad: 'Onay bekliyor', ilerletYetkisi: 'MUSTERI_FIYAT_ONAYI', ilerlet: [{ yazi: 'Müşteri fiyatı onayladı' }] },
  {
    kod: 'HAZIRLANIYOR', ad: 'Hazırlanıyor', ilerletYetkisi: 'URUN_DURUMU_GUNCELLEME',
    ilerlet: [
      { yazi: 'Hazır: montaja gidecek', teslimSekli: 'MONTAJ' },
      { yazi: 'Hazır: dükkandan alınacak', teslimSekli: 'DUKKANDAN_TESLIM' },
    ],
  },
  { kod: 'MONTAJ_BEKLIYOR', ad: 'Montaj bekliyor', ilerletYetkisi: 'TESLIM_VE_MONTAJ', ilerlet: [{ yazi: 'Montaj yapıldı, teslim edildi' }] },
  { kod: 'DUKKANDAN_TESLIM_BEKLIYOR', ad: 'Dükkandan teslim bekliyor', ilerletYetkisi: 'TESLIM_VE_MONTAJ', ilerlet: [{ yazi: 'Müşteriye teslim edildi' }] },
  { kod: 'TESLIM_EDILDI', ad: 'Teslim edildi', ilerletYetkisi: null, ilerlet: [] },
  { kod: 'IPTAL_EDILDI', ad: 'İptal edildi', ilerletYetkisi: null, ilerlet: [] },
]
// Durum kodundan adını, gereken yetkiyi ve düğme yazısını bulur
export const durumBilgisi = (kod: SiparisDurumKodu) => DURUMLAR.find((d) => d.kod === kod)!

/** İşi biten siparişler: ilerletilemez, iptal edilemez; elemana gösterilmez. */
export const bittiMi = (d: SiparisDurumKodu) => d === 'TESLIM_EDILDI' || d === 'IPTAL_EDILDI'

/** Kalem eklenip silinebilen durumlar (TalepAlindi, OlcuBekliyor). */
export const kalemDegisebilir = (d: SiparisDurumKodu) => d === 'TALEP_ALINDI' || d === 'OLCU_BEKLIYOR'
/** Ölçü girilebilen durumlar: müşteri fiyatı onaylayınca ölçü kilitlenir. */
export const olcuDegisebilir = (d: SiparisDurumKodu) => kalemDegisebilir(d) || d === 'ONAY_BEKLIYOR'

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
  /** Tadilatta katalogdan seçim yoktur: id boş, ad perdenin türüdür. */
  katalogKalemiId: number | null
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
  /** Yalnız tadilat kaleminde dolu. */
  tadilat: TadilatResponse | null
  /** Tedarikçiye sipariş verildiği an; verilmediyse null. */
  fabrikaSiparisZamani: string | null
  /** Sipariş iptal edildi ama fabrikaya henüz bildirilmedi. */
  fabrikaIptaliBekliyor: boolean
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
  /** Tadilat siparişi: Onay bekliyor durumuyla başlar, ölçüsü ve kalemleri sonradan değişmez. */
  tadilat: boolean
  /** Yalnız iptal edilmiş siparişte dolu. */
  iptalGerekcesi: string | null
  tahminiUcret: number | null
  olcuyuAlanId: number | null
  olcuyuAlanAdSoyad: string | null
  /** Ölçü ve montaj için randevu ve giden kişi; hiç girilmediyse boş liste. */
  sahaIsleri: SahaIsi[]
  kalemler: SiparisKalemiResponse[]
  uyarilar: string[]
}
// Sipariş listesindeki bir satır
export type SiparisOzetResponse = {
  id: number
  musteriId: number
  musteriAdSoyad: string
  durum: SiparisDurumKodu
  tadilat: boolean
  tahminiUcret: number | null
  kalemSayisi: number
  olusturulmaZamani: string
  /** Şu an beklenen ölçü ya da montaj; hiç girilmediyse null. */
  sahaIsi: SahaIsi | null
}
// Durum ilerletme cevabı: hangi durumdan hangisine geçildi
export type SiparisDurumResponse = { siparisId: number; oncekiDurum: SiparisDurumKodu; yeniDurum: SiparisDurumKodu }

// Liste süzgeci: durum, müşteri adında arama, teslim edilenler (yalnız patron)
export type ListeFiltresi = { durum?: SiparisDurumKodu; musteri?: string; teslimEdilenler?: boolean }

// Bütün sipariş adreslerinin ortak başı
const S = '/siparisler'

// GET /api/siparisler — teslim ve iptal edilenler varsayılan olarak gelmez (yalnız patron isteyebilir).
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
// PUT .../durum/ilerlet: siparişi bir sonraki duruma geçirir.
// beklenenDurum: ekranda görünen durum; sipariş bu arada değiştiyse arka uç 400 verir.
export const durumIlerlet = (id: number, beklenenDurum: SiparisDurumKodu, teslimSekli?: TeslimSekli) =>
  apiPut<SiparisDurumResponse>(`${S}/${id}/durum/ilerlet`, { beklenenDurum, teslimSekli: teslimSekli ?? null })
// PUT .../durum/iptal: siparişi gerekçesiyle iptal eder
export const siparisIptal = (id: number, gerekce: string) =>
  apiPut<SiparisDurumResponse>(`${S}/${id}/durum/iptal`, { gerekce })
