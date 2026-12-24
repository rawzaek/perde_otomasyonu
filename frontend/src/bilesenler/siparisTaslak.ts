import type { KatalogSecim, SecimKalemi, UrunAilesi, UrunTuru } from '../api/katalog.ts'
import type { OlcuIstegi, SiparisKalemiIstegi, StorTuru } from '../api/siparis.ts'

// Sipariş formlarının taslak verisi.
// Girdiler metin olarak tutulur (virgüllü ondalık yazılabilsin), gönderirken sayıya çevrilir.

// Formdaki bir camın ölçüsü (metin hâlinde)
export type OlcuTaslagi = { en: string; boy: string; pileOrani: string; camAciklamasi: string }
// Formdaki bir kalem: seçimler id olarak metin, odalar virgüllü tek metin
export type KalemTaslagi = {
  urunTuruId: string
  katalogKalemiId: string
  odalar: string
  /** '' = jaluzi (stor türü yok) */
  storTuru: '' | StorTuru
  olculer: OlcuTaslagi[]
}

// Yeni satır/kalem eklerken kullanılan boş değerler
export const BOS_OLCU: OlcuTaslagi = { en: '', boy: '', pileOrani: '', camAciklamasi: '' }
export const BOS_KALEM: KalemTaslagi = { urunTuruId: '', katalogKalemiId: '', odalar: '', storTuru: '', olculer: [] }

// Metni sayıya çevirir: boşsa null, virgüllü ondalık da kabul edilir (2,5 → 2.5)
const sayi = (m: string) => (m.trim() === '' ? null : Number(m.trim().replace(',', '.')))

/** Ölçü taslağını isteğe çevirir. Korniş boy istemez, pile oranı yalnız kumaşlı üründe gider. */
export function olcuIstegi(o: OlcuTaslagi, aile: UrunAilesi | undefined): OlcuIstegi {
  return {
    en: sayi(o.en) ?? 0,
    boy: aile === 'METRELIK' ? null : sayi(o.boy),
    pileOrani: aile === 'KUMASLI' ? sayi(o.pileOrani) : null,
    camAciklamasi: o.camAciklamasi.trim() || null,
  }
}

// 'Salon, Yatak odası' metnini oda listesine çevirir; boş parçalar atılır
export const odaListesi = (m: string) =>
  m.split(',').map((o) => o.trim()).filter((o) => o !== '')

// Kalem taslağını arka ucun beklediği isteğe çevirir; ürün türünün ailesi katalogdan bulunur
export function kalemIstegi(k: KalemTaslagi, secim: KatalogSecim): SiparisKalemiIstegi {
  const aile = secim.urunTurleri.find((u) => String(u.id) === k.urunTuruId)?.aile
  return {
    urunTuruId: Number(k.urunTuruId),
    katalogKalemiId: Number(k.katalogKalemiId),
    odalar: odaListesi(k.odalar),
    // Stor türü yalnız mekanizmalı ailede gönderilir; boşsa jaluzi demektir
    storTuru: aile === 'MEKANIZMALI' && k.storTuru ? k.storTuru : null,
    olculer: k.olculer.map((o) => olcuIstegi(o, aile)),
  }
}

/** Ürün türünün ailesine göre seçilecek katalog listesi. */
export function katalogListesi(secim: KatalogSecim, urunTuru: UrunTuru | undefined): SecimKalemi[] {
  if (!urunTuru) return []
  if (urunTuru.aile === 'KUMASLI') return secim.kumaslar
  if (urunTuru.aile === 'METRELIK') return secim.kornisModelleri
  if (urunTuru.aile === 'MEKANIZMALI') return secim.storJaluziModelleri.filter((m) => m.urunTuruId === urunTuru.id)
  return []
}

/**
 * Taslaktaki ölçülere göre gereken kumaş metresi (en × pile, metre olarak). Yalnız kumaşlı üründe
 * anlamlıdır; eksik ya da hatalı ölçü varsa null döner. Fiyatı ve kesin metreyi arka uç hesaplar.
 */
export function gerekenKumas(k: KalemTaslagi, aile: UrunAilesi | undefined): number | null {
  if (aile !== 'KUMASLI' || k.olculer.length === 0) return null
  const toplam = k.olculer.reduce((t, o) => t + ((sayi(o.en) ?? NaN) / 100) * (sayi(o.pileOrani) ?? NaN), 0)
  return Number.isFinite(toplam) ? toplam : null
}
