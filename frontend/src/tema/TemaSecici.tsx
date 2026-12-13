import { useEffect, useRef, useState } from 'react'
import { kayitliTema, TEMALAR, temaUygula, type TemaKodu } from './temalar.ts'

/** Üst bardaki "Tema" düğmesi; açılınca renk örnekleriyle temalar listelenir. */
export default function TemaSecici() {
  // Şu an seçili tema (ilk değer tarayıcıda saklanan tema)
  const [secili, setSecili] = useState<TemaKodu>(kayitliTema)
  // Açılır kutunun (details) kendisi; dışarı tıklanınca kapatmak için gerekir
  const kutu = useRef<HTMLDetailsElement>(null)

  // Dışarı tıklanınca ya da Esc'ye basılınca liste kapanır.
  useEffect(() => {
    // Esc tuşu ya da kutunun dışına tıklama gelirse kutuyu kapat
    const kapat = (e: Event) => {
      if (e instanceof KeyboardEvent ? e.key === 'Escape' : !kutu.current?.contains(e.target as Node)) {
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
      <summary>Tema</summary>
      <div className="tema-listesi" role="radiogroup" aria-label="Renk teması">
        {TEMALAR.map((t) => (
          <button
            key={t.kod}
            type="button"
            role="radio"
            aria-checked={secili === t.kod}
            className="tema-secenegi"
            onClick={() => sec(t.kod)}
          >
            {/* Temanın üç renginden küçük bir örnek */}
            <span className="tema-ornek" aria-hidden="true">
              {t.onizleme.map((renk) => (
                <span key={renk} style={{ background: renk }} />
              ))}
            </span>
            {t.ad}
          </button>
        ))}
      </div>
    </details>
  )
}
