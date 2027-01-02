import { apiGet, apiPut } from './istemci.ts'
import type { OlcuResponse, StorTuru } from './siparis.ts'

// Listedeki bir satır: hangi siparişin hangi odası için ne kadar
export type FabrikaKalemi = {
  kalemId: number
  siparisId: number
  musteriAdSoyad: string
  odaAdi: string
  urunTuruAd: string
  storTuru: StorTuru | null
  /** Yalnız kumaşlı üründe dolu. */
  kumasMetresi: number | null
  olculer: OlcuResponse[]
  /** Fabrikaya sipariş verildiği an; verilmediyse null. */
  siparisZamani: string | null
}
// Bir kumaş ya da model; kumaşta toplamMetre, stor, jaluzi ve kornişte adet dolu gelir
export type FabrikaUrunu = {
  kod: string
  ad: string
  toplamMetre: number | null
  adet: number | null
  kalemler: FabrikaKalemi[]
}
// Bir tedarikçiden istenecek (ya da istenmiş) ürünler
export type FabrikaListesi = {
  tedarikciId: number
  tedarikciAd: string
  tedarikciTelefon: string
  urunler: FabrikaUrunu[]
}

/** Günü ve ayı yazar (ör. '29 Aralık'). */
export const gunAy = (zaman: string) => new Date(zaman).toLocaleDateString('tr-TR', { day: 'numeric', month: 'long' })

// Hazırlanıyor durumundaki siparişlerin ürünleri; verilenler: siparişi verilmiş olanlar
export const fabrikaListesi = (verilenler: boolean) => apiGet<FabrikaListesi[]>(`/fabrika-listesi?verilenler=${verilenler}`)
// Seçilen kalemleri 'sipariş verildi' diye işaretler ya da işareti geri alır
export const fabrikaSiparisi = (kalemIdler: number[], verildi: boolean) =>
  apiPut<void>('/fabrika-listesi', { kalemIdler, verildi })
// Fabrikaya verildikten sonra siparişi iptal edilen, iptali fabrikaya henüz bildirilmemiş ürünler
export const fabrikaIptalleri = () => apiGet<FabrikaListesi[]>('/fabrika-listesi/iptaller')
// 'İptal fabrikaya bildirildi': kalemler iptal listesinden kalkar
export const fabrikaIptaliBildirildi = (kalemIdler: number[]) => apiPut<void>('/fabrika-listesi/iptaller', { kalemIdler })
