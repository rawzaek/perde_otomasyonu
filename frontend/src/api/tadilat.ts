import { apiGet, apiPost } from './istemci.ts'
import type { SiparisResponse } from './siparis.ts'

// Arka uçtaki tadilat DTO'larının karşılıkları. Hangi perdeye hangi işlemin yapılabildiğini arka uç söyler.

export type TadilatPerdeTuru = 'KUMAS' | 'STOR' | 'JALUZI'
export type TadilatIslemTuru =
  | 'EN_KISALTMA' | 'BOY_KISALTMA' | 'EKSIK_DUGME' | 'TARLATAN_DEGISIMI' | 'AKSAM_DEGISIMI' | 'IP_DEGISIMI'

// Formdaki bir işlem seçeneği; birimFiyat dahili fiyat listesinde yoksa boştur (null) ve işlem seçilemez
export type TadilatIslemSecenegi = {
  tur: TadilatIslemTuru
  ad: string
  olcuGerekir: boolean
  birlikteSecilemeyen: TadilatIslemTuru | null
  birimFiyat: number | null
}
export type TadilatSecenegi = { perdeTuru: TadilatPerdeTuru; ad: string; islemler: TadilatIslemSecenegi[] }

// Siparişteki tadilat kaleminin ayrıntısı
export type TadilatResponse = {
  perdeTuru: TadilatPerdeTuru
  aciklama: string | null
  islemler: {
    id: number; tur: TadilatIslemTuru; ad: string; adet: number; yeniOlcu: number | null; birimFiyat: number; tutar: number
  }[]
}

export type TadilatOlusturRequest = {
  musteriId: number
  adresId: number
  perdeler: {
    perdeTuru: TadilatPerdeTuru
    odaAdi: string
    aciklama: string | null
    islemler: { tur: TadilatIslemTuru; adet: number; yeniOlcu: number | null }[]
  }[]
}

// GET /api/siparisler/tadilat/secenekler: perde türleri, işlemler ve dükkanın fiyatları
export const tadilatSecenekleri = () => apiGet<TadilatSecenegi[]>('/siparisler/tadilat/secenekler')
// POST /api/siparisler/tadilat: sadece tadilat içeren sipariş; Onay bekliyor durumuyla başlar
export const tadilatOlustur = (istek: TadilatOlusturRequest) => apiPost<SiparisResponse>('/siparisler/tadilat', istek)
