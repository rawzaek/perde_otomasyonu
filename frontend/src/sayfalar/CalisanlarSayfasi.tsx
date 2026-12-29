import { useEffect, useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { hataMesaji } from '../api/istemci.ts'
import {
  dukkaninElemanlari, elemanGirisIzni, elemanYetkileri, YETKILER, type ElemanResponse, type Yetki,
} from '../api/uyelik.ts'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import Simge from '../bilesenler/Simge.tsx'
import YetkiSecimi from '../bilesenler/YetkiSecimi.tsx'

/** Patronun elemanları: yetkilerini değiştirir, ayrılanın girişini kapatır. Terziler kendi sayfasındadır. */
export default function CalisanlarSayfasi() {
  // Dükkanın elemanları; yüklenene kadar null
  const [elemanlar, setElemanlar] = useState<ElemanResponse[] | null>(null)
  const [hata, setHata] = useState<string | null>(null)

  useEffect(() => {
    dukkaninElemanlari()
      .then(setElemanlar)
      .catch((e) => setHata(hataMesaji(e, 'Çalışanlar yüklenemedi.')))
  }, [])

  // Kaydedilen elemanın yeni hâlini listedeki eskisinin yerine koyar
  const guncelle = (yeni: ElemanResponse) =>
    setElemanlar((liste) => liste?.map((e) => (e.id === yeni.id ? yeni : e)) ?? null)

  return (
    <section>
      <div className="sayfa-basligi">
        <div>
          <h1>Çalışanlar</h1>
          <p>Elemanlarınız ve yapabildikleri işler. Yetki değişikliği, eleman çıkış yapıp yeniden girince geçerli olur.</p>
        </div>
        <Link to="/davet" className="dugme"><Simge ad="bilet" />Eleman davet et</Link>
      </div>

      <HataKutusu mesaj={hata} />
      {elemanlar === null && !hata && <p className="soluk">Yükleniyor…</p>}
      {elemanlar?.length === 0 && (
        <div className="bos-durum">
          <h2>Henüz elemanınız yok</h2>
          <p className="soluk">Davet kodu ekranından eleman kodu üretip iletin. Kodla kaydolan eleman burada görünür.</p>
        </div>
      )}

      <div className="terziler">
        {elemanlar?.map((e) => <ElemanKarti key={e.id} eleman={e} guncelle={guncelle} />)}
      </div>
    </section>
  )
}

// Bir eleman: iletişim bilgileri, yetkileri ve patronun yapabildiği işlemler
function ElemanKarti({ eleman, guncelle }: { eleman: ElemanResponse; guncelle: (yeni: ElemanResponse) => void }) {
  // Kartta açık olan bölüm: yetki formu, girişi kapatma sorusu ya da hiçbiri
  const [acik, setAcik] = useState<'yetkiler' | 'kapatma' | null>(null)
  // Formda işaretli yetkiler; form açılırken elemanın kayıtlı yetkileriyle başlar
  const [secili, setSecili] = useState<Yetki[]>([])
  const [mesaj, setMesaj] = useState<string | null>(null)
  const [hata, setHata] = useState<string | null>(null)
  const [gonderiliyor, setGonderiliyor] = useState(false)

  const adSoyad = `${eleman.ad} ${eleman.soyad}`
  const verilenler = YETKILER.filter((y) => eleman.yetkiler.includes(y.kod))

  function ac(bolum: 'yetkiler' | 'kapatma') {
    setSecili(eleman.yetkiler)
    setMesaj(null)
    setHata(null)
    setAcik(bolum)
  }

  // Değişikliği gönderir; başarılıysa listeyi günceller ve açık bölümü kapatır
  async function kaydet(istek: () => Promise<ElemanResponse>, basari: string) {
    setGonderiliyor(true)
    setMesaj(null)
    setHata(null)
    try {
      guncelle(await istek())
      setMesaj(basari)
      setAcik(null)
    } catch (e) {
      setHata(hataMesaji(e, 'Değişiklik kaydedilemedi.'))
    } finally {
      setGonderiliyor(false)
    }
  }

  function yetkileriKaydet(e: FormEvent) {
    e.preventDefault()
    kaydet(() => elemanYetkileri(eleman.id, secili), 'Yetkiler kaydedildi. Eleman yeniden girince geçerli olur.')
  }

  return (
    <article className="eleman-karti">
      <h2>{adSoyad} {!eleman.aktif && <span className="rozet durum-iptal_edildi">Girişi kapalı</span>}</h2>
      <p className="iletisim">
        <a href={`tel:${eleman.telefon}`}>{eleman.telefon}</a>
        <a href={`mailto:${eleman.eposta}`}>{eleman.eposta}</a>
      </p>

      {acik !== 'yetkiler' && (verilenler.length === 0 ? (
        <p className="soluk">Henüz yetki verilmemiş.</p>
      ) : (
        <ul className="etiketler">{verilenler.map((y) => <li key={y.kod}>{y.ad}</li>)}</ul>
      ))}

      {mesaj && <p className="bildirim basari" role="status">{mesaj}</p>}
      <HataKutusu mesaj={hata} />

      {acik === null && (
        <div className="dugmeler">
          <button type="button" className="dugme" disabled={gonderiliyor} onClick={() => ac('yetkiler')}>
            <Simge ad="kalem" />Yetkileri düzenle
          </button>
          {eleman.aktif ? (
            <button type="button" className="dugme tehlike" disabled={gonderiliyor} onClick={() => ac('kapatma')}>
              Girişini kapat
            </button>
          ) : (
            <button type="button" className="dugme" disabled={gonderiliyor}
              onClick={() => kaydet(() => elemanGirisIzni(eleman.id, true), 'Giriş yeniden açıldı.')}>
              Girişini aç
            </button>
          )}
        </div>
      )}

      {acik === 'yetkiler' && (
        <form className="form" onSubmit={yetkileriKaydet}>
          <YetkiSecimi baslik="Yapabileceği işler" secili={secili} degistir={setSecili} />
          <div className="dugmeler">
            <button type="submit" className="dugme ana" disabled={gonderiliyor}>{gonderiliyor ? 'Kaydediliyor…' : 'Kaydet'}</button>
            <button type="button" className="dugme" disabled={gonderiliyor} onClick={() => setAcik(null)}>Vazgeç</button>
          </div>
        </form>
      )}

      {/* Kapatmadan önce ne olacağı söylenir */}
      {acik === 'kapatma' && (
        <>
          <p>
            {adSoyad} bir daha giriş yapamaz. Kayıtları silinmez, girişi istediğiniz zaman yeniden açabilirsiniz.
            Şu an oturumu açıksa en fazla 24 saat daha kullanabilir.
          </p>
          <div className="dugmeler">
            <button type="button" className="dugme tehlike" disabled={gonderiliyor}
              onClick={() => kaydet(() => elemanGirisIzni(eleman.id, false), 'Giriş kapatıldı.')}>
              Evet, girişini kapat
            </button>
            <button type="button" className="dugme" disabled={gonderiliyor} onClick={() => setAcik(null)}>Vazgeç</button>
          </div>
        </>
      )}
    </article>
  )
}
