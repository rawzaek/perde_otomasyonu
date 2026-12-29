import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { hataMesaji } from '../api/istemci.ts'
import { tl } from '../api/katalog.ts'
import { banaVerilenler } from '../api/sahaIsi.ts'
import {
  bittiMi, DURUMLAR, SIPARIS_GOREN_YETKILER, siparisListele, type SiparisDurumKodu, type SiparisOzetResponse,
} from '../api/siparis.ts'
import { ROL_ADI, YETKILER } from '../api/uyelik.ts'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import { KumasSeridi } from '../bilesenler/KumasOrnegi.tsx'
import SahaIsiKarti from '../bilesenler/SahaIsiKarti.tsx'
import Simge from '../bilesenler/Simge.tsx'
import { BeklemeSuresi, DurumRozeti } from '../bilesenler/SiparisDurumu.tsx'
import SiparisKartelasi from '../bilesenler/SiparisKartelasi.tsx'
import TarihSaat from '../bilesenler/TarihSaat.tsx'
import TerziPanosu from '../bilesenler/TerziPanosu.tsx'
import { useSiparisKumaslari, type SiparisKumasi } from '../bilesenler/useSiparisKumaslari.ts'
import { useOturum } from '../oturum/baglam.ts'

// Ana sayfadaki aşama kutuları: teslim ve iptal edilenler dışındaki durumlar, sırasıyla
const ASAMALAR = DURUMLAR.filter((d) => !bittiMi(d.kod))
// Alttaki iki listede gösterilen en fazla sipariş sayısı
const LISTE_UZUNLUGU = 5

// Fiyatı hesaplanmış siparişlerin tahmini toplamı
const toplamUcret = (liste: SiparisOzetResponse[]) => liste.reduce((toplam, s) => toplam + (s.tahminiUcret ?? 0), 0)

/** Ana sayfa. Terzi kendi panosunu, siparişleri görebilenler sipariş panosunu, diğerleri tarih ve kendi bilgilerini görür. */
export default function AnaSayfa() {
  const { kullanici, yetkiVar } = useOturum()
  if (!kullanici) return null
  if (kullanici.rol === 'TERZI') return <TerziPanosu />
  const siparisGorur = yetkiVar(SIPARIS_GOREN_YETKILER)
  const yetkilerim = YETKILER.filter((y) => kullanici.yetkiler.includes(y.kod))

  return (
    <>
      {siparisGorur ? <SiparisPanosu /> : <KarsilamaPanosu />}

      {/* Eleman kendi yetkilerini görür */}
      {kullanici.rol === 'ELEMAN' && (
        <section className="yetki-bolumu">
          <h2>Yetkileriniz</h2>
          {yetkilerim.length === 0 ? (
            <p className="soluk">Size henüz yetki verilmemiş.</p>
          ) : (
            <ul className="etiketler">
              {yetkilerim.map((y) => <li key={y.kod}>{y.ad}</li>)}
            </ul>
          )}
          <p className="soluk">Patron yetkilerinizi değiştirirse yenileri çıkış yapıp yeniden girince görünür.</p>
        </section>
      )}
    </>
  )
}

// Sipariş görme yetkisi olmayan eleman: karşılama ve takvim
function KarsilamaPanosu() {
  const { kullanici, yetkiVar } = useOturum()
  if (!kullanici) return null
  return (
    <>
      <div className="sayfa-basligi">
        <div>
          <h1>Merhaba{kullanici.gorunenAd ? `, ${kullanici.gorunenAd}` : ''}</h1>
          <p>
            {ROL_ADI[kullanici.rol]}
            {kullanici.dukkanAd && `, ${kullanici.dukkanAd}`}
          </p>
        </div>
        {/* Siparişleri göremeyen ama sipariş açabilen eleman için kısayollar */}
        {yetkiVar('SIPARIS_OLUSTURMA') && <KisayolDugmeleri />}
      </div>
      <TarihSaat />
    </>
  )
}

// Başlığın yanındaki iki kısayol: yeni müşteri ve yeni sipariş
function KisayolDugmeleri() {
  return (
    <div className="dugmeler">
      <Link to="/musteri?yeni=1" className="dugme"><Simge ad="kisiEkle" />Yeni müşteri</Link>
      <Link to="/siparisler/yeni" className="dugme ana"><Simge ad="arti" />Yeni sipariş</Link>
    </div>
  )
}

