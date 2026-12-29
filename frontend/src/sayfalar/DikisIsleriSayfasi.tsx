import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  dikisIslerim, dikisKabulEt, dikisTamamla, type DikilecekUrun, type DikisIsi, type DikisTalebiDurumKodu,
} from '../api/dikisTalebi.ts'
import { hataMesaji } from '../api/istemci.ts'
import { tl } from '../api/katalog.ts'
import HataKutusu from '../bilesenler/HataKutusu.tsx'

// Sayfadaki sekmeler ve her birinde görünen iş durumları
const SEKMELER: { ad: string; durumlar: DikisTalebiDurumKodu[]; bos: string }[] = [
  { ad: 'Yeni işler', durumlar: ['BEKLIYOR'], bos: 'Bekleyen yeni iş yok. Dükkan iş gönderince burada görünür.' },
  { ad: 'Aldıklarım', durumlar: ['KABUL_EDILDI'], bos: 'Şu an üzerinizde iş yok.' },
  { ad: 'Bitenler', durumlar: ['TAMAMLANDI', 'IPTAL_EDILDI'], bos: 'Henüz biten iş yok.' },
]
// Sayıyı Türkçe ondalıkla yazar; boşsa tire
const sayi = (n: number | null) => (n == null ? '-' : n.toLocaleString('tr-TR'))
const tarih = (zaman: string) => new Date(zaman).toLocaleDateString('tr-TR', { day: 'numeric', month: 'long' })

/**
 * Terzinin dikiş işleri: dükkanların gönderdiği yeni işler, üzerindekiler ve bitenler.
 * Yeni iş seçilen bütün terzilere aynı anda gider, ilk kabul eden alır.
 */
export default function DikisIsleriSayfasi() {
  // Bütün işler; yüklenene kadar null
  const [isler, setIsler] = useState<DikisIsi[] | null>(null)
  const [sekme, setSekme] = useState(0)
  const [mesaj, setMesaj] = useState<string | null>(null)
  const [hata, setHata] = useState<string | null>(null)
  const [gonderiliyor, setGonderiliyor] = useState(false)

  const yukle = useCallback(
    () => dikisIslerim().then(setIsler).catch((e) => setHata(hataMesaji(e, 'İşleriniz yüklenemedi.'))),
    [],
  )
  useEffect(() => { yukle() }, [yukle])

  // Kabul ya da tamamlama: isteği gönderir, listeyi yeniler, işin geçtiği sekmeyi açar
  async function yap(istek: () => Promise<DikisIsi>, basari: string, yeniSekme: number) {
    setGonderiliyor(true)
    setHata(null)
    setMesaj(null)
    try {
      await istek()
      setMesaj(basari)
      setSekme(yeniSekme)
    } catch (e) {
      setHata(hataMesaji(e, 'İşlem yapılamadı.'))
    } finally {
      // Hata alınsa da yenilenir: işi başka terzi almış olabilir
      await yukle()
      setGonderiliyor(false)
    }
  }

  const sekmedekiler = (i: number) => (isler ?? []).filter((t) => SEKMELER[i].durumlar.includes(t.durum))
  const gorunenler = sekmedekiler(sekme)

  return (
    <section>
      <div className="sayfa-basligi">
        <div>
          <h1>İşlerim</h1>
          <p>Dükkanların size gönderdiği dikiş işleri. Yeni bir işi ilk kabul eden terzi alır.</p>
        </div>
      </div>

      <div className="sekmeler" role="group" aria-label="İşler">
        {SEKMELER.map((s, i) => (
          <button key={s.ad} type="button" aria-pressed={i === sekme}
            onClick={() => { setSekme(i); setMesaj(null); setHata(null) }}>
            {s.ad} ({sekmedekiler(i).length})
          </button>
        ))}
      </div>

      {mesaj && <p className="bildirim basari" role="status">{mesaj}</p>}
      <HataKutusu mesaj={hata} />
      {isler === null && !hata && <p className="soluk">Yükleniyor…</p>}
      {isler !== null && gorunenler.length === 0 && <p className="soluk">{SEKMELER[sekme].bos}</p>}

      <div className="terziler">
        {gorunenler.map((is) => (
          <article key={is.id}>
            <div className="kalem-basligi">
              <h2>{is.dukkanAd} {is.tadilat && <span className="rozet durum-montaj_bekliyor">Tadilat</span>}</h2>
              {is.durum !== 'IPTAL_EDILDI' && is.ucret != null && <strong>{tl(is.ucret)}</strong>}
            </div>
            <p className="soluk">
              Müşteri: {is.musteriAd}. {tarih(is.gonderilmeZamani)} günü gönderildi.
              {is.tadilat
                ? ' Müşterinin kendi perdesinde değişiklik yapılacak.'
                : ` Toplam ${sayi(is.kumasMetresi)} m kumaş${is.birimFiyat == null ? '' : `, metresi ${tl(is.birimFiyat)}`}.`}
            </p>
            {is.urunler.map((u) => <Urun key={u.id} urun={u} />)}

            {is.durum === 'BEKLIYOR' && (is.ucret == null ? (
              <p className="bildirim uyari">
                <span>
                  Kabul edebilmek için bu dükkana şu adla {is.tadilat ? 'adet, perde ya da düğme' : 'metre'} başı fiyat girin:{' '}
                  {is.eksikFiyatlar.join(', ')}.
                </span>
                <Link to={`/fiyat-listem?dukkan=${is.dukkanId}`} className="dugme kucuk">Fiyat gir</Link>
              </p>
            ) : (
              <OnayliDugme yazi="Kabul et" soru={`İşi ${tl(is.ucret)} karşılığında alıyorsunuz. Sonra bırakamazsınız.`}
                kapali={gonderiliyor} yap={() => yap(() => dikisKabulEt(is.id), 'İş sizin. Kolay gelsin!', 1)} />
            ))}
            {is.durum === 'KABUL_EDILDI' && (
              <OnayliDugme yazi="Dikiş bitti" soru="Dükkan bu işi terzide hazır görecek. Bu geri alınamaz."
                kapali={gonderiliyor} yap={() => yap(() => dikisTamamla(is.id), 'İş tamamlandı, dükkan hazır olduğunu görüyor.', 2)} />
            )}
            {is.durum === 'TAMAMLANDI' && is.tamamlanmaZamani && <p><strong>{tarih(is.tamamlanmaZamani)} günü bitti.</strong></p>}
            {is.durum === 'IPTAL_EDILDI' && <p className="bildirim uyari">Sipariş iptal edildi, dikmeyin.</p>}
          </article>
        ))}
      </div>
    </section>
  )
}

