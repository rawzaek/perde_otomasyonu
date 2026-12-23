import type { ReactNode } from 'react'
import KumasOrnegi from './KumasOrnegi.tsx'

// Duvarda yan yana görünen kumaşlar (yalnız süs; dükkanın kataloğuyla ilgisi yoktur)
const DUVAR_KUMASLARI = [
  'Kadife Petrol', 'Tül Krem', 'Jakar Zümrüt', 'Keten Kiremit', 'Saten Pudra',
  'Keten Bej', 'Balıksırtı Gri', 'Kadife Hardal', 'Tül Beyaz', 'Jakar Lacivert',
  'Jakar Bordo', 'Saten Vizon', 'Tül Lila', 'Kadife Zümrüt', 'Keten Gri',
]

/** Giriş ve kayıt ekranlarının ortak düzeni: solda kumaş duvarı, sağda form (telefonda alt alta). */
export default function KumasDuvari({ children }: { children: ReactNode }) {
  return (
    <div className="giris-duzeni">
      <div className="kumas-duvari">
        {DUVAR_KUMASLARI.map((ad) => <KumasOrnegi key={ad} ad={ad} duzKenar />)}
        <div className="yafta">
          <strong>Perde</strong>
          <p>Ölçüden teslimata, dükkanın bütün siparişleri.</p>
        </div>
      </div>
      <main className="giris-formu">{children}</main>
    </div>
  )
}
