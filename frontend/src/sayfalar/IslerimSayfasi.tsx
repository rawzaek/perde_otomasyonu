import { useEffect, useState } from 'react'
import { hataMesaji } from '../api/istemci.ts'
import { banaVerilenler, bostaOlanlar } from '../api/sahaIsi.ts'
import { siparisListele, type SiparisOzetResponse } from '../api/siparis.ts'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import SahaIsiKarti from '../bilesenler/SahaIsiKarti.tsx'
import { useOturum } from '../oturum/baglam.ts'

/**
 * Elemanın işleri: gideceği ölçü ve montajlar, altında henüz kimsenin almadıkları.
 * Ayrı bir uç yok, ikisi de sipariş listesinden ayrılır. İş, siparişin içindeki "Ben gidiyorum" düğmesiyle alınır.
 */
export default function IslerimSayfasi() {
  const { kullanici, yetkiVar } = useOturum()
  // Aktif siparişler; yüklenene kadar null
  const [siparisler, setSiparisler] = useState<SiparisOzetResponse[] | null>(null)
  const [hata, setHata] = useState<string | null>(null)

  useEffect(() => {
    siparisListele()
      .then(setSiparisler)
      .catch((e) => setHata(hataMesaji(e, 'İşleriniz yüklenemedi.')))
  }, [])

  if (!kullanici) return null
  const ustlenebilir = yetkiVar('IS_USTLENME')

  return (
    <section>
      <div className="sayfa-basligi">
        <div>
          <h1>İşlerim</h1>
          <p>Gideceğiniz ölçü ve montajlar, en yakın randevu başta. Siparişi açmak için karta basın.</p>
        </div>
      </div>

      <HataKutusu mesaj={hata} />
      {siparisler === null && !hata && <p className="soluk">Yükleniyor…</p>}

      {siparisler !== null && (
        <>
          <IsBolumu baslik="Bana verilenler" isler={banaVerilenler(siparisler, kullanici.id)}
            bos="Şu an üzerinizde iş yok. Patron size iş verince burada görünür." />
          {/* Üstlenme yetkisi olmayan eleman boştaki işi alamaz, bu bölümü görmez */}
          {ustlenebilir && (
            <IsBolumu baslik="Boşta olanlar" isler={bostaOlanlar(siparisler, yetkiVar)}
              aciklama="Almak için siparişi açıp “Ben gidiyorum” düğmesine basın."
              bos="Boşta iş yok." />
          )}
        </>
      )}
    </section>
  )
}

// Başlığı, sayısı ve kartlarıyla bir iş listesi
function IsBolumu(p: { baslik: string; isler: SiparisOzetResponse[]; bos: string; aciklama?: string }) {
  return (
    <section className="is-bolumu">
      <h2>{p.baslik} ({p.isler.length})</h2>
      {p.isler.length === 0 ? (
        <p className="soluk">{p.bos}</p>
      ) : (
        <>
          {p.aciklama && <p className="soluk is-aciklamasi">{p.aciklama}</p>}
          <div className="is-kartlari">
            {p.isler.map((s) => <SahaIsiKarti key={s.id} siparis={s} />)}
          </div>
        </>
      )}
    </section>
  )
}
