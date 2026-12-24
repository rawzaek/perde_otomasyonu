// Renk temaları. Seçim tarayıcıda saklanır; renklerin kendisi index.css'te [data-tema] bloklarındadır.
// Açık ve koyu görünüm ayrı bir tema değildir: her tema cihazın açık/koyu ayarına kendiliğinden uyar.

// Seçilebilen temaların kısa adları (index.css'teki data-tema değerleriyle aynı)
export type TemaKodu = 'petrol' | 'lacivert' | 'murdum' | 'komur' | 'civit'

/** renk: temanın ana rengi; seçicideki örnekte ve telefonun durum çubuğunda kullanılır. */
export const TEMALAR: { kod: TemaKodu; ad: string; renk: string }[] = [
  { kod: 'petrol', ad: 'Petrol', renk: '#12505a' },
  { kod: 'lacivert', ad: 'Füme lacivert', renk: '#26324a' },
  { kod: 'murdum', ad: 'Mürdüm', renk: '#4b2743' },
  { kod: 'komur', ad: 'Kömür', renk: '#2f2b29' },
  { kod: 'civit', ad: 'Çivit mavisi', renk: '#262f8f' },
]

// Seçilen temanın tarayıcıda (localStorage) saklandığı anahtar
const ANAHTAR = 'perde.tema'

// Koddan temanın adını ve rengini bulur
export const temaBilgisi = (kod: TemaKodu) => TEMALAR.find((t) => t.kod === kod)!

// Daha önce seçilen temayı okur; kayıt yoksa ya da artık olmayan bir temaysa (ör. eski 'krem') petrol döner.
export function kayitliTema(): TemaKodu {
  const kayitli = localStorage.getItem(ANAHTAR)
  return TEMALAR.find((t) => t.kod === kayitli)?.kod ?? 'petrol'
}

/** Temayı sayfaya uygular, saklar ve telefonun durum çubuğunu temanın ana rengine boyar. */
export function temaUygula(kod: TemaKodu) {
  // Seçimi sakla; sayfa yeniden açılınca aynı tema gelsin
  localStorage.setItem(ANAHTAR, kod)
  // <html data-tema="..."> özelliği değişince index.css'teki ilgili renk bloğu devreye girer
  document.documentElement.dataset.tema = kod
  document.querySelector('meta[name="theme-color"]')?.setAttribute('content', temaBilgisi(kod).renk)
}
