// Kumaşın ekrandaki görünümü, katalogdaki adından çıkarılır; fotoğraf gerekmez.
// Adındaki renk sözcüğü rengi, dokuma sözcüğü deseni verir (ör. "Kadife Petrol" → petrol renkli kadife).

// Renk sözcükleri ve karşılıkları
const RENKLER: Record<string, string> = {
  krem: '#e8dcc3', beyaz: '#efede8', antrasit: '#454a53', bej: '#cbb695', petrol: '#14616d', kiremit: '#b8512c',
  gri: '#a7aab2', zümrüt: '#17694c', hardal: '#cc931c', pudra: '#dfa3a8', lacivert: '#24356a', vizon: '#9b8270',
  gümüş: '#bfc5ca', siyah: '#26262c', bordo: '#7c1f35', mavi: '#4a7fb5', yeşil: '#4c7a4a', lila: '#a897c4',
  kahve: '#6b4a34',
}

// Dokuma sözcükleri ve index.css'teki desen sınıfları. Sıra önemlidir: "Zebra Stor" önce zebra sayılır.
const DOKUMALAR: [sozcuk: string, sinif: string][] = [
  ['zebra', 'zebra'], ['jaluzi', 'jaluzi'], ['stor', 'stor'], ['keten', 'keten'], ['kadife', 'kadife'], ['tül', 'tul'],
  ['saten', 'saten'], ['jakar', 'jakar'], ['balıksırtı', 'baliksirti'], ['ray', 'ray'], ['rustik', 'ray'],
  ['korniş', 'ray'],
]

// Adında tanınan bir renk ya da dokuma geçmeyen kayıtlar için
const VARSAYILAN_RENK = '#b9b5ad'
const VARSAYILAN_DOKUMA = 'duz'

/**
 * Örnek çizilecek adı hazırlar. Ürün türü de eklenir ki adında dokuma geçmeyen kayıt türüne göre çizilsin
 * (ör. türü "Stor" olan "Krem 301" stor gibi görünür).
 */
export const ornekAdi = (ad: string, urunTuruAd: string) => `${ad} ${urunTuruAd}`

/** Kumaş ya da model adından rengi ve desen sınıfını bulur. */
export function kumasGorunumu(ad: string): { renk: string; dokuma: string } {
  const kucukAd = ad.toLocaleLowerCase('tr')
  const renkAdi = Object.keys(RENKLER).find((r) => kucukAd.includes(r))
  const dokuma = DOKUMALAR.find(([sozcuk]) => kucukAd.includes(sozcuk))
  return {
    renk: renkAdi ? RENKLER[renkAdi] : VARSAYILAN_RENK,
    dokuma: dokuma ? dokuma[1] : VARSAYILAN_DOKUMA,
  }
}
