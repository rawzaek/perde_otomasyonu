import { apiDelete, apiGet, apiPost, apiPut } from './istemci.ts'

// Arka uçtaki com.java.perde.bildirim DTO'larının karşılıkları.

// siparisId: bu kişinin açabileceği sipariş; yoksa null
export type Bildirim = { id: number; metin: string; siparisId: number | null; okundu: boolean; zaman: string }
// yapanAdi null ise işlemi bir kişi değil sistem yapmıştır
export type Hareket = {
  id: number; yapanAdi: string | null; aciklama: string; siparisId: number | null; musteriAdi: string | null; zaman: string
}
export type TelegramDurumu = { botHazir: boolean; bagli: boolean }
export type TelegramBaglantisi = { adres: string; gecerlilikBitisi: string }

// oncekiId verilirse ondan daha eski kayıtlar gelir ("Daha eskileri göster")
const sorgu = (oncekiId?: number) => (oncekiId ? `?oncekiId=${oncekiId}` : '')

// GET /api/bildirimler: yalnız giriş yapan kişinin bildirimleri, en yeni üstte
export const bildirimleriListele = (oncekiId?: number) =>
  apiGet<{ bildirimler: Bildirim[]; devamiVar: boolean }>(`/bildirimler${sorgu(oncekiId)}`)
export const okunmamisSayisi = () => apiGet<{ sayi: number }>('/bildirimler/okunmamis-sayisi')
export const bildirimOkundu = (id: number) => apiPut<void>(`/bildirimler/${id}/okundu`)
export const hepsiOkundu = () => apiPut<void>('/bildirimler/okundu')

// GET /api/sistem-hareketleri (yalnız patron): dükkanda kim ne yaptı, en yeni üstte
export const hareketleriListele = (oncekiId?: number) =>
  apiGet<{ hareketler: Hareket[]; devamiVar: boolean }>(`/sistem-hareketleri${sorgu(oncekiId)}`)

// /api/musteri/{id}/telegram (patron ya da SIPARIS_OLUSTURMA yetkili eleman)
export const telegramDurumu = (musteriId: number) => apiGet<TelegramDurumu>(`/musteri/${musteriId}/telegram`)
export const telegramBaglantisiOlustur = (musteriId: number) =>
  apiPost<TelegramBaglantisi>(`/musteri/${musteriId}/telegram`, undefined)
export const telegramKaldir = (musteriId: number) => apiDelete<void>(`/musteri/${musteriId}/telegram`)

// Zil ile bildirim sayfası bu olaylarla haberleşir: biri okununca zil, yenisi gelince sayfa yenilenir.
export const BILDIRIM_OKUNDU = 'perde:bildirim-okundu'
export const BILDIRIM_GELDI = 'perde:bildirim-geldi'
