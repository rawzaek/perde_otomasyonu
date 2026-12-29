import { NavLink, Outlet } from 'react-router-dom'
import { EVE_GIDEN_YETKILER } from '../api/sahaIsi.ts'
import { SIPARIS_GOREN_YETKILER } from '../api/siparis.ts'
import { ROL_ADI, type Rol, type Yetki } from '../api/uyelik.ts'
import { useOturum } from '../oturum/baglam.ts'
import TemaSecici from '../tema/TemaSecici.tsx'
import BildirimZili from './BildirimZili.tsx'
import Simge, { type SimgeAdi } from './Simge.tsx'

// Menüdeki bir bağlantı: hangi rol görür, hangi yetki gerekir (liste verilirse biri yeter).
// telefondaGizli: alt menüye sığmaz, telefonda bildirimler sayfasından açılır.
type MenuOgesi = {
  yol: string; ad: string; simge: SimgeAdi; roller?: Rol[]; yetki?: Yetki | Yetki[]; telefondaGizli?: boolean
}

// Menü yalnız arka uçta karşılığı olan ekranları içerir.
const menu: MenuOgesi[] = [
  { yol: '/', ad: 'Ana sayfa', simge: 'ev' },
  { yol: '/islerim', ad: 'İşlerim', simge: 'cetvel', roller: ['ELEMAN'], yetki: EVE_GIDEN_YETKILER },
  { yol: '/siparisler', ad: 'Siparişler', simge: 'fis', roller: ['PATRON', 'ELEMAN'], yetki: SIPARIS_GOREN_YETKILER },
  { yol: '/musteri', ad: 'Müşteriler', simge: 'kisiler', roller: ['PATRON', 'ELEMAN'], yetki: 'SIPARIS_OLUSTURMA' },
  { yol: '/fabrika', ad: 'Fabrika', simge: 'fabrika', roller: ['PATRON', 'ELEMAN'], yetki: 'FABRIKA_SIPARISI' },
  { yol: '/katalog', ad: 'Katalog', simge: 'kartela', roller: ['PATRON'] },
  { yol: '/calisanlar', ad: 'Çalışanlar', simge: 'kimlik', roller: ['PATRON'] },
  { yol: '/terziler', ad: 'Terziler', simge: 'cetvel', roller: ['PATRON'] },
  { yol: '/davet', ad: 'Davet kodu', simge: 'bilet', roller: ['PATRON'] },
  { yol: '/hareketler', ad: 'Hareketler', simge: 'gecmis', roller: ['PATRON'], telefondaGizli: true },
  { yol: '/dikis-isleri', ad: 'İşlerim', simge: 'cetvel', roller: ['TERZI'] },
  { yol: '/fiyat-listem', ad: 'Fiyat listem', simge: 'fis', roller: ['TERZI'] },
  { yol: '/dukkan-ekle', ad: 'Dükkan ekle', simge: 'dukkan', roller: ['TERZI'] },
]

// Giriş yapılmış sayfaların ortak çerçevesi: solda renkli menü sütunu, sağda içerik.
// Telefonda sütun üst çubuğa, menü ekranın altına iner.
export default function Yerlesim() {
  const { kullanici, cikisYap, yetkiVar } = useOturum()
  if (!kullanici) return null
  // Kullanıcının rolüne ve yetkilerine uyan menü bağlantıları
  const gorunenMenu = menu.filter(
    (m) => (!m.roller || m.roller.includes(kullanici.rol)) && (!m.yetki || yetkiVar(m.yetki)),
  )

  return (
    <div className="yerlesim">
      <header className="kenar-cubugu">
        <div className="marka">
          <strong>Perde</strong>
          <span>{kullanici.dukkanAd ?? ROL_ADI[kullanici.rol]}</span>
        </div>
        <nav className="menu" aria-label="Menü">
          {/* NavLink açık sayfanın bağlantısını işaretler; end: ana sayfa yalnız '/' adresinde seçili görünsün */}
          {gorunenMenu.map((m) => (
            <NavLink key={m.yol} to={m.yol} end={m.yol === '/'}
              className={({ isActive }) => `${isActive ? 'active' : ''} ${m.telefondaGizli ? 'telefonda-gizli' : ''}`}>
              <Simge ad={m.simge} />
              {m.ad}
            </NavLink>
          ))}
        </nav>
        {/* Giriş yapan kişi ve çıkış */}
        <div className="kisi">
          <strong>{kullanici.gorunenAd ?? kullanici.eposta}</strong>
          <span>{ROL_ADI[kullanici.rol]}</span>
          <button type="button" className="cikis" onClick={cikisYap}>
            <Simge ad="cikis" />
            Çıkış
          </button>
        </div>
      </header>
      <main className="icerik">
        <div className="ust-araclar">
          <BildirimZili />
          <TemaSecici />
        </div>
        {/* Seçilen sayfa buraya çizilir */}
        <Outlet />
      </main>
    </div>
  )
}
