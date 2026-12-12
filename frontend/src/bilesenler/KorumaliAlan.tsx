import { Navigate, Outlet, useLocation } from 'react-router-dom'
import type { Rol, Yetki } from '../api/uyelik.ts'
import { useOturum } from '../oturum/baglam.ts'

/**
 * Giriş yapılmamışsa giriş sayfasına, rol ya da yetki uymuyorsa ana sayfaya yönlendirir.
 * yetki verilirse: patron her zaman geçer, eleman token'daki yetkilere göre geçer (listede biri yeter).
 */
export default function KorumaliAlan({ roller, yetki }: { roller?: Rol[]; yetki?: Yetki | Yetki[] }) {
  const { kullanici, yetkiVar } = useOturum()
  // Girişten sonra geri dönülecek adres için şu anki sayfa
  const konum = useLocation()

  // Giriş yok: giriş sayfasına git, geldiği adresi de yanında götür
  if (!kullanici) return <Navigate to="/giris" replace state={{ geri: konum.pathname }} />
  // Rol uymuyor ya da gereken yetki yok: ana sayfaya dön
  if (roller && !roller.includes(kullanici.rol)) return <Navigate to="/" replace />
  if (yetki && !yetkiVar(yetki)) return <Navigate to="/" replace />
  // Her şey uygunsa içteki sayfayı çiz
  return <Outlet />
}
