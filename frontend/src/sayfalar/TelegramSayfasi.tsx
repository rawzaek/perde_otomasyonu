import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import {
  telegramBaglantisiOlustur, telegramDurumu, telegramKaldir, type TelegramBaglantisi, type TelegramDurumu,
} from '../api/bildirim.ts'
import { hataMesaji } from '../api/istemci.ts'
import { musteriGetir, type MusteriResponse } from '../api/uyelik.ts'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import Simge from '../bilesenler/Simge.tsx'

const tarihSaat = (zaman: string) =>
  new Date(zaman).toLocaleString('tr-TR', { day: 'numeric', month: 'long', hour: '2-digit', minute: '2-digit' })

/**
 * Bir müşterinin Telegram'ını bağlama. Müşteriye tek kullanımlık bağlantı gönderilir; müşteri Telegram'da
 * "Başlat"a basınca sayfa kendiliğinden "Bağlı" olur. Bot henüz açılmadıysa bağlantı oluşturulamaz.
 */
export default function TelegramSayfasi() {
  const musteriId = Number(useParams().id)
  const [musteri, setMusteri] = useState<MusteriResponse | null>(null)
  const [durum, setDurum] = useState<TelegramDurumu | null>(null)
  // Az önce oluşturulan bağlantı; sayfadan çıkınca unutulur, gerekirse yenisi oluşturulur
  const [baglanti, setBaglanti] = useState<TelegramBaglantisi | null>(null)
  const [hata, setHata] = useState<string | null>(null)
  const [gonderiliyor, setGonderiliyor] = useState(false)
  // "Bağlantıyı kaldır"a basıldı, onay bekleniyor
  const [kaldirmaSoruluyor, setKaldirmaSoruluyor] = useState(false)

  useEffect(() => {
    Promise.all([musteriGetir(musteriId), telegramDurumu(musteriId)])
      .then(([m, d]) => { setMusteri(m); setDurum(d) })
      .catch((e) => setHata(hataMesaji(e, 'Müşteri yüklenemedi.')))
  }, [musteriId])

  // Bağlantı gönderildikten sonra müşterinin bağlanıp bağlanmadığına 4 saniyede bir bakılır
  const bekleniyor = baglanti !== null && !durum?.bagli
  useEffect(() => {
    if (!bekleniyor) return
    const zamanlayici = window.setInterval(() => { telegramDurumu(musteriId).then(setDurum).catch(() => {}) }, 4000)
    return () => window.clearInterval(zamanlayici)
  }, [bekleniyor, musteriId])

  // Ortak istek kalıbı: düğmeleri kilitler, hatayı gösterir
  async function yap(istek: () => Promise<void>, yedekMesaj: string) {
    setGonderiliyor(true)
    setHata(null)
    try {
      await istek()
    } catch (e) {
      setHata(hataMesaji(e, yedekMesaj))
    } finally {
      setGonderiliyor(false)
    }
  }
  const olustur = () =>
    yap(async () => setBaglanti(await telegramBaglantisiOlustur(musteriId)), 'Bağlantı oluşturulamadı.')
  const kaldir = () => yap(async () => {
    await telegramKaldir(musteriId)
    setDurum((d) => (d ? { ...d, bagli: false } : d))
    setBaglanti(null)
    setKaldirmaSoruluyor(false)
  }, 'Telegram kaldırılamadı.')

  return (
    <section>
      <Link to="/musteri" className="geri"><Simge ad="solOk" />Müşteriler</Link>
      <div className="sayfa-basligi">
        <div>
          <h1>Telegram bağlama</h1>
          {musteri && <p>{musteri.ad} {musteri.soyad}, {musteri.telefon}</p>}
        </div>
        {durum && (
          <span className={`rozet ${durum.bagli ? 'durum-teslim_edildi' : 'durum-iptal_edildi'}`} role="status">
            {durum.bagli ? 'Bağlı' : 'Bağlı değil'}
          </span>
        )}
      </div>

      <HataKutusu mesaj={hata} />
      {durum === null && !hata && <p className="soluk">Yükleniyor…</p>}

      {durum && !durum.botHazir && (
        <p className="bildirim uyari">
          Dükkanın Telegram botu henüz açılmadı. Bot açılınca müşteriye gönderilecek bağlantı bu sayfadan oluşturulur.
        </p>
      )}

      {durum?.bagli && (
        <div className="telegram-kutusu">
          <h2>Müşterinin Telegram hesabı bağlı</h2>
          <p>Yanlış kişi bağlandıysa ya da müşteri istemiyorsa kaldırabilirsiniz.</p>
          {kaldirmaSoruluyor ? (
            <>
              <p><strong>Kaldırılsın mı? Yeniden bağlamak için yeni bağlantı göndermeniz gerekir.</strong></p>
              <div className="dugmeler">
                <button type="button" className="dugme tehlike" disabled={gonderiliyor} onClick={kaldir}>Evet, kaldır</button>
                <button type="button" className="dugme" onClick={() => setKaldirmaSoruluyor(false)}>Vazgeç</button>
              </div>
            </>
          ) : (
            <button type="button" className="dugme" onClick={() => setKaldirmaSoruluyor(true)}>Telegram'ı kaldır</button>
          )}
        </div>
      )}

      {durum?.botHazir && !durum.bagli && (
        <ol className="telegram-adimlari">
          <li>
            <span className="adim-no" aria-hidden="true">1</span>
            <div>
              <h2>Bağlantı oluşturun</h2>
              <p>Bağlantı yalnız bu müşteriye aittir ve bir kez kullanılır.</p>
              <button type="button" className={baglanti ? 'dugme' : 'dugme ana'} disabled={gonderiliyor} onClick={olustur}>
                <Simge ad="gonder" />
                {baglanti ? 'Yeni bağlantı oluştur' : 'Bağlantı oluştur'}
              </button>
            </div>
          </li>
          <li>
            <span className="adim-no" aria-hidden="true">2</span>
            <div>
              <h2>Müşteriye gönderin</h2>
              {baglanti
                ? <BaglantiKutusu key={baglanti.adres} baglanti={baglanti} />
                : <p>Oluşturduğunuz bağlantı burada görünür. SMS ya da WhatsApp ile iletebilirsiniz.</p>}
            </div>
          </li>
          <li>
            <span className="adim-no" aria-hidden="true">3</span>
            <div>
              <h2>Müşteri "Başlat"a bassın</h2>
              <p>Bağlantı müşterinin Telegram'ında botu açar. "Başlat"a basınca bu sayfada "Bağlı" yazar.</p>
              {baglanti && <p role="status"><strong>Müşteri bekleniyor…</strong></p>}
            </div>
          </li>
        </ol>
      )}
    </section>
  )
}

