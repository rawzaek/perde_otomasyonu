import { NavLink, Outlet } from 'react-router-dom'
import { SIPARIS_GOREN_YETKILER } from '../api/siparis.ts'
import { ROL_ADI, type Rol, type Yetki } from '../api/uyelik.ts'
import { useOturum } from '../oturum/baglam.ts'
import TemaSecici from '../tema/TemaSecici.tsx'

// Menüdeki bir bağlantı: hangi rol görür, hangi yetki gerekir (liste verilirse biri yeter)
type MenuOgesi = { yol: string; ad: string; roller?: Rol[]; yetki?: Yetki | Yetki[] }

// Menü yalnız arka uçta karşılığı olan ekranları içerir.
const menu: MenuOgesi[] = [
  { yol: '/', ad: 'Ana sayfa' },
  { yol: '/siparisler', ad: 'Siparişler', roller: ['PATRON', 'ELEMAN'], yetki: SIPARIS_GOREN_YETKILER },
  { yol: '/musteri', ad: 'Müşteriler', roller: ['PATRON', 'ELEMAN'], yetki: 'SIPARIS_OLUSTURMA' },
  { yol: '/katalog', ad: 'Katalog', roller: ['PATRON'] },
  { yol: '/davet', ad: 'Davet kodu', roller: ['PATRON'] },
  { yol: '/dukkan-ekle', ad: 'Dükkan ekle', roller: ['TERZI'] },
]

// Giriş yapılmış sayfaların ortak çerçevesi: üst bar, içerik alanı ve menü
export default function Yerlesim() {
  const { kullanici, cikisYap, yetkiVar } = useOturum()
  if (!kullanici) return null
  // Kullanıcının rolüne ve yetkilerine uyan menü bağlantıları
  const gorunenMenu = menu.filter(
    (m) => (!m.roller || m.roller.includes(kullanici.rol)) && (!m.yetki || yetkiVar(m.yetki)),
  )

  return (
    <div className="yerlesim">
      {/* Üst bar: logo, dükkan adı, tema seçici, kullanıcı adı ve çıkış */}
      <header className="ust-bar">
        <span className="logo">Perde</span>
        <span className="dukkan-adi">{kullanici.dukkanAd ?? ROL_ADI[kullanici.rol]}</span>
        <span className="kullanici">
          <TemaSecici />
          <span className="dukkan-adi kisi-adi">{kullanici.gorunenAd ?? kullanici.eposta}</span>
          <button type="button" className="baglanti-dugme" onClick={cikisYap}>
            Çıkış
          </button>
        </span>
      </header>
      {/* Seçilen sayfa buraya çizilir */}
      <main className="icerik">
        <Outlet />
      </main>
      {/* Telefonda altta, geniş ekranda solda duran menü */}
      <nav className="menu">
        {/* NavLink açık sayfanın bağlantısına 'active' sınıfı ekler; end: ana sayfa yalnız '/' adresinde seçili görünsün */}
        {gorunenMenu.map((m) => (
          <NavLink key={m.yol} to={m.yol} end={m.yol === '/'}>
            {m.ad}
          </NavLink>
        ))}
      </nav>
    </div>
  )
}
