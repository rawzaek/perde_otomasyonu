import { useEffect, useRef, useState } from 'react'
import Simge from '../bilesenler/Simge.tsx'
import { kayitliTema, temaBilgisi, TEMALAR, temaUygula, type TemaKodu } from './temalar.ts'

/** Sayfanın sağ üstündeki "Tema" düğmesi; açılınca renk örnekleriyle temalar listelenir. */
export default function TemaSecici() {
  // Şu an seçili tema (ilk değer tarayıcıda saklanan tema)
  const [secili, setSecili] = useState<TemaKodu>(kayitliTema)
  // Açılır kutunun (details) kendisi; dışarı tıklanınca kapatmak için gerekir
  const kutu = useRef<HTMLDetailsElement>(null)

  // Dışarı tıklanınca ya da Esc'ye basılınca liste kapanır.
  useEffect(() => {
    // Esc tuşu ya da kutunun dışına tıklama gelirse kutuyu kapat
    const kapat = (olay: Event) => {
      if (olay instanceof KeyboardEvent ? olay.key === 'Escape' : !kutu.current?.contains(olay.target as Node)) {
        kutu.current?.removeAttribute('open')
      }
    }
    document.addEventListener('click', kapat)
    document.addEventListener('keydown', kapat)
    // Bileşen ekrandan kalkınca dinleyicileri kaldır
    return () => {
      document.removeEventListener('click', kapat)
      document.removeEventListener('keydown', kapat)
    }
  }, [])

  // Temayı sayfaya uygular ve seçili işaretini günceller
  function sec(kod: TemaKodu) {
    temaUygula(kod)
    setSecili(kod)
  }

  return (
    // details/summary: tıklayınca açılıp kapanan hazır HTML kutusu
    <details className="tema-secici" ref={kutu}>
      <summary>
        <span className="tema-ornek" style={{ background: temaBilgisi(secili).renk }} />
        Tema
      </summary>
      <div className="tema-listesi" role="group" aria-label="Renk teması">
        {TEMALAR.map((tema) => (
          <button
            key={tema.kod}
            type="button"
            aria-pressed={secili === tema.kod}
            className="tema-secenegi"
            onClick={() => sec(tema.kod)}
          >
            {/* Temanın ana renginden küçük bir örnek */}
            <span className="tema-ornek" style={{ background: tema.renk }} />
            {tema.ad}
            {secili === tema.kod && <Simge ad="onay" />}
          </button>
        ))}
      </div>
    </details>
  )
}
