import { useState, type FormEvent } from 'react'
import { hataMesaji } from '../api/istemci.ts'
import { davetKoduOlustur, YETKILER, type DavetKoduResponse, type DavetTuru, type Yetki } from '../api/uyelik.ts'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import Simge from '../bilesenler/Simge.tsx'

// Kod türlerinin ekranda görünen adları
const TUR_ADI: Record<DavetTuru, string> = { ELEMAN: 'Eleman', TERZI: 'Terzi' }

// Tarih ve saati kısa Türkçe biçimde yazar (ör. 24 Aralık 18:30)
const tarihSaat = (iso: string) =>
  new Date(iso).toLocaleString('tr-TR', { day: 'numeric', month: 'long', hour: '2-digit', minute: '2-digit' })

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
      <div className="sayfa-basligi"><h1>Davet kodu</h1></div>
      <div className="ozetli-duzen">
        <form className="form" onSubmit={gonder}>
          <fieldset className="secenekler">
            <legend>Kod kimin için?</legend>
            {/* Eleman / terzi seçimi (radyo düğmeleri kart görünümünde) */}
            {(['ELEMAN', 'TERZI'] as const).map((t) => (
              <label key={t} className="secenek">
                <input type="radio" name="tur" checked={tur === t} onChange={() => setTur(t)} />
                <span className="secenek-kutusu">
                  <strong>{TUR_ADI[t]}</strong>
                  {t === 'ELEMAN'
                    ? 'Kayıt ekranında “Davet kodum var” ile katılır.'
                    : 'Kendi hesabından “Dükkan ekle” ekranına girer.'}
                </span>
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

          <HataKutusu mesaj={hata} />
          <div className="dugmeler">
            <button type="submit" className="dugme ana" disabled={gonderiliyor}>
              <Simge ad="bilet" />
              {gonderiliyor ? 'Üretiliyor…' : 'Kod üret'}
            </button>
          </div>
        </form>

        <aside>
          {/* Son üretilen kod: patron bunu kişiye iletir */}
          {son ? (
            <KodBileti key={son.kod} kod={son} />
          ) : (
            <div className="ozet-kutusu">
              <h2>Kod burada görünür</h2>
              <p className="soluk">Kişiyi ve yetkilerini seçin, kodu üretin, sonra ona iletin.</p>
            </div>
          )}

          {/* Daha önce üretilenler (sonuncusu hariç) */}
          {uretilenler.length > 1 && (
            <div className="eski-kodlar">
              <h2>Bu oturumda üretilenler</h2>
              <ul>
                {uretilenler.slice(1).map((k) => (
                  <li key={k.kod} className="sade-satir">
                    <strong className="kod">{k.kod}</strong>
                    <small>{TUR_ADI[k.tur]}, {k.yetkiler.length} yetki, son: {tarihSaat(k.gecerlilikBitisi)}</small>
                  </li>
                ))}
              </ul>
            </div>
          )}
        </aside>
      </div>
    </section>
  )
}

// Üretilen kod, kenarı tırtıklı bir kumaş etiketi görünümünde; kopyalama düğmesiyle
function KodBileti({ kod }: { kod: DavetKoduResponse }) {
  // Kopyalama düğmesinin sonucu; henüz basılmadıysa null
  const [sonuc, setSonuc] = useState<'kopyalandi' | 'kopyalanamadi' | null>(null)

  async function kopyala() {
    try {
      // Tarayıcı panoya yalnız güvenli adreste (https ya da localhost) izin verir
      await navigator.clipboard.writeText(kod.kod)
      setSonuc('kopyalandi')
    } catch {
      setSonuc('kopyalanamadi')
    }
  }

  return (
    <div className="kod-bileti tirtikli" role="status">
      <span>{TUR_ADI[kod.tur]} kodu</span>
      <strong className="bilet-kodu">{kod.kod}</strong>
      <span>Son geçerlilik: {tarihSaat(kod.gecerlilikBitisi)}</span>
      <button type="button" className="dugme" onClick={kopyala}>
        <Simge ad={sonuc === 'kopyalandi' ? 'onay' : 'kopya'} />
        {sonuc === 'kopyalandi' ? 'Kopyalandı' : 'Kodu kopyala'}
      </button>
      {sonuc === 'kopyalanamadi' && <span>Kopyalanamadı. Kodu seçip elle kopyalayın.</span>}
    </div>
  )
}
