import { useEffect, useRef, useState } from 'react'
import { NavLink, useLocation } from 'react-router-dom'
import { BILDIRIM_GELDI, BILDIRIM_OKUNDU, okunmamisSayisi } from '../api/bildirim.ts'
import Simge from './Simge.tsx'

/** Sağ üstteki zil: okunmamış bildirim sayısını gösterir, basınca bildirimler sayfası açılır. */
export default function BildirimZili() {
  const [sayi, setSayi] = useState(0)
  // Önceki sayı; artmışsa yeni bildirim gelmiştir. İlk sayı gelene kadar null
  const onceki = useRef<number | null>(null)
  const { pathname } = useLocation()

  // Sayı sayfa değişince, bildirim okununca, uygulamaya dönünce ve 30 saniyede bir yenilenir
  useEffect(() => {
    let iptal = false
    const yenile = () => {
      // Uygulama arka plandaysa boşuna istek atılmaz
      if (document.hidden) return
      okunmamisSayisi()
        .then((c) => {
          if (iptal) return
          setSayi(c.sayi)
          if (onceki.current !== null && c.sayi > onceki.current) window.dispatchEvent(new Event(BILDIRIM_GELDI))
          onceki.current = c.sayi
        })
        // Zil yalnız yardımcıdır; sayı alınamazsa eskisi durur, sayfanın işi bozulmaz
        .catch(() => {})
    }
    yenile()
    const zamanlayici = window.setInterval(yenile, 30_000)
    window.addEventListener(BILDIRIM_OKUNDU, yenile)
    document.addEventListener('visibilitychange', yenile)
    return () => {
      iptal = true
      window.clearInterval(zamanlayici)
      window.removeEventListener(BILDIRIM_OKUNDU, yenile)
      document.removeEventListener('visibilitychange', yenile)
    }
  }, [pathname])

  return (
    <NavLink to="/bildirimler" className="bildirim-zili"
      aria-label={sayi > 0 ? `Bildirimler, ${sayi} okunmamış` : 'Bildirimler'}>
      <Simge ad="zil" />
      {sayi > 0 && <span className="zil-sayisi" aria-hidden="true">{sayi > 99 ? '99+' : sayi}</span>}
    </NavLink>
  )
}
