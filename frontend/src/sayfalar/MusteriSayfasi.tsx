import { useEffect, useState, type FormEvent } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { ApiHatasi, hataMesaji } from '../api/istemci.ts'
import { SIPARIS_GOREN_YETKILER, siparisListele } from '../api/siparis.ts'
import { musteriListele, musteriOlustur, type AdresRequest, type MusteriResponse } from '../api/uyelik.ts'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import Simge from '../bilesenler/Simge.tsx'
import { useOturum } from '../oturum/baglam.ts'

// Boş form değerleri (yeni adres eklerken ve kayıttan sonra form temizlenirken)
const BOS_ADRES: AdresRequest = { baslik: '', il: '', ilce: '', mahalle: '', acikAdres: '' }
const BOS_MUSTERI = { ad: '', soyad: '', telefon: '', meslek: '' }

// Listede bir adresin kısa yazılışı (ör. Ev: Çankaya/Ankara)
const adresOzeti = (a: AdresRequest) => `${a.baslik ? `${a.baslik}: ` : ''}${a.ilce}/${a.il}`

/**
 * Müşteri ve adreslerini kaydeder (POST /api/musteri, en az bir adres zorunlu) ve
 * dükkanın müşterilerini listeler (GET /api/musteri?ad=...). Her müşteriden sipariş açılabilir.
 */
