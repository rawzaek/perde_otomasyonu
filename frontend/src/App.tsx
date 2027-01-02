import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { EVE_GIDEN_YETKILER } from './api/sahaIsi.ts'
import { SIPARIS_GOREN_YETKILER } from './api/siparis.ts'
import KorumaliAlan from './bilesenler/KorumaliAlan.tsx'
import Yerlesim from './bilesenler/Yerlesim.tsx'
import OturumSaglayici from './oturum/OturumSaglayici.tsx'
import AnaSayfa from './sayfalar/AnaSayfa.tsx'
import BildirimlerSayfasi from './sayfalar/BildirimlerSayfasi.tsx'
import CalisanlarSayfasi from './sayfalar/CalisanlarSayfasi.tsx'
import DavetKoduSayfasi from './sayfalar/DavetKoduSayfasi.tsx'
import DikisIsleriSayfasi from './sayfalar/DikisIsleriSayfasi.tsx'
import DukkanEkleSayfasi from './sayfalar/DukkanEkleSayfasi.tsx'
import FabrikaListesiSayfasi from './sayfalar/FabrikaListesiSayfasi.tsx'
import FiyatListemSayfasi from './sayfalar/FiyatListemSayfasi.tsx'
import GirisSayfasi from './sayfalar/GirisSayfasi.tsx'
import HareketlerSayfasi from './sayfalar/HareketlerSayfasi.tsx'
import IslerimSayfasi from './sayfalar/IslerimSayfasi.tsx'
import KatalogSayfasi from './sayfalar/KatalogSayfasi.tsx'
import KayitSayfasi from './sayfalar/KayitSayfasi.tsx'
import MusteriSayfasi from './sayfalar/MusteriSayfasi.tsx'
import SiparisDetaySayfasi from './sayfalar/SiparisDetaySayfasi.tsx'
import SiparislerSayfasi from './sayfalar/SiparislerSayfasi.tsx'
import TerzilerSayfasi from './sayfalar/TerzilerSayfasi.tsx'
import TelegramSayfasi from './sayfalar/TelegramSayfasi.tsx'
import YeniSiparisSayfasi from './sayfalar/YeniSiparisSayfasi.tsx'
import YeniTadilatSayfasi from './sayfalar/YeniTadilatSayfasi.tsx'

// Rol ve yetki kuralları arka uçtaki @PreAuthorize kurallarıyla aynıdır.
// Uygulamanın kökü: oturum bağlamı + sayfa yönlendirmeleri (router).
// KorumaliAlan iç içe kullanılır: dıştaki giriş ister, içtekiler rol/yetki ister.
export default function App() {
  // OturumSaglayici: giriş yapan kullanıcı bilgisi bütün sayfalara buradan dağıtılır
  return (
    <OturumSaglayici>
      <BrowserRouter>
        <Routes>
          {/* Giriş gerektirmeyen sayfalar */}
          <Route path="giris" element={<GirisSayfasi />} />
          <Route path="kayit" element={<KayitSayfasi />} />

          {/* Bundan sonrası giriş ister; giriş yoksa /giris'e gönderilir */}
          <Route element={<KorumaliAlan />}>
            {/* Üst bar ve menülü ortak yerleşim; sayfalar içindeki Outlet'e çizilir */}
            <Route element={<Yerlesim />}>
              <Route index element={<AnaSayfa />} />
              {/* Herkes kendi bildirimlerini görür */}
              <Route path="bildirimler" element={<BildirimlerSayfasi />} />
              <Route element={<KorumaliAlan roller={['PATRON', 'ELEMAN']} yetki="SIPARIS_OLUSTURMA" />}>
                {/* Müşteri ekleme ve listeleme, müşterinin Telegram'ını bağlama */}
                <Route path="musteri" element={<MusteriSayfasi />} />
                <Route path="musteri/:id/telegram" element={<TelegramSayfasi />} />
              </Route>
              <Route element={<KorumaliAlan roller={['PATRON', 'ELEMAN']} yetki="SIPARIS_OLUSTURMA" />}>
                {/* Yeni sipariş (siparişler/:id kuralından önce yazılır ki 'yeni' bir id sanılmasın) */}
                <Route path="siparisler/yeni" element={<YeniSiparisSayfasi />} />
                <Route path="siparisler/tadilat" element={<YeniTadilatSayfasi />} />
              </Route>
              <Route element={<KorumaliAlan roller={['PATRON', 'ELEMAN']} yetki={SIPARIS_GOREN_YETKILER} />}>
                {/* Sipariş listesi ve sipariş detayı */}
                <Route path="siparisler" element={<SiparislerSayfasi />} />
                <Route path="siparisler/:id" element={<SiparisDetaySayfasi />} />
              </Route>
              <Route element={<KorumaliAlan roller={['ELEMAN']} yetki={EVE_GIDEN_YETKILER} />}>
                {/* Elemanın gideceği ölçü ve montajlar */}
                <Route path="islerim" element={<IslerimSayfasi />} />
              </Route>
              <Route element={<KorumaliAlan roller={['PATRON', 'ELEMAN']} yetki="FABRIKA_SIPARISI" />}>
                {/* Tedarikçilerden istenecek ürünler */}
                <Route path="fabrika" element={<FabrikaListesiSayfasi />} />
              </Route>
              <Route element={<KorumaliAlan roller={['PATRON']} />}>
                {/* Yalnız patronun ekranları */}
                <Route path="katalog" element={<KatalogSayfasi />} />
                <Route path="davet" element={<DavetKoduSayfasi />} />
                <Route path="calisanlar" element={<CalisanlarSayfasi />} />
                <Route path="terziler" element={<TerzilerSayfasi />} />
                <Route path="hareketler" element={<HareketlerSayfasi />} />
              </Route>
              <Route element={<KorumaliAlan roller={['TERZI']} />}>
                {/* Yalnız terzinin ekranları */}
                <Route path="dikis-isleri" element={<DikisIsleriSayfasi />} />
                <Route path="fiyat-listem" element={<FiyatListemSayfasi />} />
                <Route path="dukkan-ekle" element={<DukkanEkleSayfasi />} />
              </Route>
              {/* Bilinmeyen adresler ana sayfaya döner */}
              <Route path="*" element={<Navigate to="/" replace />} />
            </Route>
          </Route>
        </Routes>
      </BrowserRouter>
    </OturumSaglayici>
  )
}
