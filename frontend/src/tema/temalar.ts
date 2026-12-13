// Renk temaları. Seçim tarayıcıda saklanır; renklerin kendisi index.css'te [data-tema] bloklarındadır.

// Seçilebilen temaların kısa adları (index.css'teki data-tema değerleriyle aynı)
export type TemaKodu = 'krem' | 'fig' | 'vanilya' | 'cilek' | 'gece'

/** onizleme: seçicide gösterilen üç renk (ana renk, vurgu, sayfa zemini). */
export const TEMALAR: { kod: TemaKodu; ad: string; onizleme: [string, string, string] }[] = [
  { kod: 'krem', ad: 'Krem', onizleme: ['#3b2a20', '#c08a5b', '#f6f0e6'] },
  { kod: 'fig', ad: 'Fig Jam', onizleme: ['#613c4e', '#9fa764', '#eeede7'] },
  { kod: 'vanilya', ad: 'Vanilla Swirl', onizleme: ['#40222e', '#c0d6ed', '#fefae0'] },
  { kod: 'cilek', ad: 'Strawberry Matcha', onizleme: ['#0a3323', '#d3968c', '#f7f4d5'] },
  { kod: 'gece', ad: 'Gece modu', onizleme: ['#141318', '#d6a676', '#2a2731'] },
]

// Seçilen temanın tarayıcıda (localStorage) saklandığı anahtar
const ANAHTAR = 'perde.tema'

// Daha önce seçilen temayı okur; kayıt yoksa ya da tanınmayan bir değerse varsayılan krem döner.
export function kayitliTema(): TemaKodu {
  const t = localStorage.getItem(ANAHTAR)
  return TEMALAR.some((x) => x.kod === t) ? (t as TemaKodu) : 'krem'
}

/** Temayı sayfaya uygular, saklar ve telefonun durum çubuğu rengini sayfa zeminine eşitler. */
export function temaUygula(kod: TemaKodu) {
  // Seçimi sakla; sayfa yeniden açılınca aynı tema gelsin
  localStorage.setItem(ANAHTAR, kod)
  // <html data-tema="..."> özelliği değişince index.css'teki ilgili renk bloğu devreye girer
  document.documentElement.dataset.tema = kod
  // Gece modunda üst çubuk koyu olsun; diğerlerinde sayfa zemininin rengi
  const zemin = kod === 'gece' ? '#141318' : TEMALAR.find((t) => t.kod === kod)!.onizleme[2]
  document.querySelector('meta[name="theme-color"]')?.setAttribute('content', zemin)
}