export default function MusteriSayfasi() {
  const { yetkiVar } = useOturum()
  // Başka sayfadaki "Yeni müşteri" kısayolundan (?yeni=1) gelindiyse form açık başlar
  const [parametreler] = useSearchParams()
  const [formAcik, setFormAcik] = useState(parametreler.has('yeni'))
  // Form: müşteri bilgileri ve adres listesi (en az bir adres)
  const [musteri, setMusteri] = useState(BOS_MUSTERI)
  const [adresler, setAdresler] = useState<AdresRequest[]>([{ ...BOS_ADRES }])
  const [hata, setHata] = useState<string | null>(null)
  const [alanHatalari, setAlanHatalari] = useState<Record<string, string>>({})
  // Son kaydedilen müşteri; üstte başarı bildiriminde gösterilir
  const [kaydedilen, setKaydedilen] = useState<MusteriResponse | null>(null)
  const [gonderiliyor, setGonderiliyor] = useState(false)
  // Liste: arama metni, gelen müşteriler (yüklenirken null) ve liste hatası
  const [arama, setArama] = useState('')
  const [musteriler, setMusteriler] = useState<MusteriResponse[] | null>(null)
  const [listeHatasi, setListeHatasi] = useState<string | null>(null)

  // Arama yazıldıkça (ya da yeni müşteri kaydedilince) liste kısa bir beklemeyle yenilenir.
  useEffect(() => {
    const z = window.setTimeout(() => {
      musteriListele(arama)
        .then((l) => { setMusteriler(l); setListeHatasi(null) })
        .catch((e) => setListeHatasi(hataMesaji(e, 'Müşteriler yüklenemedi.')))
    }, 250)
    // Yeni harf yazılırsa önceki bekleyen istek iptal edilir (her tuşta istek atılmasın)
    return () => window.clearTimeout(z)
  }, [arama, kaydedilen])

  // Müşterilerin aktif sipariş sayıları (müşteri id → sayı); siparişleri göremeyene yüklenmez
  const siparisGorur = yetkiVar(SIPARIS_GOREN_YETKILER)
  const [siparisSayilari, setSiparisSayilari] = useState<Record<number, number>>({})
  useEffect(() => {
    if (!siparisGorur) return
    siparisListele()
      .then((liste) => {
        const sayilar: Record<number, number> = {}
        for (const s of liste) sayilar[s.musteriId] = (sayilar[s.musteriId] ?? 0) + 1
        setSiparisSayilari(sayilar)
      })
      // Sayı yalnız ek bilgidir; yüklenemezse satırda yazmaz
      .catch(() => {})
  }, [siparisGorur])
  const siparisNotu = (musteriId: number) =>
    siparisSayilari[musteriId] ? `, ${siparisSayilari[musteriId]} aktif sipariş` : ''

  // Formu kapatır ve yazılanları temizler
  function formuKapat() {
    setFormAcik(false)
    setMusteri(BOS_MUSTERI)
    setAdresler([{ ...BOS_ADRES }])
    setHata(null)
    setAlanHatalari({})
  }

  // i. adresin bir alanını değiştirir, diğer adreslere dokunmaz
  const adresDegistir = (i: number, alan: keyof AdresRequest, deger: string) =>
    setAdresler((l) => l.map((a, j) => (j === i ? { ...a, [alan]: deger } : a)))

  async function gonder(e: FormEvent) {
    e.preventDefault()
    setGonderiliyor(true)
    setHata(null)
    setAlanHatalari({})
    try {
      // Baştaki/sondaki boşluklar silinerek gönderilir
      const cevap = await musteriOlustur({
        ad: musteri.ad.trim(),
        soyad: musteri.soyad.trim(),
        telefon: musteri.telefon.trim(),
        meslek: musteri.meslek.trim(),
        adresler: adresler.map((a) => ({
          baslik: a.baslik.trim(), il: a.il.trim(), ilce: a.ilce.trim(),
          mahalle: a.mahalle.trim(), acikAdres: a.acikAdres.trim(),
        })),
      })
      // Başarılı: bildirimi göster, sayfanın başına kaydır, formu kapat (liste de kendiliğinden yenilenir)
      setKaydedilen(cevap)
      window.scrollTo({ top: 0, behavior: 'smooth' })
      formuKapat()
    } catch (err) {
      setHata(hataMesaji(err, 'Müşteri kaydedilemedi.'))
      if (err instanceof ApiHatasi) setAlanHatalari(err.alanlar)
    } finally {
      setGonderiliyor(false)
    }
  }

  // Arka uç liste içindeki hataları "adresler[0].il" adıyla döner.
  const adresHatasi = (i: number, alan: string) => alanHatalari[`adresler[${i}].${alan}`]

  return (
    <section>
      <div className="sayfa-basligi">
        <h1>Müşteriler</h1>
        {!formAcik && (
          <button type="button" className="dugme ana" onClick={() => { setFormAcik(true); setKaydedilen(null) }}>
            <Simge ad="kisiEkle" />
            Yeni müşteri
          </button>
        )}
      </div>

      {/* Az önce kaydedilen müşteri ve ona sipariş açma kısayolu */}
      {kaydedilen && (
        <div className="bildirim basari" role="status">
          <span><strong>{kaydedilen.gorunenAd}</strong> kaydedildi ({kaydedilen.adresler.length} adres).</span>
          <Link to={`/siparisler/yeni?musteri=${kaydedilen.id}`} className="dugme kucuk">Bu müşteriye sipariş aç</Link>
        </div>
      )}

      {/* Yeni müşteri formu yalnız istenince açılır */}
      {formAcik && (
        <form className="form-kutusu" onSubmit={gonder}>
          <h2>Yeni müşteri</h2>
          <div className="iki-sutun">
            <Girdi etiket="Ad" deger={musteri.ad} zorunlu maks={100} hata={alanHatalari.ad}
              degistir={(d) => setMusteri({ ...musteri, ad: d })} />
            <Girdi etiket="Soyad" deger={musteri.soyad} zorunlu maks={100} hata={alanHatalari.soyad}
              degistir={(d) => setMusteri({ ...musteri, soyad: d })} />
            <Girdi etiket="Telefon" deger={musteri.telefon} zorunlu maks={20} tur="tel" hata={alanHatalari.telefon}
              degistir={(d) => setMusteri({ ...musteri, telefon: d })} />
            <Girdi etiket="Meslek (isteğe bağlı)" deger={musteri.meslek} maks={100} hata={alanHatalari.meslek}
              yerTutucu="ör. Doktor" degistir={(d) => setMusteri({ ...musteri, meslek: d })} />
          </div>

          {/* Her adres ayrı bir grup; birden çok adres varsa çıkarılabilir */}
          {adresler.map((a, i) => (
            <fieldset key={i} className="adres-grubu">
              <legend>{adresler.length > 1 ? `${i + 1}. adres` : 'Adres'}</legend>
              <div className="iki-sutun">
                <Girdi etiket="Adres başlığı" deger={a.baslik} maks={50} hata={adresHatasi(i, 'baslik')}
                  yerTutucu="Ev, iş" degistir={(d) => adresDegistir(i, 'baslik', d)} />
                <Girdi etiket="Mahalle" deger={a.mahalle} maks={100} hata={adresHatasi(i, 'mahalle')}
                  degistir={(d) => adresDegistir(i, 'mahalle', d)} />
                <Girdi etiket="İl" deger={a.il} zorunlu maks={50} hata={adresHatasi(i, 'il')}
                  degistir={(d) => adresDegistir(i, 'il', d)} />
                <Girdi etiket="İlçe" deger={a.ilce} zorunlu maks={50} hata={adresHatasi(i, 'ilce')}
                  degistir={(d) => adresDegistir(i, 'ilce', d)} />
              </div>
              <Girdi etiket="Açık adres" deger={a.acikAdres} zorunlu maks={500} hata={adresHatasi(i, 'acikAdres')}
                degistir={(d) => adresDegistir(i, 'acikAdres', d)} />
              {adresler.length > 1 && (
                <div className="dugmeler">
                  <button type="button" className="dugme kucuk tehlike"
                    onClick={() => setAdresler((l) => l.filter((_, j) => j !== i))}>
                    <Simge ad="cop" />
                    Bu adresi çıkar
                  </button>
                </div>
              )}
            </fieldset>
          ))}
          <HataKutusu mesaj={alanHatalari.adresler ?? null} />
          <HataKutusu mesaj={hata} />

          <div className="dugmeler">
            <button type="submit" className="dugme ana" disabled={gonderiliyor}>
              {gonderiliyor ? 'Kaydediliyor…' : 'Müşteriyi kaydet'}
            </button>
            <button type="button" className="dugme" onClick={() => setAdresler((l) => [...l, { ...BOS_ADRES }])}>
              <Simge ad="arti" />
              Adres ekle
            </button>
            <button type="button" className="dugme" onClick={formuKapat}>Vazgeç</button>
          </div>
        </form>
      )}

      <div className="arac-cubugu">
        <div className="alan arama">
          <label htmlFor="musteri-arama">Müşteri ara</label>
          <Simge ad="ara" />
          <input id="musteri-arama" type="search" value={arama} onChange={(e) => setArama(e.target.value)} />
        </div>
        {musteriler && <span className="soluk">{musteriler.length} müşteri</span>}
      </div>

      <HataKutusu mesaj={listeHatasi} />
      {musteriler === null ? (
        !listeHatasi && <p className="soluk">Yükleniyor…</p>
      ) : musteriler.length === 0 ? (
        <div className="bos-durum"><h2>{arama ? 'Aramaya uyan müşteri yok' : 'Henüz müşteri yok'}</h2></div>
      ) : (
        <ul>
          {musteriler.map((m) => (
            <li key={m.id} className="musteri-satiri">
              <span className="bas-harfler" aria-hidden="true">{m.ad.charAt(0)}{m.soyad.charAt(0)}</span>
              <span>
                <strong>{m.gorunenAd}</strong>
                <small>{m.telefon}, {m.adresler.map(adresOzeti).join('; ')}{siparisNotu(m.id)}</small>
              </span>
              <div className="dugmeler">
                <Link to={`/musteri/${m.id}/telegram`} className="dugme kucuk"
                  aria-label={`${m.gorunenAd}: Telegram ${m.telegramBagli ? 'bağlı' : 'bağla'}`}>
                  <Simge ad={m.telegramBagli ? 'onay' : 'gonder'} />
                  {m.telegramBagli ? 'Telegram bağlı' : 'Telegram bağla'}
                </Link>
                <Link to={`/siparisler/yeni?musteri=${m.id}`} className="dugme kucuk"
                  aria-label={`${m.gorunenAd} için sipariş aç`}>
                  Sipariş aç
                </Link>
              </div>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}

// Etiketin içine yerleşmiş tek satırlık metin kutusu; altında hatayı gösterir
function Girdi(p: {
  etiket: string
  deger: string
  degistir: (d: string) => void
  zorunlu?: boolean
  maks?: number
  tur?: string
  hata?: string
  yerTutucu?: string
}) {
  return (
    <div className="alan">
      <label>
        {p.etiket}
        <input value={p.deger} required={p.zorunlu} maxLength={p.maks} type={p.tur ?? 'text'} placeholder={p.yerTutucu}
          aria-invalid={p.hata ? true : undefined} onChange={(e) => p.degistir(e.target.value)} />
      </label>
      {p.hata && <small className="alan-hatasi">{p.hata}</small>}
    </div>
  )
}
