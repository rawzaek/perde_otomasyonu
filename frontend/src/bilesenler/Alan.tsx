import type { InputHTMLAttributes } from 'react'

// Normal <input> özelliklerinin hepsi + etiket metni + varsa hata mesajı
type Ozellikler = InputHTMLAttributes<HTMLInputElement> & {
  etiket: string
  hata?: string
}

/** Etiketli form alanı; arka uçtan gelen alan hatasını altında gösterir. */
export default function Alan({ etiket, hata, id, ...girdi }: Ozellikler) {
  // Etiketi kutuya bağlamak için id; verilmezse name kullanılır
  const alanId = id ?? girdi.name
  return (
    <div className="alan">
      <label htmlFor={alanId}>{etiket}</label>
      {/* aria-invalid: hatalı alanı ekran okuyuculara ve stile bildirir */}
      <input id={alanId} aria-invalid={hata ? true : undefined} {...girdi} />
      {hata && <small className="alan-hatasi">{hata}</small>}
    </div>
  )
}
