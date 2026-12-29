import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { hataMesaji } from '../api/istemci.ts'
import { musteriListele, type MusteriResponse } from '../api/uyelik.ts'

/** Yeni sipariş ve tadilat formlarındaki müşteri ve adres seçimi; alanlarını MusteriSecimi çizer. */
export function useMusteriSecimi(hataBildir: (mesaj: string) => void) {
  const [parametreler] = useSearchParams()
  const [musteriler, setMusteriler] = useState<MusteriResponse[]>([])
  const [arama, setArama] = useState('')
  // Müşteriler sayfasından 'Sipariş aç' ile gelindiyse müşteri adresten (?musteri=) seçili gelir
  const [musteriId, setMusteriId] = useState(parametreler.get('musteri') ?? '')
  const [adresId, setAdresId] = useState('')

  // Arama yazıldıkça müşteri listesi kısa bir beklemeyle yenilenir.
  useEffect(() => {
    const z = window.setTimeout(() => {
      musteriListele(arama).then(setMusteriler).catch((e) => hataBildir(hataMesaji(e, 'Müşteriler yüklenemedi.')))
    }, 250)
    return () => window.clearTimeout(z)
  }, [arama, hataBildir])

  // Seçili müşterinin kendisi (adreslerini göstermek için)
  const musteri = musteriler.find((m) => String(m.id) === musteriId)
  // Müşterinin tek adresi varsa kendiliğinden seçili sayılır.
  const seciliAdres = adresId || (musteri?.adresler.length === 1 ? String(musteri.adresler[0].id) : '')

  return {
    musteriler, arama, setArama, musteriId, musteri, seciliAdres, setAdresId,
    musteriSec: (id: string) => { setMusteriId(id); setAdresId('') },
  }
}
