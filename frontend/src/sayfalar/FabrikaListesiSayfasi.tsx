import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  fabrikaListesi, fabrikaSiparisi, gunAy, type FabrikaKalemi, type FabrikaListesi, type FabrikaUrunu,
} from '../api/fabrikaListesi.ts'
import { hataMesaji } from '../api/istemci.ts'
import { SIPARIS_GOREN_YETKILER, STOR_ADI } from '../api/siparis.ts'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import { useOturum } from '../oturum/baglam.ts'

// İki sekme: siparişi verilecekler ve verilmiş olanlar
const SEKMELER = [
  { ad: 'Verilecek', bos: 'Sipariş verilecek ürün yok. Müşteri fiyatı onaylayınca siparişin ürünleri buraya gelir.' },
  { ad: 'Verildi', bos: 'Fabrikadan beklenen ürün yok.' },
]

const sayi = (n: number) => n.toLocaleString('tr-TR')
const kalemIdleri = (urunler: FabrikaUrunu[]) => urunler.flatMap((u) => u.kalemler.map((k) => k.kalemId))

// Satırdaki miktar: kumaşta metre, diğerlerinde her camın ölçüsü (kornişte yalnız en)
const miktar = (k: FabrikaKalemi) =>
  k.kumasMetresi != null
    ? `${sayi(k.kumasMetresi)} m`
    : k.olculer.map((o) => (o.boy == null ? `${sayi(o.en)} cm` : `${sayi(o.en)} x ${sayi(o.boy)} cm`)).join(', ')

/**
 * Fabrika listesi: Hazırlanıyor durumundaki siparişlerin ürünleri, tedarikçiye göre toplanmış.
 * 'Sipariş verildi' işareti aynı ürünün iki kez istenmesini önler; siparişin ilerlemesini durdurmaz.
 */
export default function FabrikaListesiSayfasi() {
  const siparisGorur = useOturum().yetkiVar(SIPARIS_GOREN_YETKILER)
  // Sekmelerin listeleri [verilecek, verildi]; yüklenene kadar null
  const [listeler, setListeler] = useState<FabrikaListesi[][] | null>(null)
  const [sekme, setSekme] = useState(0)
  const [mesaj, setMesaj] = useState<string | null>(null)
  const [hata, setHata] = useState<string | null>(null)
  const [gonderiliyor, setGonderiliyor] = useState(false)

  const yukle = useCallback(
    () => Promise.all([fabrikaListesi(false), fabrikaListesi(true)]).then(setListeler)
      .catch((e) => setHata(hataMesaji(e, 'Fabrika listesi yüklenemedi.'))),
    [],
  )
  useEffect(() => { yukle() }, [yukle])

  // İşaretler ya da geri alır, sonra iki listeyi de yeniler
  async function isaretle(kalemIdler: number[], verildi: boolean, basari: string) {
    setGonderiliyor(true)
    setMesaj(null)
    setHata(null)
    try {
      await fabrikaSiparisi(kalemIdler, verildi)
      setMesaj(basari)
    } catch (e) {
      setHata(hataMesaji(e, 'Değişiklik kaydedilemedi.'))
    } finally {
      // Hata alınsa da yenilenir: başkası işaretlemiş ya da sipariş ilerlemiş olabilir
      await yukle()
      setGonderiliyor(false)
    }
  }
  const verildiYap = (urunler: FabrikaUrunu[], ad: string) =>
    isaretle(kalemIdleri(urunler), true, `${ad} için sipariş verildi. Yanlış bastıysanız Verildi sekmesinden geri alın.`)

  const gorunenler = listeler?.[sekme]

  return (
    <section>
      <div className="sayfa-basligi">
        <div>
          <h1>Fabrika listesi</h1>
          <p>Hazırlanan siparişler için tedarikçilerden istenecek ürünler. Aynı kumaşın metreleri toplanır.</p>
        </div>
      </div>

      <div className="sekmeler" role="group" aria-label="Fabrika siparişleri">
        {SEKMELER.map((s, i) => (
          <button key={s.ad} type="button" aria-pressed={i === sekme}
            onClick={() => { setSekme(i); setMesaj(null); setHata(null) }}>
            {s.ad} ({listeler?.[i].reduce((toplam, t) => toplam + t.urunler.length, 0) ?? 0})
          </button>
        ))}
      </div>

      {mesaj && <p className="bildirim basari" role="status">{mesaj}</p>}
      <HataKutusu mesaj={hata} />
      {!listeler && !hata && <p className="soluk">Yükleniyor…</p>}
      {gorunenler?.length === 0 && <p className="soluk">{SEKMELER[sekme].bos}</p>}

      <div className="terziler">
        {gorunenler?.map((t) => (
          <article key={t.tedarikciId} className="fabrika-karti">
            <div className="kalem-basligi">
              <h2>{t.tedarikciAd}</h2>
              <a href={`tel:${t.tedarikciTelefon}`}>{t.tedarikciTelefon}</a>
            </div>
            {t.urunler.map((u) => (
              // Farklı türde iki ürünün kodu aynı olabilir; ilk kalemin numarası hiç tekrarlanmaz
              <div key={u.kalemler[0].kalemId}>
                <div className="kalem-basligi">
                  <h3>{u.ad} <small>{u.kod}</small></h3>
                  <strong>{u.toplamMetre != null ? `${sayi(u.toplamMetre)} m` : `${u.adet} adet`}</strong>
                </div>
                {u.kalemler.map((k) => (
                  <div key={k.kalemId} className="sade-satir">
                    <span>
                      <strong>{k.odaAdi}, {miktar(k)}</strong>
                      <small>
                        {k.urunTuruAd}{k.storTuru && ` (${STOR_ADI[k.storTuru]})`}, {k.musteriAdSoyad},{' '}
                        {siparisGorur ? <Link to={`/siparisler/${k.siparisId}`}>No {k.siparisId}</Link> : `No ${k.siparisId}`}
                      </small>
                      {k.siparisZamani && <small>{gunAy(k.siparisZamani)} günü sipariş verildi</small>}
                    </span>
                    {k.siparisZamani && (
                      <button type="button" className="dugme kucuk" disabled={gonderiliyor}
                        onClick={() => isaretle([k.kalemId], false, `${k.odaAdi}, ${u.ad} yeniden verilecekler listesinde.`)}>
                        Geri al
                      </button>
                    )}
                  </div>
                ))}
                {sekme === 0 && (
                  <button type="button" className="dugme kucuk" disabled={gonderiliyor} onClick={() => verildiYap([u], u.ad)}>
                    Sipariş verildi
                  </button>
                )}
              </div>
            ))}
            {sekme === 0 && t.urunler.length > 1 && (
              <button type="button" className="dugme ana" disabled={gonderiliyor}
                onClick={() => verildiYap(t.urunler, `${t.tedarikciAd} ürünleri`)}>
                Hepsinin siparişi verildi
              </button>
            )}
          </article>
        ))}
      </div>
    </section>
  )
}
