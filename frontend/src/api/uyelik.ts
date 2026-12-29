import { apiGet, apiPost, apiPut } from './istemci.ts'

// Arka uçtaki com.java.perde.uyelik DTO'larının birebir karşılıkları.

// Kullanıcı rolleri (token'daki 'rol' alanı)
export type Rol = 'PATRON' | 'ELEMAN' | 'TERZI'
// Davet kodu kimin için üretilir
export type DavetTuru = 'ELEMAN' | 'TERZI'

// Elemanın yetkileri (arka uçtaki Yetki enum'u ile aynı adlar)
export type Yetki =
  | 'SIPARIS_OLUSTURMA' | 'SIPARIS_GORUNTULEME' | 'MUSTERI_FIYAT_ONAYI' | 'TAKSIT_SECENEGI_UYGULAMA'
  | 'ODEME_ALMA' | 'TAKSIT_TAHSILATI' | 'OLCU_GIRME_DUZENLEME' | 'RANDEVU_OLUSTURMA' | 'IS_USTLENME'
  | 'URUN_DURUMU_GUNCELLEME' | 'TESLIM_VE_MONTAJ' | 'FABRIKA_SIPARISI' | 'SIPARIS_IPTAL'

/**
 * Elemana verilebilecek yetkiler (enums/Yetki.java) ve ekranda görünen adları.
 * FABRIKA_SIPARISI arka uçta var ama henüz bir ekranı açmıyor; bu yüzden listelenmez.
 */
export const YETKILER: { kod: Yetki; ad: string }[] = [
  { kod: 'SIPARIS_OLUSTURMA', ad: 'Sipariş oluşturma (müşteri kaydı dahil)' },
  { kod: 'SIPARIS_GORUNTULEME', ad: 'Siparişleri görme' },
  { kod: 'MUSTERI_FIYAT_ONAYI', ad: 'Müşteri fiyat onayı' },
  { kod: 'TAKSIT_SECENEGI_UYGULAMA', ad: 'Taksit seçeneği uygulama' },
  { kod: 'ODEME_ALMA', ad: 'Ödeme alma' },
  { kod: 'TAKSIT_TAHSILATI', ad: 'Taksit tahsilatı' },
  { kod: 'OLCU_GIRME_DUZENLEME', ad: 'Ölçü girme / düzenleme' },
  { kod: 'RANDEVU_OLUSTURMA', ad: 'Randevu verme (ölçü ve montaj)' },
  { kod: 'IS_USTLENME', ad: 'İş üstlenme (ölçü ya da montaj yetkisiyle)' },
  { kod: 'URUN_DURUMU_GUNCELLEME', ad: 'Ürün durumu güncelleme' },
  { kod: 'TESLIM_VE_MONTAJ', ad: 'Teslim ve montaj' },
  { kod: 'SIPARIS_IPTAL', ad: 'Sipariş iptali' },
]

// Rollerin ekranda görünen adları
export const ROL_ADI: Record<Rol, string> = { PATRON: 'Patron', ELEMAN: 'Eleman', TERZI: 'Terzi' }

// Giriş cevabı: token ve geçerlilik süresi (saniye)
export type GirisResponse = { token: string; sureSaniye: number }

// Üç kayıt türünde ortak olan kişi bilgileri
export type KisiBilgileri = { ad: string; soyad: string; telefon: string; eposta: string; sifre: string }

// Kayıt cevapları (oluşan kişinin bilgileri)
export type PatronResponse = {
  id: number; ad: string; soyad: string; telefon: string; eposta: string; dukkanId: number; dukkanAd: string
}
// aktif: false ise patron elemanın girişini kapatmıştır
export type ElemanResponse = PatronResponse & { yetkiler: Yetki[]; aktif: boolean }
export type TerziResponse = { id: number; ad: string; soyad: string; telefon: string; eposta: string }

export type DavetKoduResponse = { kod: string; tur: DavetTuru; yetkiler: Yetki[]; gecerlilikBitisi: string }
export type DukkanaBaglanmaResponse = { dukkanId: number; dukkanAd: string }

// Müşteri kaydı: müşteri bilgileri + bir ya da daha çok adres
export type AdresRequest = { baslik: string; il: string; ilce: string; mahalle: string; acikAdres: string }
export type MusteriKaydiRequest = {
  ad: string; soyad: string; telefon: string; meslek: string; adresler: AdresRequest[]
}
export type AdresResponse = AdresRequest & { id: number }
// Kaydedilen müşteri; gorunenAd: meslek varsa 'Doktor Ayşe', yoksa 'Ayşe Yılmaz'
export type MusteriResponse = {
  id: number; ad: string; soyad: string; telefon: string; meslek: string | null
  gorunenAd: string; dukkanId: number; adresler: AdresResponse[]
}

// POST /api/giris
export const giris = (eposta: string, sifre: string) => apiPost<GirisResponse>('/giris', { eposta, sifre })

// POST /api/kayit/... — kayıt token döndürmez; ekran ardından giriş yapar.
export const dukkanOlustur = (dukkanAd: string, kisi: KisiBilgileri) =>
  apiPost<PatronResponse>('/kayit/dukkan', { dukkanAd, ...kisi })
export const davetleKatil = (kod: string, kisi: KisiBilgileri) =>
  apiPost<ElemanResponse>('/kayit/katil', { kod, ...kisi })
export const terziKayit = (kisi: KisiBilgileri) => apiPost<TerziResponse>('/kayit/terzi', kisi)

// POST /api/davet (yalnız patron)
export const davetKoduOlustur = (tur: DavetTuru, yetkiler: Yetki[]) =>
  apiPost<DavetKoduResponse>('/davet', { tur, yetkiler })

// /api/dukkan/elemanlar (yalnız patron): elemanları listeler, yetkilerini ve giriş iznini değiştirir
export const dukkaninElemanlari = () => apiGet<ElemanResponse[]>('/dukkan/elemanlar')
export const elemanYetkileri = (id: number, yetkiler: Yetki[]) =>
  apiPut<ElemanResponse>(`/dukkan/elemanlar/${id}/yetkiler`, { yetkiler })
export const elemanGirisIzni = (id: number, aktif: boolean) =>
  apiPut<ElemanResponse>(`/dukkan/elemanlar/${id}/giris-izni`, { aktif })

// POST /api/terzi/dukkan-ekle (yalnız terzi)
export const terziDukkanaBaglan = (kod: string) => apiPost<DukkanaBaglanmaResponse>('/terzi/dukkan-ekle', { kod })

// POST /api/musteri (patron ya da SIPARIS_OLUSTURMA yetkili eleman)
export const musteriOlustur = (istek: MusteriKaydiRequest) => apiPost<MusteriResponse>('/musteri', istek)

// GET /api/musteri?ad=... (patron ya da SIPARIS_OLUSTURMA yetkili eleman) — adresleriyle birlikte
export const musteriListele = (ad?: string) =>
  apiGet<MusteriResponse[]>(`/musteri${ad?.trim() ? `?ad=${encodeURIComponent(ad.trim())}` : ''}`)
// GET /api/musteri/{id}: tek müşteri, adresleriyle
export const musteriGetir = (id: number) => apiGet<MusteriResponse>(`/musteri/${id}`)

/** GET /api/ben: giriş yapan kişinin adı, rolü, dükkanı ve yetkileri. */
export type BenResponse = {
  id: number; ad: string; soyad: string; eposta: string; rol: Rol
  dukkanId: number | null; dukkanAd: string | null; yetkiler: Yetki[]
}
export const ben = () => apiGet<BenResponse>('/ben')
