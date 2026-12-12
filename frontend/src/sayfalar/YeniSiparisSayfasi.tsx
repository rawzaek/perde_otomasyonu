import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { alanHatalariListesi, hataMesaji } from '../api/istemci.ts'
import { katalogSecim, type KatalogSecim } from '../api/katalog.ts'
import { siparisOlustur } from '../api/siparis.ts'
import { musteriListele, type MusteriResponse } from '../api/uyelik.ts'
import { KalemFormu } from '../bilesenler/SiparisFormlari.tsx'
import { BOS_KALEM, kalemIstegi, type KalemTaslagi } from '../bilesenler/siparisTaslak.ts'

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
      <p className="geri"><Link to="/siparisler">← Siparişler</Link></p>
      <h1>Yeni sipariş</h1>

      <form className="kart genis-kart" onSubmit={gonder}>
        {/* Müşteri seçimi: arama, müşteri ve adres */}
        <fieldset className="ayar-grubu">
          <legend>Müşteri</legend>
          <div className="alan">
            <label>
              Ara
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
                  <option key={m.id} value={m.id}>{m.gorunenAd} · {m.telefon}</option>
                ))}
              </select>
            </label>
            <small className="bilgi">
              Listede yoksa önce <Link to="/musteri">müşteriyi kaydedin</Link>.
            </small>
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
          <p className="bilgi">Katalog yükleniyor…</p>
        ) : (
          kalemler.map((k, i) => (
            <KalemFormu key={i} secim={secim} deger={k} baslik={`Kalem ${i + 1}`}
              degistir={(y) => setKalemler((l) => l.map((x, j) => (j === i ? y : x)))}
              cikar={kalemler.length > 1 ? () => setKalemler((l) => l.filter((_, j) => j !== i)) : undefined} />
          ))
        )}
        <button type="button" className="ikincil" onClick={() => setKalemler((l) => [...l, { ...BOS_KALEM }])}>
          + Kalem ekle
        </button>

        {/* Genel hata ve varsa alan hatalarının listesi */}
        {hata && (
          <div className="hata">
            {hata}
            {ayrintilar.length > 0 && <ul>{ayrintilar.map((a) => <li key={a}>{a}</li>)}</ul>}
          </div>
        )}
        <button type="submit" disabled={gonderiliyor || !secim}>
          {gonderiliyor ? 'Kaydediliyor…' : 'Siparişi oluştur'}
        </button>
      </form>
    </section>
  )
}
