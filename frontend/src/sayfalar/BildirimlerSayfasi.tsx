import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  BILDIRIM_GELDI, BILDIRIM_OKUNDU, bildirimleriListele, bildirimOkundu, hepsiOkundu, type Bildirim,
} from '../api/bildirim.ts'
import { hataMesaji } from '../api/istemci.ts'
import { gunlereAyir, saat } from '../bilesenler/gunler.ts'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import Simge from '../bilesenler/Simge.tsx'
import { useOturum } from '../oturum/baglam.ts'

/** Giriş yapan kişinin bildirimleri, günlere ayrılmış ve en yeni üstte. Siparişi açınca bildirim okunmuş sayılır. */
export default function BildirimlerSayfasi() {
  const { kullanici } = useOturum()
  // Bildirimler; yüklenene kadar null
  const [bildirimler, setBildirimler] = useState<Bildirim[] | null>(null)
  const [devamiVar, setDevamiVar] = useState(false)
  const [hata, setHata] = useState<string | null>(null)
  const [bekliyor, setBekliyor] = useState(false)

  useEffect(() => {
    let iptal = false
    // Sayfa açılınca ilk bildirimler gelir; açıkken yenisi gelirse listenin başına eklenir
    const yukle = () => bildirimleriListele()
      .then((c) => {
        if (iptal) return
        setBildirimler((eski) => {
          const enEski = c.bildirimler.at(-1)?.id ?? 0
          return [...c.bildirimler, ...(eski ?? []).filter((b) => b.id < enEski)]
        })
        // Daha eskiler zaten açıldıysa düğmenin durumu değişmez
        setDevamiVar((eski) => eski || c.devamiVar)
        setHata(null)
      })
      .catch((e) => { if (!iptal) setHata(hataMesaji(e, 'Bildirimler yüklenemedi.')) })
    yukle()
    window.addEventListener(BILDIRIM_GELDI, yukle)
    return () => { iptal = true; window.removeEventListener(BILDIRIM_GELDI, yukle) }
  }, [])

  async function dahaEskiler() {
    setBekliyor(true)
    try {
      const c = await bildirimleriListele(bildirimler?.at(-1)?.id)
      setBildirimler((eski) => [...(eski ?? []), ...c.bildirimler])
      setDevamiVar(c.devamiVar)
      setHata(null)
    } catch (e) {
      setHata(hataMesaji(e, 'Daha eski bildirimler yüklenemedi.'))
    } finally {
      setBekliyor(false)
    }
  }

  // Okundu isteğini gönderir, uyan bildirimleri ekranda da okundu yapar ve zile haber verir
  async function okunduYap(istek: () => Promise<void>, hangileri: (b: Bildirim) => boolean) {
    try {
      await istek()
      setBildirimler((liste) => liste?.map((b) => (hangileri(b) ? { ...b, okundu: true } : b)) ?? null)
      setHata(null)
      window.dispatchEvent(new Event(BILDIRIM_OKUNDU))
    } catch (e) {
      setHata(hataMesaji(e, 'Bildirim okundu yapılamadı.'))
    }
  }
  const biriniOku = (b: Bildirim) => okunduYap(() => bildirimOkundu(b.id), (x) => x.id === b.id)

  // Bildirimin açacağı sayfa: terzide işleri, diğerlerinde sipariş (göremeyeceği siparişte bağlantı yok)
  const baglanti = (b: Bildirim) =>
    kullanici?.rol === 'TERZI' ? { yol: '/dikis-isleri', ad: 'İşlerimi aç' }
      : b.siparisId != null ? { yol: `/siparisler/${b.siparisId}`, ad: 'Siparişi aç' } : null

  return (
    <section>
      <div className="sayfa-basligi">
        <div>
          <h1>Bildirimler</h1>
          <p>Sizi ilgilendiren gelişmeler. Buradakileri yalnız siz görürsünüz.</p>
        </div>
        <div className="dugmeler">
          {bildirimler?.some((b) => !b.okundu) && (
            <button type="button" className="dugme" onClick={() => okunduYap(hepsiOkundu, () => true)}>
              <Simge ad="onay" />
              Hepsini okundu yap
            </button>
          )}
          {/* Telefonda alt menüye sığmadığı için hareketlere buradan da gidilir */}
          {kullanici?.rol === 'PATRON' && (
            <Link to="/hareketler" className="dugme"><Simge ad="gecmis" />Kim ne yaptı</Link>
          )}
        </div>
      </div>

      <HataKutusu mesaj={hata} />
      {bildirimler === null && !hata && <p className="soluk">Yükleniyor…</p>}
      {bildirimler?.length === 0 && (
        <div className="bos-durum">
          <h2>Henüz bildirim yok</h2>
          <p className="soluk">Sizi ilgilendiren bir gelişme olunca burada görünür.</p>
        </div>
      )}

      {gunlereAyir(bildirimler ?? []).map((g) => (
        <section key={g.gun} className="gun-grubu">
          <h2>{g.gun}</h2>
          <ul className="bildirim-listesi">
            {g.kayitlar.map((b) => {
              const git = baglanti(b)
              return (
                <li key={b.id} className={b.okundu ? 'bildirim-karti' : 'bildirim-karti yeni'}>
                  <div className="bildirim-ustu">
                    <time dateTime={b.zaman}>{saat(b.zaman)}</time>
                    {!b.okundu && <span className="rozet durum-talep_alindi">Yeni</span>}
                  </div>
                  <p>{b.metin}</p>
                  {git ? (
                    <Link to={git.yol} className="dugme kucuk" onClick={() => { if (!b.okundu) biriniOku(b) }}>{git.ad}</Link>
                  ) : !b.okundu && (
                    <button type="button" className="dugme kucuk" onClick={() => biriniOku(b)}>Okundu yap</button>
                  )}
                </li>
              )
            })}
          </ul>
        </section>
      ))}
      {devamiVar && (
        <button type="button" className="dugme" disabled={bekliyor} onClick={dahaEskiler}>
          {bekliyor ? 'Yükleniyor…' : 'Daha eskileri göster'}
        </button>
      )}
    </section>
  )
}
