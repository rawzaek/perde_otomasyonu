import { useState, type FormEvent } from 'react'
import { hataMesaji } from '../api/istemci.ts'
import { davetKoduOlustur, YETKILER, type DavetKoduResponse, type DavetTuru, type Yetki } from '../api/uyelik.ts'

/**
 * Patron eleman ya da terzi için davet kodu üretir (POST /api/davet).
 * Arka uçta kodları listeleme ucu olmadığından, yalnız bu ekranda üretilenler gösterilir.
 */
export default function DavetKoduSayfasi() {
  // Kodun kimin için üretileceği (eleman ya da terzi)
  const [tur, setTur] = useState<DavetTuru>('ELEMAN')
  // Eleman koduna eklenecek yetkiler; eleman kayıt olunca bu yetkilerle başlar
  const [yetkiler, setYetkiler] = useState<Yetki[]>([])
  // Bu oturumda üretilen kodlar, en yenisi başta
  const [uretilenler, setUretilenler] = useState<DavetKoduResponse[]>([])
  const [hata, setHata] = useState<string | null>(null)
  const [gonderiliyor, setGonderiliyor] = useState(false)

  // Onay kutusu işaretlenince yetkiyi listeye ekler, kaldırılınca çıkarır
  function yetkiDegistir(y: Yetki, secili: boolean) {
    setYetkiler((liste) => (secili ? [...liste, y] : liste.filter((x) => x !== y)))
  }

  async function gonder(e: FormEvent) {
    e.preventDefault()
    setGonderiliyor(true)
    setHata(null)
    try {
      // Terzi kodunda yetki gönderilirse arka uç 400 döner; bu yüzden boş gönderilir.
      const kod = await davetKoduOlustur(tur, tur === 'ELEMAN' ? yetkiler : [])
      setUretilenler((l) => [kod, ...l])
    } catch (err) {
      setHata(hataMesaji(err, 'Kod üretilemedi.'))
    } finally {
      setGonderiliyor(false)
    }
  }

  // En son üretilen kod büyük olarak gösterilir
  const son = uretilenler[0]

  return (
    <section>
      <h1>Davet kodu</h1>
      <form className="kart" onSubmit={gonder}>
        <fieldset className="secenekler">
          <legend>Kod kimin için?</legend>
          {/* Eleman / terzi seçimi (radyo düğmeleri kart görünümünde) */}
          {(['ELEMAN', 'TERZI'] as const).map((t) => (
            <label key={t} className={tur === t ? 'secenek secili' : 'secenek'}>
              <input type="radio" name="tur" checked={tur === t} onChange={() => setTur(t)} />
              <strong>{t === 'ELEMAN' ? 'Eleman' : 'Terzi'}</strong>
              <small>
                {t === 'ELEMAN'
                  ? 'Kişi kayıt ekranında "Davet kodum var" ile katılır.'
                  : 'Terzi kendi hesabından "Dükkan ekle" ekranına girer.'}
              </small>
            </label>
          ))}
        </fieldset>

        {/* Yetkiler yalnız eleman kodunda seçilir */}
        {tur === 'ELEMAN' && (
          <fieldset className="yetkiler">
            <legend>Yetkiler (boş bırakılabilir)</legend>
            {YETKILER.map((y) => (
              <label key={y.kod}>
                <input type="checkbox" checked={yetkiler.includes(y.kod)}
                  onChange={(e) => yetkiDegistir(y.kod, e.target.checked)} />
                {y.ad}
              </label>
            ))}
          </fieldset>
        )}

        {hata && <p className="hata">{hata}</p>}
        <button type="submit" disabled={gonderiliyor}>
          {gonderiliyor ? 'Üretiliyor…' : 'Kod üret'}
        </button>
      </form>

      {/* Son üretilen kod: patron bunu kişiye iletir */}
      {son && (
        <div className="yeni-kod">
          <span>{son.tur === 'ELEMAN' ? 'Eleman' : 'Terzi'} kodu</span>
          <strong className="kod">{son.kod}</strong>
          <small>Son geçerlilik: {new Date(son.gecerlilikBitisi).toLocaleString('tr-TR')}</small>
        </div>
      )}

      {/* Daha önce üretilenler (sonuncusu hariç) */}
      {uretilenler.length > 1 && (
        <>
          <h2>Bu oturumda üretilenler</h2>
          <ul className="liste">
            {uretilenler.slice(1).map((k) => (
              <li key={k.kod}>
                <div>
                  <span className="kod">{k.kod}</span>
                  <small>
                    {k.tur === 'ELEMAN' ? 'Eleman' : 'Terzi'} · {k.yetkiler.length} yetki · son:{' '}
                    {new Date(k.gecerlilikBitisi).toLocaleString('tr-TR')}
                  </small>
                </div>
              </li>
            ))}
          </ul>
        </>
      )}
    </section>
  )
}
