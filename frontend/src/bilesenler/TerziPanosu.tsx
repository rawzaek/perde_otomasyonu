import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { hataMesaji } from '../api/istemci.ts'
import { HESAP_BIRIMI_ADI, tl } from '../api/katalog.ts'
import { anaListedenKopyala, eksikIsler, fiyatListelerim, type TerziFiyatListesi } from '../api/terziFiyat.ts'
import { useOturum } from '../oturum/baglam.ts'
import HataKutusu from './HataKutusu.tsx'
import Simge from './Simge.tsx'

// Fiyat özetinde gösterilen en fazla iş sayısı
const OZET_UZUNLUGU = 6

/** Terzinin ana sayfası: ilk adımlar, eksik fiyatlar, çalıştığı dükkanlar ve ana fiyat listesinin özeti. */
export default function TerziPanosu() {
  const { kullanici } = useOturum()
  // Ana liste ve dükkan listeleri; yüklenene kadar null
  const [listeler, setListeler] = useState<TerziFiyatListesi[] | null>(null)
  const [hata, setHata] = useState<string | null>(null)
  const [mesaj, setMesaj] = useState<string | null>(null)
  // Ana listeden kopyalanan dükkanın id'si; işlem yokken null
  const [kopyalanan, setKopyalanan] = useState<number | null>(null)
  // Bugünün yazılışı (ör. 24 Aralık Perşembe)
  const [bugun] = useState(() =>
    new Date().toLocaleDateString('tr-TR', { day: 'numeric', month: 'long', weekday: 'long' }))

  // Listeleri arka uçtan (yeniden) yükler
  const yukle = useCallback(
    () => fiyatListelerim().then(setListeler).catch((e) => setHata(hataMesaji(e, 'Fiyat listeleriniz yüklenemedi.'))),
    [],
  )
  useEffect(() => { yukle() }, [yukle])

  // Dükkanda olmayan işleri ana listeden ekler
  async function kopyala(dukkanId: number, dukkanAd: string | null, sayi: number) {
    setKopyalanan(dukkanId)
    setHata(null)
    setMesaj(null)
    try {
      await anaListedenKopyala(dukkanId)
      setMesaj(`${dukkanAd} listesine ${sayi} iş eklendi.`)
      await yukle()
    } catch (e) {
      setHata(hataMesaji(e, 'Ana listeden kopyalanamadı.'))
    } finally {
      setKopyalanan(null)
    }
  }

  const anaIsler = listeler?.find((l) => l.dukkanId === null)?.kalemler ?? []
  const dukkanlar = listeler?.filter((l) => l.dukkanId !== null) ?? []
  // Ana listedeki bazı işleri eksik olan dükkanlar
  const eksikler = dukkanlar
    .map((d) => ({ ...d, isler: eksikIsler(anaIsler, d.kalemler) }))
    .filter((d) => d.isler.length > 0)
  const fiyatVar = anaIsler.length > 0
  const dukkanVar = dukkanlar.length > 0

  return (
    <>
      <div className="sayfa-basligi">
        <div>
          <h1>Merhaba{kullanici?.gorunenAd ? `, ${kullanici.gorunenAd}` : ''}</h1>
          <p>Bugün {bugun}.{dukkanVar && ` ${dukkanlar.length} dükkanla çalışıyorsunuz.`}</p>
        </div>
        <div className="dugmeler">
          <Link to="/dukkan-ekle" className="dugme"><Simge ad="dukkan" />Dükkan ekle</Link>
          <Link to="/fiyat-listem?yeni=1" className="dugme ana"><Simge ad="arti" />Yeni iş ekle</Link>
        </div>
      </div>

      {mesaj && <p className="bildirim basari" role="status">{mesaj}</p>}
      <HataKutusu mesaj={hata} />
      {listeler === null && !hata && <p className="soluk">Yükleniyor…</p>}

      {listeler !== null && (
        <>
          {/* Yeni terzinin yapacakları; ikisi de bitince kaybolur */}
          {!(fiyatVar && dukkanVar) && (
            <section className="ilk-adimlar">
              <h2>İlk adımlar</h2>
              <ol>
                <Adim no={1} bitti={fiyatVar} baslik="Fiyatlarınızı girin" yol="/fiyat-listem?yeni=1" dugme="Fiyat ekle"
                  aciklama="Yaptığınız işleri ve birim fiyatlarını ana listenize yazın. Bağlandığınız dükkana kendiliğinden kopyalanır." />
                <Adim no={2} bitti={dukkanVar} baslik="Bir dükkana bağlanın" yol="/dukkan-ekle" dugme="Dükkan ekle"
                  aciklama="Patrondan aldığınız terzi kodunu girin." />
              </ol>
            </section>
          )}

          {/* Ana listede olup dükkanın listesinde olmayan işler */}
          {eksikler.map((d) => (
            <div key={d.dukkanId} className="bildirim uyari">
              <span>Ana listenizdeki {d.isler.length} iş {d.dukkanAd} listesinde yok: {d.isler.map((k) => k.ad).join(', ')}.</span>
              <button type="button" className="dugme kucuk" disabled={kopyalanan !== null}
                onClick={() => kopyala(d.dukkanId!, d.dukkanAd, d.isler.length)}>
                <Simge ad="kopya" />
                {kopyalanan === d.dukkanId ? 'Ekleniyor…' : 'Ana listeden ekle'}
              </button>
            </div>
          ))}

          {(dukkanVar || fiyatVar) && (
            <div className="iki-liste terzi-panosu">
              {dukkanVar && (
                <section>
                  <div className="liste-basligi"><h2>Dükkanlarım</h2></div>
                  <div className="dukkan-kartlari">
                    {dukkanlar.map((d) => (
                      <Link key={d.dukkanId} to={`/fiyat-listem?dukkan=${d.dukkanId}`}>
                        <span className="dukkan-adi">{d.dukkanAd}<Simge ad="sagOk" /></span>
                        <span>{d.kalemler.length === 0 ? 'Henüz fiyat yok' : `${d.kalemler.length} işin fiyatı var`}</span>
                      </Link>
                    ))}
                  </div>
                </section>
              )}
              {fiyatVar && (
                <section>
                  <div className="liste-basligi">
                    <h2>Fiyat listem</h2>
                    <Link to="/fiyat-listem">{anaIsler.length > OZET_UZUNLUGU ? `Tümü (${anaIsler.length})` : 'Listeyi aç'}</Link>
                  </div>
                  <ul>
                    {anaIsler.slice(0, OZET_UZUNLUGU).map((k) => (
                      <li key={k.id} className="fiyat-satiri">
                        <strong>{k.ad}</strong>
                        <span>{tl(k.birimFiyat)} <small>{HESAP_BIRIMI_ADI[k.hesapBirimi]}</small></span>
                      </li>
                    ))}
                  </ul>
                </section>
              )}
            </div>
          )}
        </>
      )}
    </>
  )
}

// İlk adımlardan biri: bittiyse işaretli görünür ve düğmesi kalkar
function Adim(p: { no: number; bitti: boolean; baslik: string; aciklama: string; yol: string; dugme: string }) {
  return (
    <li className={p.bitti ? 'bitti' : undefined}>
      <span className="adim-no" aria-hidden="true">{p.bitti ? <Simge ad="onay" /> : p.no}</span>
      <div>
        <strong>{p.baslik}</strong>
        <p className="soluk">{p.bitti ? 'Tamamlandı.' : p.aciklama}</p>
      </div>
      {!p.bitti && <Link to={p.yol} className="dugme kucuk">{p.dugme}</Link>}
    </li>
  )
}
