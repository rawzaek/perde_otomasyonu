import { useEffect, useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { ApiHatasi, hataMesaji } from '../api/istemci.ts'
import { musteriListele, musteriOlustur, type AdresRequest, type MusteriResponse } from '../api/uyelik.ts'

// Boş form değerleri (yeni adres eklerken ve kayıttan sonra form temizlenirken)
const BOS_ADRES: AdresRequest = { baslik: '', il: '', ilce: '', mahalle: '', acikAdres: '' }
const BOS_MUSTERI = { ad: '', soyad: '', telefon: '', meslek: '' }

/**
 * Müşteri ve adreslerini kaydeder (POST /api/musteri, en az bir adres zorunlu) ve
 * dükkanın müşterilerini listeler (GET /api/musteri?ad=...). Her müşteriden sipariş açılabilir.
 */
export default function MusteriSayfasi() {
  // Form: müşteri bilgileri ve adres listesi (en az bir adres)
  const [musteri, setMusteri] = useState(BOS_MUSTERI)
  const [adresler, setAdresler] = useState<AdresRequest[]>([{ ...BOS_ADRES }])
  const [hata, setHata] = useState<string | null>(null)
  const [alanHatalari, setAlanHatalari] = useState<Record<string, string>>({})
  // Son kaydedilen müşteri; üstte başarı kartında gösterilir
  const [kaydedilen, setKaydedilen] = useState<MusteriResponse | null>(null)
  const [gonderiliyor, setGonderiliyor] = useState(false)
  // Sağdaki liste: arama metni, gelen müşteriler (yüklenirken null) ve liste hatası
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
      // Başarılı: kartı göster, sayfanın başına kaydır, formu temizle (liste de kendiliğinden yenilenir)
      setKaydedilen(cevap)
      window.scrollTo({ top: 0, behavior: "smooth" })
      setMusteri(BOS_MUSTERI)
      setAdresler([{ ...BOS_ADRES }])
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
      <h1>Müşteriler</h1>

      {/* Geniş ekranda solda kayıt formu, sağda kendi içinde kayan müşteri listesi; telefonda alt alta */}
      <div className="musteri-duzeni">
        <div className="musteri-sol">
          {kaydedilen && (
            <div className="kart basari-kart">
              <p className="basari">
                <strong>{kaydedilen.gorunenAd}</strong> kaydedildi (no: {kaydedilen.id}).
              </p>
              <small className="bilgi">
                {kaydedilen.telefon} · {kaydedilen.adresler.length} adres:{' '}
                {kaydedilen.adresler.map((a) => a.baslik || `${a.ilce}/${a.il}`).join(', ')}
              </small>
              <Link to={`/siparisler/yeni?musteri=${kaydedilen.id}`} className="dugme-baglanti">Bu müşteriye sipariş aç</Link>
            </div>
          )}

          {/* Yeni müşteri formu */}
          <form className="kart sikisik-form" onSubmit={gonder}>
            <h2>Yeni müşteri</h2>
            <div className="iki-sutun">
              <Girdi etiket="Ad" deger={musteri.ad} zorunlu maks={100} hata={alanHatalari.ad}
                degistir={(d) => setMusteri({ ...musteri, ad: d })} />
              <Girdi etiket="Soyad" deger={musteri.soyad} zorunlu maks={100} hata={alanHatalari.soyad}
                degistir={(d) => setMusteri({ ...musteri, soyad: d })} />
            </div>
            <div className="iki-sutun">
              <Girdi etiket="Telefon" deger={musteri.telefon} zorunlu maks={20} tur="tel" hata={alanHatalari.telefon}
                degistir={(d) => setMusteri({ ...musteri, telefon: d })} />
              <Girdi etiket="Meslek (isteğe bağlı)" deger={musteri.meslek} maks={100} hata={alanHatalari.meslek}
                yerTutucu="ör. Doktor" degistir={(d) => setMusteri({ ...musteri, meslek: d })} />
            </div>

            {/* Her adres ayrı bir grup; birden çok adres varsa çıkarılabilir */}
            {adresler.map((a, i) => (
              <fieldset key={i} className="ayar-grubu">
                <legend>Adres {adresler.length > 1 ? i + 1 : ''}</legend>
                <div className="iki-sutun">
                  <Girdi etiket="Başlık" deger={a.baslik} maks={50} hata={adresHatasi(i, 'baslik')}
                    yerTutucu="Ev, İş…" degistir={(d) => adresDegistir(i, 'baslik', d)} />
                  <Girdi etiket="Mahalle" deger={a.mahalle} maks={100} hata={adresHatasi(i, 'mahalle')}
                    degistir={(d) => adresDegistir(i, 'mahalle', d)} />
                </div>
                <div className="iki-sutun">
                  <Girdi etiket="İl" deger={a.il} zorunlu maks={50} hata={adresHatasi(i, 'il')}
                    degistir={(d) => adresDegistir(i, 'il', d)} />
                  <Girdi etiket="İlçe" deger={a.ilce} zorunlu maks={50} hata={adresHatasi(i, 'ilce')}
                    degistir={(d) => adresDegistir(i, 'ilce', d)} />
                </div>
                <Girdi etiket="Açık adres" deger={a.acikAdres} zorunlu maks={500} hata={adresHatasi(i, 'acikAdres')}
                  degistir={(d) => adresDegistir(i, 'acikAdres', d)} />
                {adresler.length > 1 && (
                  <button type="button" className="baglanti-dugme"
                    onClick={() => setAdresler((l) => l.filter((_, j) => j !== i))}>
                    Bu adresi çıkar
                  </button>
                )}
              </fieldset>
            ))}
            {alanHatalari.adresler && <p className="hata">{alanHatalari.adresler}</p>}
            {hata && <p className="hata">{hata}</p>}

            {/* Kaydet ve adres ekle düğmeleri aynı satırda */}
            <div className="dugmeler">
              <button type="submit" disabled={gonderiliyor}>
                {gonderiliyor ? 'Kaydediliyor…' : 'Müşteriyi kaydet'}
              </button>
              <button type="button" className="ikincil" onClick={() => setAdresler((l) => [...l, { ...BOS_ADRES }])}>
                + Adres ekle
              </button>
            </div>
          </form>
        </div>

        <aside className="kart musteri-listesi" aria-label="Kayıtlı müşteriler">
          {/* Liste başlığı, müşteri sayısı ve arama kutusu (kutu kaysa da üstte kalır) */}
          <div className="musteri-listesi-ust">
            <h2>
              Kayıtlı müşteriler
              {musteriler && <span className="sayac">{musteriler.length}</span>}
            </h2>
            <input type="search" value={arama} placeholder="İsimle ara" aria-label="Müşteriyi isimle ara"
              onChange={(e) => setArama(e.target.value)} />
          </div>

          {/* Kendi içinde kayan liste */}
          <div className="musteri-listesi-govde">
            {listeHatasi && <p className="hata">{listeHatasi}</p>}
            {musteriler === null ? (
              !listeHatasi && <p className="bilgi">Yükleniyor…</p>
            ) : musteriler.length === 0 ? (
              <p className="bilgi">{arama ? 'Aramaya uyan müşteri yok.' : 'Henüz müşteri yok.'}</p>
            ) : (
              <ul>
                {musteriler.map((m) => (
                  <li key={m.id}>
                    <div>
                      <strong>{m.gorunenAd}</strong>
                      <small>
                        {m.telefon} · {m.adresler.map((a) => a.baslik || `${a.ilce}/${a.il}`).join(', ')}
                      </small>
                    </div>
                    <Link to={`/siparisler/yeni?musteri=${m.id}`} className="baglanti-dugme">Sipariş aç</Link>
                  </li>
                ))}
              </ul>
            )}
          </div>
        </aside>
      </div>
    </section>
  )
}

// Etiketin içine yerleşmiş tek satırlık metin kutusu; altında ipucu ve hata gösterir
function Girdi(p: {
  etiket: string
  deger: string
  degistir: (d: string) => void
  zorunlu?: boolean
  maks?: number
  tur?: string
  hata?: string
  ipucu?: string
  yerTutucu?: string
}) {
  return (
    <div className="alan">
      <label>
        {p.etiket}
        <input value={p.deger} required={p.zorunlu} maxLength={p.maks} type={p.tur ?? 'text'} placeholder={p.yerTutucu}
          aria-invalid={p.hata ? true : undefined} onChange={(e) => p.degistir(e.target.value)} />
      </label>
      {p.ipucu && <small className="bilgi">{p.ipucu}</small>}
      {p.hata && <small className="alan-hatasi">{p.hata}</small>}
    </div>
  )
}
