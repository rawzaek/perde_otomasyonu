import { apiDelete, apiDosya, apiGet, apiPost, apiPut } from './istemci.ts'

// Arka uçtaki com.java.perde.katalog DTO'larının birebir karşılıkları.
// Seçim listesi ve fotoğraf görme dışındaki katalog uçları yalnız patrona açık; dükkan token'dan okunur, adreste yoktur.

// Ürün aileleri: fiyatın nasıl hesaplanacağını ve hangi katalogdan seçileceğini belirler
export type UrunAilesi = 'KUMASLI' | 'MEKANIZMALI' | 'METRELIK' | 'TADILAT'
// Dahili fiyatın neyle çarpıldığı (metre, perde, düğme, adet)
export type HesapBirimi = 'METRE' | 'PERDE' | 'DUGME' | 'ADET'
// Kâr kuralının birimi (metre ya da metrekare)
export type KarBirimi = 'METRE' | 'METREKARE'

// Seçim kutularında ve listelerde görünen adlar
export const AILE_ADI: Record<UrunAilesi, string> = {
  KUMASLI: 'Kumaşlı (tül, fon, güneşlik)',
  MEKANIZMALI: 'Mekanizmalı (stor, jaluzi)',
  METRELIK: 'Metrelik (korniş)',
  TADILAT: 'Tadilat',
}

export const HESAP_BIRIMI_ADI: Record<HesapBirimi, string> = {
  METRE: 'metre başı',
  PERDE: 'perde başı',
  DUGME: 'düğme başı',
  ADET: 'adet başı',
}

export const KAR_BIRIMI_ADI: Record<KarBirimi, string> = { METRE: 'metre başı', METREKARE: 'm² başı' }

// Katalog kayıtlarının tipleri (arka uç cevaplarıyla aynı alanlar)
export type Tedarikci = { id: number; ad: string; telefon: string }
export type UrunTuru = { id: number; ad: string; aile: UrunAilesi }
// gorselVar: fotoğrafı yüklenmiş mi
export type Kumas = {
  id: number; kod: string; ad: string; fiyat: number; tedarikciId: number; tedarikciAd: string; gorselVar: boolean
}
export type KornisModeli = Kumas
export type StorJaluziModeli = Kumas & { urunTuruId: number; urunTuruAd: string }
export type KornisTipi = { id: number; kod: string; ad: string; hazirMi: boolean }
export type DahiliFiyatKalemi = { id: number; ad: string; birimFiyat: number; hesapBirimi: HesapBirimi }
export type KarKurali = { id: number; urunTuruId: number; urunTuruAd: string; birim: KarBirimi; tutar: number }

/** Sipariş formu için fiyatsız seçim listesi (GET /api/katalog/secim). Elemana da açık. */
export type SecimKalemi = { id: number; kod: string; ad: string; urunTuruId: number | null; gorselVar: boolean }
export type KatalogSecim = {
  urunTurleri: UrunTuru[]
  kumaslar: SecimKalemi[]
  storJaluziModelleri: SecimKalemi[]
  kornisModelleri: SecimKalemi[]
}

// Bütün katalog adreslerinin ortak başı
const K = '/katalog'

// Sipariş formunun ihtiyacı olan bütün seçim listeleri tek istekte
export const katalogSecim = () => apiGet<KatalogSecim>(`${K}/secim`)

/** Listeleme + ekleme (+ varsa güncelleme) uçları olan bir katalog kaynağı. */
function kaynak<T>(yol: string, guncellenebilir: boolean) {
  return {
    listele: () => apiGet<T[]>(`${K}${yol}`),
    ekle: (veri: unknown) => apiPost<T>(`${K}${yol}`, veri),
    guncelle: guncellenebilir ? (id: number, veri: unknown) => apiPut<T>(`${K}${yol}/${id}`, veri) : undefined,
  }
}

// Her katalog bölümü için listele/ekle (/güncelle) fonksiyonları
export const tedarikciler = kaynak<Tedarikci>('/tedarikciler', false)
export const urunTurleri = kaynak<UrunTuru>('/urun-turleri', false)
export const kumaslar = kaynak<Kumas>('/kumaslar', true)
export const kornisModelleri = kaynak<KornisModeli>('/kornis-modelleri', true)
export const storJaluziModelleri = kaynak<StorJaluziModeli>('/stor-jaluzi-modelleri', true)
export const kornisTipleri = kaynak<KornisTipi>('/kornis-tipleri', false)
export const dahiliFiyatlar = kaynak<DahiliFiyatKalemi>('/dahili-fiyatlar', true)

// Fotoğrafın boyu: listelerde küçük, düzenlerken büyük
export type GorselBoyutu = 'KUCUK' | 'BUYUK'
// Fotoğrafı olabilen katalog bölümleri (adresteki adlarıyla)
export type GorselBolumu = 'kumaslar' | 'stor-jaluzi-modelleri' | 'kornis-modelleri'

const gorselYolu = (bolum: GorselBolumu, id: number) => `${K}/${bolum}/${id}/gorsel`

// Katalog fotoğrafı: yükleme ve silme patrona, görme sipariş formunu kullanan elemana da açık
export const katalogGorseli = {
  getir: (bolum: GorselBolumu, id: number, boyut: GorselBoyutu) => apiDosya(`${gorselYolu(bolum, id)}?boyut=${boyut}`),
  kaydet: (bolum: GorselBolumu, id: number, gorsel: { buyuk: Blob; kucuk: Blob }) => {
    const govde = new FormData()
    govde.append('buyuk', gorsel.buyuk, 'buyuk.jpg')
    govde.append('kucuk', gorsel.kucuk, 'kucuk.jpg')
    return apiPut<void>(gorselYolu(bolum, id), govde)
  },
  sil: (bolum: GorselBolumu, id: number) => apiDelete<void>(gorselYolu(bolum, id)),
}

// Kâr kuralı ürün türü başına tektir: PUT ile eklenir ya da güncellenir.
export const karKurallari = {
  listele: () => apiGet<KarKurali[]>(`${K}/kar-kurallari`),
  kaydet: (urunTuruId: number, veri: unknown) => apiPut<KarKurali>(`${K}/kar-kurallari/${urunTuruId}`, veri),
}

// Sayıyı Türkçe biçimde TL olarak yazar (ör. 1.250,5 TL); boşsa uzun çizgi.
// \u00a0: satır sonunda "TL" sayıdan ayrılmasın diye bölünmeyen boşluk
export const tl = (n: number | null | undefined) =>
  n == null ? '—' : n.toLocaleString('tr-TR', { minimumFractionDigits: 0, maximumFractionDigits: 2 }) + '\u00a0TL'
