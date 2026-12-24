import { katalogGorseli, type GorselBolumu, type GorselBoyutu } from '../api/katalog.ts'

// Arka uç fotoğrafı yalnız token ile verir; <img src> token gönderemediği için fotoğraf istekle indirilir
// ve tarayıcıdaki geçici adresi (blob:) kullanılır. İndirilenler tekrar istenmesin diye burada tutulur.
const indirilenler = new Map<string, Promise<string>>()

const anahtar = (bolum: GorselBolumu, id: number, boyut: GorselBoyutu) => `${bolum}/${id}/${boyut}`

/** Fotoğrafın <img> içinde kullanılabilecek adresi; ilk istendiğinde indirilir. */
export function gorselAdresi(bolum: GorselBolumu, id: number, boyut: GorselBoyutu): Promise<string> {
  const a = anahtar(bolum, id, boyut)
  let adres = indirilenler.get(a)
  if (!adres) {
    adres = katalogGorseli.getir(bolum, id, boyut).then(URL.createObjectURL)
    indirilenler.set(a, adres)
    // İndirilemediyse unutulur, sonraki gösterimde yeniden denenir
    adres.catch(() => indirilenler.delete(a))
  }
  return adres
}

/** Fotoğraf değişince ya da silinince eski hâli unutulur. */
export function gorseliUnut(bolum: GorselBolumu, id: number) {
  for (const boyut of ['KUCUK', 'BUYUK'] as const) {
    const a = anahtar(bolum, id, boyut)
    indirilenler.get(a)?.then(URL.revokeObjectURL, () => {})
    indirilenler.delete(a)
  }
}
