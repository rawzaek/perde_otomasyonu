import { useState, type FormEvent } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { ApiHatasi, hataMesaji } from '../api/istemci.ts'
import { davetleKatil, dukkanOlustur, terziKayit, type KisiBilgileri } from '../api/uyelik.ts'
import Alan from '../bilesenler/Alan.tsx'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import KumasDuvari from '../bilesenler/KumasDuvari.tsx'
import { useOturum } from '../oturum/baglam.ts'

// Kayıt türü: davet koduyla eleman, yeni dükkan açan patron ya da terzi
type Secenek = 'katil' | 'dukkan' | 'terzi'

// Kayıt türleri ve altlarında görünen açıklamalar
const SECENEKLER: { deger: Secenek; ad: string; aciklama: string }[] = [
  { deger: 'katil', ad: 'Davet kodum var', aciklama: 'Patronun verdiği 8 karakterli kodla eleman olarak katılın.' },
  { deger: 'dukkan', ad: 'Dükkan açacağım', aciklama: 'Yeni dükkanı siz açarsınız ve dükkanın patronu olursunuz.' },
  { deger: 'terzi', ad: 'Terziyim', aciklama: 'Kodsuz kaydolun; çalıştığınız dükkanları sonra terzi koduyla eklersiniz.' },
]

/**
 * Kayıt uçları token döndürmez (yalnız oluşan kişiyi döner).
 * Bu yüzden kayıt başarılı olunca aynı e-posta ve şifreyle hemen giriş yapılır.
 */
export default function KayitSayfasi() {
  const { kullanici, girisYap } = useOturum()
  const yonlendir = useNavigate()
  const [secenek, setSecenek] = useState<Secenek>('katil')
  const [hata, setHata] = useState<string | null>(null)
  const [alanHatalari, setAlanHatalari] = useState<Record<string, string>>({})
  const [gonderiliyor, setGonderiliyor] = useState(false)

  // Giriş yapmış kişi kayıt ekranını görmez
  if (kullanici) return <Navigate to="/" replace />

  async function gonder(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    const form = new FormData(e.currentTarget)
    // Formdaki bir alanın baştaki/sondaki boşlukları silinmiş değeri
    const deger = (ad: string) => String(form.get(ad) ?? '').trim()
    // Üç kayıt türünde de ortak olan kişi bilgileri (şifre kırpılmaz)
    const kisi: KisiBilgileri = {
      ad: deger('ad'),
      soyad: deger('soyad'),
      telefon: deger('telefon'),
      eposta: deger('eposta'),
      sifre: String(form.get('sifre') ?? ''),
    }
    setGonderiliyor(true)
    setHata(null)
    setAlanHatalari({})
    try {
      // Seçilen türe göre doğru kayıt ucu çağrılır; dükkan adı cevaptan alınır
      let dukkanAd: string | undefined
      if (secenek === 'katil') dukkanAd = (await davetleKatil(deger('kod').toUpperCase(), kisi)).dukkanAd
      else if (secenek === 'dukkan') dukkanAd = (await dukkanOlustur(deger('dukkanAd'), kisi)).dukkanAd
      else await terziKayit(kisi)

      // Kayıt token döndürmediği için aynı bilgilerle hemen giriş yapılır
      await girisYap(kisi.eposta, kisi.sifre, { gorunenAd: `${kisi.ad} ${kisi.soyad}`, dukkanAd })
      yonlendir('/', { replace: true })
    } catch (err) {
      setHata(hataMesaji(err, 'Sunucuya ulaşılamadı.'))
      // Alan hataları ilgili kutuların altında gösterilir
      if (err instanceof ApiHatasi) setAlanHatalari(err.alanlar)
    } finally {
      setGonderiliyor(false)
    }
  }

  return (
    <KumasDuvari>
      <form className="form" onSubmit={gonder}>
        <h1>Kaydol</h1>
        <fieldset className="secenekler">
          <legend>Nasıl katılıyorsunuz?</legend>
          {SECENEKLER.map((s) => (
            <label key={s.deger} className="secenek">
              <input
                type="radio"
                name="secenek"
                value={s.deger}
                checked={secenek === s.deger}
                onChange={() => setSecenek(s.deger)}
              />
              <span className="secenek-kutusu">
                <strong>{s.ad}</strong>
                {s.aciklama}
              </span>
            </label>
          ))}
        </fieldset>

        {/* Seçilen türe göre ek alan: davet kodu ya da dükkan adı */}
        {secenek === 'katil' && (
          <Alan etiket="Davet kodu" name="kod" autoCapitalize="characters" maxLength={20}
            placeholder="ör. K7MPX2QA" className="kod-girdisi" required hata={alanHatalari.kod} />
        )}
        {secenek === 'dukkan' && (
          <Alan etiket="Dükkan adı" name="dukkanAd" maxLength={100} required hata={alanHatalari.dukkanAd} />
        )}

        {/* Kişi bilgileri (her türde aynı) */}
        <div className="iki-sutun">
          <Alan etiket="Ad" name="ad" autoComplete="given-name" maxLength={100} required hata={alanHatalari.ad} />
          <Alan etiket="Soyad" name="soyad" autoComplete="family-name" maxLength={100} required
            hata={alanHatalari.soyad} />
        </div>
        <Alan etiket="Telefon" name="telefon" type="tel" autoComplete="tel" placeholder="05xx xxx xx xx"
          maxLength={20} required hata={alanHatalari.telefon} />
        <Alan etiket="E-posta" name="eposta" type="email" autoComplete="email" maxLength={255} required
          hata={alanHatalari.eposta} />
        <Alan etiket="Şifre (8–72 karakter)" name="sifre" type="password" autoComplete="new-password"
          minLength={8} maxLength={72} required hata={alanHatalari.sifre} />

        <HataKutusu mesaj={hata} />
        <button type="submit" className="dugme ana" disabled={gonderiliyor}>
          {gonderiliyor ? 'Kaydediliyor…' : 'Kaydol'}
        </button>
        <p className="soluk">
          Hesabınız var mı? <Link to="/giris">Giriş yapın</Link>
        </p>
      </form>
    </KumasDuvari>
  )
}
