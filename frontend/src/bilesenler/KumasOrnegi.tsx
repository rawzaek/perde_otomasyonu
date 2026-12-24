import type { CSSProperties } from 'react'
import { kumasGorunumu } from './kumasGorunumu.ts'
import type { SiparisKumasi } from './useSiparisKumaslari.ts'

/** Kumaşın adından çizilen örnek parça. duzKenar verilmezse kenarları kartela gibi tırtıklıdır. */
export default function KumasOrnegi({ ad, duzKenar }: { ad: string; duzKenar?: boolean }) {
  const { renk, dokuma } = kumasGorunumu(ad)
  return (
    // Yalnız görsel: kumaşın adı yanında yazdığı için ekran okuyucular atlar
    <span aria-hidden="true" className={`kumas-ornegi dokuma-${dokuma}${duzKenar ? '' : ' tirtikli'}`}
      style={{ '--kumas-rengi': renk } as CSSProperties} />
  )
}

/** Yan yana en çok üç kumaş parçası; sipariş satırlarının başında durur. */
export function KumasSeridi({ kumaslar }: { kumaslar: SiparisKumasi[] | undefined }) {
  return (
    <span className="kumas-seridi">
      {/* Kumaşlar henüz bilinmiyorsa yer tutan sade bir parça çizilir */}
      {kumaslar?.length
        ? kumaslar.slice(0, 3).map((k) => <KumasOrnegi key={k.ad} ad={k.ornek} />)
        : <span className="kumas-bekliyor tirtikli" />}
    </span>
  )
}
