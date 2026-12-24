import { apiDelete, apiGet, apiPost, apiPut } from './istemci.ts'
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
}
// Terzinin gördüğü iş; terzi bu dükkana dikiş fiyatı girmediyse birimFiyat ve ucret boştur (null)
export type DikisIsi = {
  id: number
  durum: DikisTalebiDurumKodu
  dukkanId: number
  dukkanAd: string
  musteriAd: string
  kumasMetresi: number
  birimFiyat: number | null
  ucret: number | null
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
// PUT .../{id}/kabul: işi alır; ücret o anda sabitlenir
export const dikisKabulEt = (id: number) => apiPut<DikisIsi>(`/terzi/dikis-isleri/${id}/kabul`, undefined)
// PUT .../{id}/tamamla: dikiş bitti
export const dikisTamamla = (id: number) => apiPut<DikisIsi>(`/terzi/dikis-isleri/${id}/tamamla`, undefined)

/** Terzinin metre başı dikiş fiyatı (arka uç da "Dikiş" adlı, birimi metre olan işe bakar); yoksa null. */
export const dikisFiyati = (kalemler: TerziFiyatKalemi[]) =>
  kalemler.find((k) => k.ad.toLocaleLowerCase('tr') === 'dikiş' && k.hesapBirimi === 'METRE')?.birimFiyat ?? null
