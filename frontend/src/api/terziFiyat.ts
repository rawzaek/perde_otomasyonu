import { apiDelete, apiGet, apiPost, apiPut } from './istemci.ts'
import type { HesapBirimi } from './katalog.ts'

// Arka uçtaki com.java.perde.uretim DTO'larının karşılıkları: terzinin iş fiyatları.

// Listedeki bir iş (ör. dikiş, metresi 25 TL)
export type TerziFiyatKalemi = { id: number; ad: string; birimFiyat: number; hesapBirimi: HesapBirimi }
// Terzinin bir listesi; ana listede dükkan bilgileri boştur (null)
export type TerziFiyatListesi = { dukkanId: number | null; dukkanAd: string | null; kalemler: TerziFiyatKalemi[] }
// Patronun gördüğü terzi ve o terzinin bu dükkana özel fiyatları
export type DukkanTerzisi = { terziId: number; adSoyad: string; telefon: string; kalemler: TerziFiyatKalemi[] }

// GET /api/terzi/fiyat-listeleri: ilk sırada ana liste, sonra bağlı olunan dükkanlarınki
export const fiyatListelerim = () => apiGet<TerziFiyatListesi[]>('/terzi/fiyat-listeleri')
// POST /api/terzi/fiyat-kalemleri: dükkanın listesine iş ekler; dukkanId null ise ana listeye
export const fiyatEkle = (dukkanId: number | null, veri: unknown) =>
  apiPost<TerziFiyatKalemi>(`/terzi/fiyat-kalemleri${dukkanId === null ? '' : `?dukkanId=${dukkanId}`}`, veri)
// PUT .../{id}: işi günceller (hangi listedeyse yalnız orada)
export const fiyatGuncelle = (id: number, veri: unknown) => apiPut<TerziFiyatKalemi>(`/terzi/fiyat-kalemleri/${id}`, veri)
// DELETE .../{id}: işi siler
export const fiyatSil = (id: number) => apiDelete<void>(`/terzi/fiyat-kalemleri/${id}`)
// POST .../kopyala: ana listede olup dükkanınkinde olmayan işleri dükkana ekler (var olan fiyatlara dokunmaz)
export const anaListedenKopyala = (dukkanId: number) =>
  apiPost<TerziFiyatListesi>(`/terzi/dukkanlar/${dukkanId}/fiyat-listesi/kopyala`, undefined)

/** Ana listede olup dükkanın listesinde olmayan işler (kopyalama ucu da ada göre karşılaştırır). */
export const eksikIsler = (anaIsler: TerziFiyatKalemi[], dukkanIsleri: TerziFiyatKalemi[]) =>
  anaIsler.filter((a) => !dukkanIsleri.some((k) => k.ad === a.ad))

// GET /api/dukkan/terziler: patronun dükkanına bağlı terziler (yalnız görme)
export const dukkaninTerzileri = () => apiGet<DukkanTerzisi[]>('/dukkan/terziler')