// Sipariş panosu: kumaş kartelası, aşama kutuları, en uzun bekleyenler ve son açılanlar
function SiparisPanosu() {
  const { kullanici, yetkiVar } = useOturum()
  // Aktif siparişler; yüklenene kadar null
  const [siparisler, setSiparisler] = useState<SiparisOzetResponse[] | null>(null)
  const [hata, setHata] = useState<string | null>(null)
  // Bugünün yazılışı (ör. 22 Aralık Salı)
  const [bugun] = useState(() =>
    new Date().toLocaleDateString('tr-TR', { day: 'numeric', month: 'long', weekday: 'long' }))

  useEffect(() => {
    // Ayrı bir özet ucu yok: aktif siparişler listelenir, sayılar ve toplamlar buradan çıkarılır
    siparisListele()
      .then(setSiparisler)
      .catch((e) => setHata(hataMesaji(e, 'Siparişler yüklenemedi.')))
  }, [])

  // En eski sipariş başta; eşitlikte numarası küçük olan önce gelir
  const eskidenYeniye = useMemo(
    () => [...(siparisler ?? [])].sort((a, b) =>
      a.olusturulmaZamani.localeCompare(b.olusturulmaZamani) || a.id - b.id),
    [siparisler],
  )
  const kumaslar = useSiparisKumaslari(eskidenYeniye)

  const siparisAcar = yetkiVar('SIPARIS_OLUSTURMA')
  // Elemanın gideceği en yakın ölçü ya da montaj; patronda ve işi olmayanda boş
  const siradakiIs = kullanici?.rol === 'ELEMAN' ? banaVerilenler(eskidenYeniye, kullanici.id)[0] : undefined
  // Her aşamadaki siparişler, ASAMALAR ile aynı sırada
  const asamadakiler = ASAMALAR.map((a) => eskidenYeniye.filter((s) => s.durum === a.kod))
  const olcuBekleyen = eskidenYeniye.filter((s) => s.durum === 'OLCU_BEKLIYOR').length

  // Günün işi başlıkta söylenir; siparişler gelene kadar karşılama yazısı durur
  const baslik = siparisler === null
    ? 'Merhaba'
    : olcuBekleyen > 0 ? `${olcuBekleyen} sipariş ölçü bekliyor` : 'Ölçü bekleyen sipariş yok'

  return (
    <>
      <div className="sayfa-basligi">
        <div>
          <h1>{baslik}</h1>
          <p>
            Merhaba{kullanici?.gorunenAd ? ` ${kullanici.gorunenAd}` : ''}, bugün {bugun}.
            {eskidenYeniye.length > 0 &&
              ` ${eskidenYeniye.length} aktif siparişin tahmini toplamı ${tl(toplamUcret(eskidenYeniye))}.`}
          </p>
        </div>
        {siparisAcar && <KisayolDugmeleri />}
      </div>

      <HataKutusu mesaj={hata} />
      {siparisler === null && !hata && <p className="soluk">Yükleniyor…</p>}

      {siradakiIs && (
        <section className="siradaki-is">
          <div className="liste-basligi">
            <h2>Sıradaki işiniz</h2>
            <Link to="/islerim">Tüm işlerim</Link>
          </div>
          <SahaIsiKarti siparis={siradakiIs} />
        </section>
      )}

      {siparisler?.length === 0 && (
        <div className="bos-durum">
          <h2>Kartela boş</h2>
          <p className="soluk">İlk sipariş açılınca kumaşı burada görünür.</p>
        </div>
      )}

      {eskidenYeniye.length > 0 && (
        <>
          <SiparisKartelasi siparisler={eskidenYeniye} kumaslar={kumaslar} />

          {/* Aşama kutuları: basınca süzülmüş listeye gider */}
          <nav className="asamalar" aria-label="Aşamalarına göre aktif siparişler">
            {ASAMALAR.map((asama, i) => (
              <AsamaKutusu key={asama.kod} kod={asama.kod} ad={asama.ad} siparisler={asamadakiler[i]} />
            ))}
          </nav>

          <div className="iki-liste">
            <SiparisListesi baslik="En uzun bekleyenler" tumuBaglantisi kumaslar={kumaslar}
              siparisler={eskidenYeniye.slice(0, LISTE_UZUNLUGU)} />
            <SiparisListesi baslik="Son açılan siparişler" kumaslar={kumaslar}
              siparisler={eskidenYeniye.slice(-LISTE_UZUNLUGU).reverse()} />
          </div>
        </>
      )}
    </>
  )
}

// Bir aşamadaki sipariş sayısı ve tahmini toplamı
function AsamaKutusu({ kod, ad, siparisler }: { kod: SiparisDurumKodu; ad: string; siparisler: SiparisOzetResponse[] }) {
  return (
    <Link to={`/siparisler?durum=${kod}`} className={`asama durum-${kod.toLowerCase()}`}>
      <span className="asama-adi">{ad}<Simge ad="sagOk" /></span>
      <span className="asama-degerleri">
        <strong>{siparisler.length}</strong>
        <span>{tl(toplamUcret(siparisler))}</span>
      </span>
    </Link>
  )
}

// Ana sayfanın altındaki kısa sipariş listelerinden biri
function SiparisListesi(p: {
  baslik: string
  siparisler: SiparisOzetResponse[]
  kumaslar: (s: SiparisOzetResponse) => SiparisKumasi[] | undefined
  tumuBaglantisi?: boolean
}) {
  return (
    <section>
      <div className="liste-basligi">
        <h2>{p.baslik}</h2>
        {p.tumuBaglantisi && <Link to="/siparisler">Tüm siparişler</Link>}
      </div>
      {p.siparisler.map((s) => (
        <Link key={s.id} to={`/siparisler/${s.id}`} className="siparis-satiri kisa">
          <KumasSeridi kumaslar={p.kumaslar(s)} />
          <span>
            <strong>{s.musteriAdSoyad}</strong>
            <small><DurumRozeti durum={s.durum} /> {s.tahminiUcret == null ? 'Fiyat yok' : tl(s.tahminiUcret)}</small>
          </span>
          <BeklemeSuresi durum={s.durum} olusturulmaZamani={s.olusturulmaZamani} />
        </Link>
      ))}
    </section>
  )
}
