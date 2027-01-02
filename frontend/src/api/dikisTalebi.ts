import { apiDelete, apiGet, apiPost, apiPut } from './istemci.ts'
import type { SiparisResponse } from './siparis.ts'
import type { TerziFiyatKalemi } from './terziFiyat.ts'

// Arka uçtaki com.java.perde.uretim dikiş talebi DTO'larının karşılıkları.

export type DikisTalebiDurumKodu = 'BEKLIYOR' | 'KABUL_EDILDI' | 'TAMAMLANDI' | 'IPTAL_EDILDI'

// Dükkanın gördüğü talep; ucret yalnız patrona ve iş kabul edildikten sonra gelir
export type DikisTalebi = {
  id: number
  siparisId: number
  durum: DikisTalebiDurumKodu
  terziler: string[]
  kabulEdenAdSoyad: string | null
  kumasMetresi: number
  ucret: number | null
  gonderilmeZamani: string
  kabulZamani: string | null
  tamamlanmaZamani: string | null
}

export type DikisOlcusu = { id: number; en: number; boy: number | null; pileOrani: number | null; camAciklamasi: string | null }
export type DikilecekUrun = {
  id: number
  odaAdi: string
  urunTuruAd: string
  kumasAd: string
  kumasMetresi: number | null
  olculer: DikisOlcusu[]
  /** Yalnız tadilatta dolu. */
  aciklama: string | null
  islemler: { id: number; ad: string; adet: number; yeniOlcu: number | null }[]
}
// Terzinin gördüğü iş; eksikFiyatlar boş değilse (ör. ["Dikiş"]) ucret boştur ve iş kabul edilemez
export type DikisIsi = {
  id: number
  durum: DikisTalebiDurumKodu
  /** Yeni dikiş değil, müşterinin perdesinde değişiklik. */
  tadilat: boolean
  dukkanId: number
  dukkanAd: string
  musteriAd: string
  kumasMetresi: number
  /** Metre başı dikiş; tadilatta boş. */
  birimFiyat: number | null
  ucret: number | null
  eksikFiyatlar: string[]
  gonderilmeZamani: string
  kabulZamani: string | null
  tamamlanmaZamani: string | null
  urunler: DikilecekUrun[]
}

// GET /api/siparisler/{id}/dikis-talebi: siparişin geçerli talebi; hiç yoksa 204, yani null
export const dikisTalebiGetir = (siparisId: number) =>
  apiGet<DikisTalebi | undefined>(`/siparisler/${siparisId}/dikis-talebi`).then((t) => t ?? null)
// POST aynı adres: talebi seçilen terzilere gönderir
export const dikisTalebiGonder = (siparisId: number, terziIdler: number[]) =>
  apiPost<DikisTalebi>(`/siparisler/${siparisId}/dikis-talebi`, { terziIdler })
// DELETE aynı adres: kimse kabul etmediyse geri çeker
export const dikisTalebiGeriCek = (siparisId: number) => apiDelete<void>(`/siparisler/${siparisId}/dikis-talebi`)

// GET /api/terzi/dikis-isleri: terzinin alabileceği ve aldığı işler
export const dikisIslerim = () => apiGet<DikisIsi[]>('/terzi/dikis-isleri')
// Terzinin aldığı ve henüz bitirmediği işler. Dükkan en uzun süredir en eskisini beklediği için o başa gelir.
export const uzerindekiIsler = (isler: DikisIsi[]) =>
  isler.filter((i) => i.durum === 'KABUL_EDILDI')
    .sort((a, b) => Date.parse(a.gonderilmeZamani) - Date.parse(b.gonderilmeZamani) || a.id - b.id)
// PUT .../{id}/kabul: işi alır; ücret o anda sabitlenir
export const dikisKabulEt = (id: number) => apiPut<DikisIsi>(`/terzi/dikis-isleri/${id}/kabul`, undefined)
// PUT .../{id}/tamamla: dikiş bitti
export const dikisTamamla = (id: number) => apiPut<DikisIsi>(`/terzi/dikis-isleri/${id}/tamamla`, undefined)

/**
 * Terzinin bu siparişten alacağı ücret, kendi fiyat listesine göre; bir fiyatı bile eksikse null.
 * Arka uçtaki TerziUcretHesabi ile aynı kural: dikiş metreyle, tadilat işleri adetle çarpılır.
 */
export function terziUcreti(fiyatlar: TerziFiyatKalemi[], siparis: SiparisResponse): number | null {
  const birimFiyat = (ad: string, metreBasi: boolean) => fiyatlar.find((f) =>
    f.ad.toLocaleLowerCase('tr') === ad.toLocaleLowerCase('tr') && (f.hesapBirimi === 'METRE') === metreBasi)?.birimFiyat
  const isler = siparis.tadilat
    ? siparis.kalemler.filter((k) => k.tadilat?.perdeTuru === 'KUMAS').flatMap((k) => k.tadilat!.islemler)
        .map((i) => ({ fiyat: birimFiyat(i.ad, false), miktar: i.adet }))
    : siparis.kalemler.filter((k) => k.aile === 'KUMASLI')
        .map((k) => ({ fiyat: birimFiyat('Dikiş', true), miktar: k.kumasMetresi ?? 0 }))
  return isler.reduce<number | null>((t, i) => (t === null || i.fiyat === undefined ? null : t + i.fiyat * i.miktar), 0)
}
