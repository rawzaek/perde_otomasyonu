import { durumBilgisi, type SiparisDurumKodu } from '../api/siparis.ts'

// Teslimden önceki ortak adımlar
const ILK_ADIMLAR = ['TALEP_ALINDI', 'OLCU_BEKLIYOR', 'ONAY_BEKLIYOR', 'HAZIRLANIYOR'] as const

/**
 * Siparişin geçtiği altı adım ve şu ankinin sırası. Montaj ve dükkandan teslim aynı adımın iki seçeneğidir;
 * teslim şekli seçilene kadar o adım genel adıyla ("Teslim bekliyor") görünür. İptal edilmiş siparişte sira -1'dir.
 */
export function siparisAdimlari(durum: SiparisDurumKodu): { adlar: string[]; sira: number } {
  const teslimBekliyor = durum === 'MONTAJ_BEKLIYOR' || durum === 'DUKKANDAN_TESLIM_BEKLIYOR'
  const adlar = [
    ...ILK_ADIMLAR.map((kod) => durumBilgisi(kod).ad),
    teslimBekliyor ? durumBilgisi(durum).ad : 'Teslim bekliyor',
    durumBilgisi('TESLIM_EDILDI').ad,
  ]
  return { adlar, sira: adlar.indexOf(durumBilgisi(durum).ad) }
}
