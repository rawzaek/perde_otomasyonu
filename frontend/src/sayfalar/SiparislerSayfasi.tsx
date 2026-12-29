import { useEffect, useMemo, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { hataMesaji } from '../api/istemci.ts'
import { tl } from '../api/katalog.ts'
import { sahaIsiOzeti } from '../api/sahaIsi.ts'
import { bittiMi, DURUMLAR, siparisListele, type SiparisDurumKodu, type SiparisOzetResponse } from '../api/siparis.ts'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import { KumasSeridi } from '../bilesenler/KumasOrnegi.tsx'
import Simge from '../bilesenler/Simge.tsx'
import { BeklemeSuresi, DurumIlerlemesi } from '../bilesenler/SiparisDurumu.tsx'
import { useSiparisKumaslari } from '../bilesenler/useSiparisKumaslari.ts'
import { useOturum } from '../oturum/baglam.ts'

// Listenin sıralanabildiği ölçütler
type Siralama = 'eski' | 'yeni' | 'tutar'
const SIRALAMALAR: { kod: Siralama; ad: string }[] = [
  { kod: 'eski', ad: 'En eski önce' },
  { kod: 'yeni', ad: 'En yeni önce' },
  { kod: 'tutar', ad: 'Tutarı yüksek önce' },
]

// Her ölçüt için iki siparişi karşılaştıran fonksiyon
const KARSILASTIRICILAR: Record<Siralama, (a: SiparisOzetResponse, b: SiparisOzetResponse) => number> = {
  eski: (a, b) => a.olusturulmaZamani.localeCompare(b.olusturulmaZamani) || a.id - b.id,
  yeni: (a, b) => b.olusturulmaZamani.localeCompare(a.olusturulmaZamani) || b.id - a.id,
  tutar: (a, b) => (b.tahminiUcret ?? 0) - (a.tahminiUcret ?? 0) || a.id - b.id,
}

// Arama için Türkçe kurallarıyla küçük harfe çevirir (İ → i, I → ı)
const kucukHarf = (metin: string) => metin.toLocaleLowerCase('tr')

// Seçili durumu adresten okur; boşsa, tanınmıyorsa ya da kullanıcı göremiyorsa '' (Aktif: teslim ya da iptal edilmemiş hepsi)
function durumOku(kod: string | null, patron: boolean): SiparisDurumKodu | '' {
  const bulunan = DURUMLAR.find((d) => d.kod === kod)?.kod
  return !bulunan || (bittiMi(bulunan) && !patron) ? '' : bulunan
}

/**
 * Dükkanın siparişleri (GET /api/siparisler). Durum süzgeci adreste (?durum=...) durur;
 * ana sayfadaki aşama kutuları buraya bağlanır. Teslim ve iptal edilenleri yalnız patron görebilir.
 */
export default function SiparislerSayfasi() {
  const { kullanici, yetkiVar } = useOturum()
  const patron = kullanici?.rol === 'PATRON'
  const [parametreler, setParametreler] = useSearchParams()
  const [arama, setArama] = useState('')
  const [siralama, setSiralama] = useState<Siralama>('eski')
  // Aktif siparişler her zaman yüklenir; teslim ve iptal edilenler zamanla çoğaldığı için yalnız istenince
  const [aktifler, setAktifler] = useState<SiparisOzetResponse[] | null>(null)
  const [bitenler, setBitenler] = useState<Partial<Record<SiparisDurumKodu, SiparisOzetResponse[]>>>({})
  const [hata, setHata] = useState<string | null>(null)

  // Elemana teslim ya da iptal edilmiş siparişler hiç gösterilmez.
  const gorunenDurumlar = patron ? DURUMLAR : DURUMLAR.filter((d) => !bittiMi(d.kod))
  const durum = durumOku(parametreler.get('durum'), patron)
  // Seçili durum teslim ya da iptal ise o durum, değilse null
  const bitenDurum = durum !== '' && bittiMi(durum) ? durum : null

  useEffect(() => {
    siparisListele()
      .then(setAktifler)
      .catch((e) => setHata(hataMesaji(e, 'Siparişler yüklenemedi.')))
  }, [])

  useEffect(() => {
    if (!bitenDurum) return
    siparisListele({ durum: bitenDurum })
      .then((liste) => setBitenler((onceki) => ({ ...onceki, [bitenDurum]: liste })))
      .catch((e) => setHata(hataMesaji(e, 'Siparişler yüklenemedi.')))
  }, [bitenDurum])

  // Seçili duruma ve aramaya uyan siparişler, seçilen sırada; liste yüklenene kadar null
  const gorunenler = useMemo(() => {
    const kaynak = bitenDurum ? bitenler[bitenDurum] ?? null : aktifler
    if (kaynak === null) return null
    const aranan = kucukHarf(arama.trim())
    return kaynak
      .filter((s) => durum === '' || s.durum === durum)
      .filter((s) => kucukHarf(s.musteriAdSoyad).includes(aranan) || String(s.id).includes(aranan))
      .sort(KARSILASTIRICILAR[siralama])
  }, [aktifler, bitenler, bitenDurum, durum, arama, siralama])

  const kumaslar = useSiparisKumaslari(gorunenler)

  // Süzgeç seçilince adresteki ?durum= değeri değişir (geri tuşu geçmişini doldurmadan)
  const durumSec = (d: SiparisDurumKodu | '') => setParametreler(d ? { durum: d } : {}, { replace: true })

  // Süzgeç düğmesinde yazan sayı; o liste henüz yüklenmediyse boş
  function siparisSayisi(d: SiparisDurumKodu | ''): number | undefined {
    if (d !== '' && bittiMi(d)) return bitenler[d]?.length
    return d === '' ? aktifler?.length : aktifler?.filter((s) => s.durum === d).length
  }

  return (
    <section>
      <div className="sayfa-basligi">
        <h1>Siparişler</h1>
        {/* Her düğme yalnız o işi yapabilene görünür */}
        {yetkiVar(['FABRIKA_SIPARISI', 'SIPARIS_OLUSTURMA']) && (
          <div className="dugmeler">
            {yetkiVar('FABRIKA_SIPARISI') && (
              <Link to="/fabrika" className="dugme"><Simge ad="fabrika" />Fabrika listesi</Link>
            )}
            {yetkiVar('SIPARIS_OLUSTURMA') && (
              <>
                <Link to="/siparisler/tadilat" className="dugme"><Simge ad="cetvel" />Tadilat al</Link>
                <Link to="/siparisler/yeni" className="dugme ana"><Simge ad="arti" />Yeni sipariş</Link>
              </>
            )}
          </div>
        )}
      </div>

      {/* Durum süzgeçleri; her düğme kendi durumunun renginde */}
      <div className="durum-suzgeci" role="group" aria-label="Duruma göre süz">
        <button type="button" className="durum-aktif" aria-pressed={durum === ''} onClick={() => durumSec('')}>
          Aktif {siparisSayisi('')}
        </button>
        {gorunenDurumlar.map((d) => (
          <button key={d.kod} type="button" className={`durum-${d.kod.toLowerCase()}`} aria-pressed={durum === d.kod}
            onClick={() => durumSec(d.kod)}>
            {d.ad} {siparisSayisi(d.kod)}
          </button>
        ))}
      </div>

      <div className="arac-cubugu">
        <div className="alan arama">
          <label htmlFor="siparis-arama">Müşteri adı veya sipariş no</label>
          <Simge ad="ara" />
          <input id="siparis-arama" type="search" value={arama} onChange={(e) => setArama(e.target.value)} />
        </div>
        <div className="alan">
          <label htmlFor="siparis-siralama">Sırala</label>
          <select id="siparis-siralama" value={siralama} onChange={(e) => setSiralama(e.target.value as Siralama)}>
            {SIRALAMALAR.map((s) => <option key={s.kod} value={s.kod}>{s.ad}</option>)}
          </select>
        </div>
      </div>

      <HataKutusu mesaj={hata} />
      {gorunenler === null ? (
        !hata && <p className="soluk">Yükleniyor…</p>
      ) : gorunenler.length === 0 ? (
        <div className="bos-durum">
          <h2>{arama.trim() ? 'Aramaya uyan sipariş yok' : durum ? 'Bu durumda sipariş yok' : 'Aktif sipariş yok'}</h2>
          {(arama.trim() || durum) && (
            <button type="button" className="dugme" onClick={() => { setArama(''); durumSec('') }}>
              Aktif siparişleri göster
            </button>
          )}
        </div>
      ) : (
        gorunenler.map((s) => (
          // Satırın tamamı siparişin ayrıntısına gider
          <Link key={s.id} to={`/siparisler/${s.id}`} className="siparis-satiri">
            <KumasSeridi kumaslar={kumaslar(s)} />
            <span>
              <strong>{s.musteriAdSoyad}</strong>
              <small>No {s.id}, {s.tadilat ? `tadilat, ${s.kalemSayisi} perde` : `${s.kalemSayisi} kalem`}</small>
              {/* Ölçü ya da montaj bekliyorsa kimin ne zaman gideceği */}
              <small>{sahaIsiOzeti(s.durum, s.sahaIsi)}</small>
            </span>
            <span className="satir-durumu"><DurumIlerlemesi durum={s.durum} /></span>
            <span className="satir-suresi"><BeklemeSuresi durum={s.durum} olusturulmaZamani={s.olusturulmaZamani} /></span>
            <span className="satir-tutari">{s.tahminiUcret == null ? 'Fiyat yok' : tl(s.tahminiUcret)}</span>
          </Link>
        ))
      )}
    </section>
  )
}