// Terzinin yapacağı bir ürün: dikişte kumaş ve cam ölçüleri, tadilatta yapılacak işlemler
function Urun({ urun }: { urun: DikilecekUrun }) {
  if (urun.islemler.length > 0) {
    return (
      <>
        <h3>{urun.odaAdi}</h3>
        <p className="soluk">{urun.kumasAd}{urun.aciklama && `, ${urun.aciklama}`}</p>
        <table className="olcu-tablosu">
          <thead><tr><th>İşlem</th><th>Yeni ölçü</th><th>Adet</th></tr></thead>
          <tbody>
            {urun.islemler.map((i) => (
              <tr key={i.id}><td>{i.ad}</td><td>{i.yeniOlcu == null ? '-' : `${sayi(i.yeniOlcu)} cm`}</td><td>{i.adet}</td></tr>
            ))}
          </tbody>
        </table>
      </>
    )
  }
  return (
    <>
      <h3>{urun.odaAdi}</h3>
      <p className="soluk">{urun.urunTuruAd}, {urun.kumasAd}, {sayi(urun.kumasMetresi)} m</p>
      <table className="olcu-tablosu">
        <thead><tr><th>Cam</th><th>En</th><th>Boy</th><th>Pile</th></tr></thead>
        <tbody>
          {urun.olculer.map((o) => (
            <tr key={o.id}>
              <td>{o.camAciklamasi ?? 'Belirtilmedi'}</td><td>{sayi(o.en)} cm</td><td>{sayi(o.boy)} cm</td><td>{sayi(o.pileOrani)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  )
}

// Geri alınamayan işler için iki adımlı düğme: ilk basışta ne olacağını yazar, ikincide yapar
function OnayliDugme(p: { yazi: string; soru: string; kapali: boolean; yap: () => void }) {
  const [soruluyor, setSoruluyor] = useState(false)
  if (!soruluyor) {
    return <button type="button" className="dugme ana" disabled={p.kapali} onClick={() => setSoruluyor(true)}>{p.yazi}</button>
  }
  return (
    <>
      <p>{p.soru}</p>
      <div className="dugmeler">
        <button type="button" className="dugme ana" disabled={p.kapali} onClick={p.yap}>Evet, {p.yazi.toLocaleLowerCase('tr')}</button>
        <button type="button" className="dugme" onClick={() => setSoruluyor(false)}>Vazgeç</button>
      </div>
    </>
  )
}
