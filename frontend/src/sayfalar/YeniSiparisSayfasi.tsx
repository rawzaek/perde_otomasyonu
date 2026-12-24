import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { alanHatalariListesi, hataMesaji } from '../api/istemci.ts'
import { katalogSecim, type KatalogSecim } from '../api/katalog.ts'
import { siparisOlustur } from '../api/siparis.ts'
import { musteriListele, type MusteriResponse } from '../api/uyelik.ts'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import KumasOrnegi from '../bilesenler/KumasOrnegi.tsx'
import { ornekAdi } from '../bilesenler/kumasGorunumu.ts'
import Simge from '../bilesenler/Simge.tsx'
import { KalemFormu } from '../bilesenler/SiparisFormlari.tsx'
import {
  BOS_KALEM, gerekenKumas, kalemIstegi, katalogListesi, type KalemTaslagi,
} from '../bilesenler/siparisTaslak.ts'

/**
 * Yeni sipariş (POST /api/siparisler): müşteri ve adresi seç, kalemleri ekle.
 * Ölçü dükkanda biliniyorsa tahmini olarak girilir; kesin ölçü siparişin sayfasından evde girilir.
 */
export default function YeniSiparisSayfasi() {
  const [parametreler] = useSearchParams()
  const git = useNavigate()
  // Katalogdan seçim listeleri (ürün türleri, kumaşlar, modeller); yüklenene kadar null
  const [secim, setSecim] = useState<KatalogSecim | null>(null)
  const [musteriler, setMusteriler] = useState<MusteriResponse[]>([])
  const [arama, setArama] = useState('')
  // Müşteriler sayfasından 'Sipariş aç' ile gelindiyse müşteri adresten (?musteri=) seçili gelir
  const [musteriId, setMusteriId] = useState(parametreler.get('musteri') ?? '')
  const [adresId, setAdresId] = useState('')
  // Formdaki kalemler; en az bir kalemle başlar
  const [kalemler, setKalemler] = useState<KalemTaslagi[]>([{ ...BOS_KALEM }])
  const [hata, setHata] = useState<string | null>(null)
  // Arka ucun alan hataları (ör. 'En az bir oda seçilmelidir') liste olarak
  const [ayrintilar, setAyrintilar] = useState<string[]>([])
  const [gonderiliyor, setGonderiliyor] = useState(false)

  useEffect(() => {
    // Sayfa açılınca katalog seçim listesini bir kez yükle
    katalogSecim().then(setSecim).catch((e) => setHata(hataMesaji(e, 'Katalog yüklenemedi.')))
  }, [])

  // Arama yazıldıkça müşteri listesi kısa bir beklemeyle yenilenir.
  useEffect(() => {
    const z = window.setTimeout(() => {
      musteriListele(arama).then(setMusteriler).catch((e) => setHata(hataMesaji(e, 'Müşteriler yüklenemedi.')))
    }, 250)
    return () => window.clearTimeout(z)
  }, [arama])

  // Seçili müşterinin kendisi (adreslerini göstermek için)
  const musteri = musteriler.find((m) => String(m.id) === musteriId)
  // Müşterinin tek adresi varsa kendiliğinden seçili sayılır.
  const seciliAdres = adresId || (musteri?.adresler.length === 1 ? String(musteri.adresler[0].id) : '')

  async function gonder(e: FormEvent) {
    e.preventDefault()
    // Katalog gelmeden gönderilemez (kalemler katalogla isteğe çevrilir)
    if (!secim) return
    setGonderiliyor(true)
    setHata(null)
    setAyrintilar([])
    try {
      const cevap = await siparisOlustur({
        musteriId: Number(musteriId),
        adresId: Number(seciliAdres),
        kalemler: kalemler.map((k) => kalemIstegi(k, secim)),
      })
      // Başarılı: yeni siparişin sayfasına git; uyarılar ve 'oluşturuldu' bilgisi yanında taşınır
      git(`/siparisler/${cevap.id}`, { state: { uyarilar: cevap.uyarilar, yeni: true } })
    } catch (err) {
      setHata(hataMesaji(err, 'Sipariş oluşturulamadı.'))
      setAyrintilar(alanHatalariListesi(err))
    } finally {
      setGonderiliyor(false)
    }
  }

  return (
    <section>
      <Link to="/siparisler" className="geri"><Simge ad="solOk" />Siparişler</Link>
      <div className="sayfa-basligi"><h1>Yeni sipariş</h1></div>

      <form className="ozetli-duzen" onSubmit={gonder}>
        <div>
          {/* Müşteri seçimi: arama, müşteri ve adres */}
          <fieldset className="siparis-bolumu">
            <legend>Müşteri</legend>
            <div className="iki-sutun">
              <div className="alan">
                <label>
                  Müşteri ara
                  <input type="search" value={arama} placeholder="Ad ya da soyad"
                    onChange={(e) => setArama(e.target.value)} />
                </label>
              </div>
              <div className="alan">
                <label>
                  Müşteri
                  <select required value={musteriId} onChange={(e) => { setMusteriId(e.target.value); setAdresId('') }}>
                    <option value="">Seçin</option>
                    {musteriler.map((m) => (
                      <option key={m.id} value={m.id}>{m.gorunenAd}, {m.telefon}</option>
                    ))}
                  </select>
                </label>
                <small className="soluk">
                  Listede yoksa önce <Link to="/musteri?yeni=1">müşteriyi kaydedin</Link>.
                </small>
              </div>
            </div>
            {musteri && (
              <div className="alan">
                <label>
                  Adres
                  <select required value={seciliAdres} onChange={(e) => setAdresId(e.target.value)}>
                    <option value="">Seçin</option>
                    {musteri.adresler.map((a) => (
                      <option key={a.id} value={a.id}>
                        {a.baslik ? `${a.baslik}: ` : ''}{a.mahalle ? `${a.mahalle}, ` : ''}{a.ilce}/{a.il}
                      </option>
                    ))}
                  </select>
                </label>
              </div>
            )}
          </fieldset>

          {/* Kalem formları (katalog yüklenince); her biri çıkarılabilir, en az bir kalem kalır */}
          {!secim ? (
            !hata && <p className="soluk">Katalog yükleniyor…</p>
          ) : (
            kalemler.map((k, i) => (
              <KalemFormu key={i} secim={secim} deger={k} baslik={`${i + 1}. kalem`}
                degistir={(y) => setKalemler((l) => l.map((x, j) => (j === i ? y : x)))}
                cikar={kalemler.length > 1 ? () => setKalemler((l) => l.filter((_, j) => j !== i)) : undefined} />
            ))
          )}
          <button type="button" className="dugme" onClick={() => setKalemler((l) => [...l, { ...BOS_KALEM }])}>
            <Simge ad="kartela" />
            Başka kalem ekle
          </button>
        </div>

        {/* Yazılanların özeti ve kaydetme düğmesi; geniş ekranda sağda sabit durur */}
        <aside className="ozet-kutusu">
          <h2>Sipariş özeti</h2>
          <p>{musteri ? musteri.gorunenAd : <span className="soluk">Müşteri seçilmedi</span>}</p>
          {secim && <OzetKalemleri kalemler={kalemler} secim={secim} />}
          <HataKutusu mesaj={hata} ayrintilar={ayrintilar} />
          <button type="submit" className="dugme ana" disabled={gonderiliyor || !secim}>
            {gonderiliyor ? 'Kaydediliyor…' : 'Siparişi oluştur'}
          </button>
          <p className="soluk">Tahmini ücret sipariş kaydedilince hesaplanır.</p>
        </aside>
      </form>
    </section>
  )
}

// Özetteki kalemler: kumaş örneği, oda, ürün ve ölçü girildiyse gereken kumaş metresi
function OzetKalemleri({ kalemler, secim }: { kalemler: KalemTaslagi[]; secim: KatalogSecim }) {
  return (
    <ul className="ozet-kalemleri">
      {kalemler.map((k, i) => {
        const urunTuru = secim.urunTurleri.find((u) => String(u.id) === k.urunTuruId)
        const kumas = katalogListesi(secim, urunTuru).find((m) => String(m.id) === k.katalogKalemiId)
        const metre = gerekenKumas(k, urunTuru?.aile)
        // Kumaşı seçilmemiş kalem özette yer almaz
        if (!urunTuru || !kumas) return null
        return (
          <li key={i}>
            <KumasOrnegi ad={ornekAdi(kumas.ad, urunTuru.ad)} />
            <span>
              <strong>{k.odalar.trim() || 'Oda yazılmadı'}</strong>
              <small>
                {urunTuru.ad}, {kumas.ad}
                {metre !== null && `, ${metre.toLocaleString('tr-TR', { maximumFractionDigits: 2 })} m kumaş`}
              </small>
            </span>
          </li>
        )
      })}
    </ul>
  )
}
