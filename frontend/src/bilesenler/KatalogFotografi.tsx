import { useEffect, useRef, useState } from 'react'
import type { GorselBolumu, GorselBoyutu } from '../api/katalog.ts'
import { gorselAdresi } from './katalogGorselleri.ts'
import KumasOrnegi from './KumasOrnegi.tsx'

/**
 * Kumaşın, stor/jaluzi ya da korniş modelinin gerçek fotoğrafı. Fotoğraf gelene kadar ya da indirilemezse adından çizilen örnek görünür.
 * Fotoğraf ancak ekrana yaklaşınca indirilir; uzun katalogda hepsi birden istenmez.
 */
export default function KatalogFotografi({ bolum, id, ad, boyut = 'KUCUK' }: {
  bolum: GorselBolumu
  id: number
  ad: string
  boyut?: GorselBoyutu
}) {
  const kutu = useRef<HTMLSpanElement>(null)
  const [adres, setAdres] = useState<string | null>(null)

  useEffect(() => {
    let birakildi = false
    const gozcu = new IntersectionObserver((gorunenler) => {
      if (!gorunenler.some((g) => g.isIntersecting)) return
      gozcu.disconnect()
      gorselAdresi(bolum, id, boyut)
        .then((a) => { if (!birakildi) setAdres(a) })
        // İndirilemezse çizilen örnek kalır; adı yanında yazdığı için ayrıca hata gösterilmez
        .catch(() => {})
    }, { rootMargin: '200px' })
    if (kutu.current) gozcu.observe(kutu.current)
    return () => {
      birakildi = true
      gozcu.disconnect()
    }
  }, [bolum, id, boyut])

  return (
    // Yalnız görsel: adı yanında yazdığı için ekran okuyucular atlar
    <span ref={kutu} aria-hidden="true" className="kumas-ornegi fotografli tirtikli">
      {adres ? <img src={adres} alt="" /> : <KumasOrnegi ad={ad} duzKenar />}
    </span>
  )
}