// Oluşan bağlantı: adresi, son geçerlilik zamanı, kopyalama ve (telefonda) paylaşma düğmesi
function BaglantiKutusu({ baglanti }: { baglanti: TelegramBaglantisi }) {
  const [sonuc, setSonuc] = useState<'kopyalandi' | 'kopyalanamadi' | null>(null)

  async function kopyala() {
    try {
      // Tarayıcı panoya yalnız güvenli adreste (https ya da localhost) izin verir
      await navigator.clipboard.writeText(baglanti.adres)
      setSonuc('kopyalandi')
    } catch {
      setSonuc('kopyalanamadi')
    }
  }

  return (
    <>
      <p className="telegram-adresi">{baglanti.adres}</p>
      <p className="soluk">Son geçerlilik: {tarihSaat(baglanti.gecerlilikBitisi)}</p>
      <div className="dugmeler">
        <button type="button" className="dugme ana" onClick={kopyala}>
          <Simge ad={sonuc === 'kopyalandi' ? 'onay' : 'kopya'} />
          {sonuc === 'kopyalandi' ? 'Kopyalandı' : 'Bağlantıyı kopyala'}
        </button>
        {'share' in navigator && (
          // Kişi paylaşmaktan vazgeçerse tarayıcı hata verir; yapılacak bir şey yok
          <button type="button" className="dugme" onClick={() => navigator.share({ url: baglanti.adres }).catch(() => {})}>
            Paylaş
          </button>
        )}
      </div>
      {sonuc === 'kopyalanamadi' && <p role="alert">Kopyalanamadı. Adresi seçip elle kopyalayın.</p>}
    </>
  )
}
