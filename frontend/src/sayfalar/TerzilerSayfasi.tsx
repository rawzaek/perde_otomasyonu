import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { hataMesaji } from '../api/istemci.ts'
import { HESAP_BIRIMI_ADI, tl } from '../api/katalog.ts'
import { dukkaninTerzileri, type DukkanTerzisi } from '../api/terziFiyat.ts'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import Simge from '../bilesenler/Simge.tsx'

/** Patronun dükkanına bağlı terziler ve bu dükkana özel fiyatları. Fiyatları yalnız terzi değiştirebilir. */
export default function TerzilerSayfasi() {
  // Dükkanın terzileri; yüklenene kadar null
  const [terziler, setTerziler] = useState<DukkanTerzisi[] | null>(null)
  const [hata, setHata] = useState<string | null>(null)

  useEffect(() => {
    dukkaninTerzileri()
      .then(setTerziler)
      .catch((e) => setHata(hataMesaji(e, 'Terziler yüklenemedi.')))
  }, [])

  return (
    <section>
      <div className="sayfa-basligi">
        <div>
          <h1>Terziler</h1>
          <p>Dükkanınıza bağlı terziler ve size verdikleri fiyatlar. Fiyatları terzi kendi hesabından değiştirir.</p>
        </div>
        <Link to="/davet" className="dugme"><Simge ad="bilet" />Terzi davet et</Link>
      </div>

      <HataKutusu mesaj={hata} />
      {terziler === null && !hata && <p className="soluk">Yükleniyor…</p>}
      {terziler?.length === 0 && (
        <div className="bos-durum">
          <h2>Henüz bağlı terzi yok</h2>
          <p className="soluk">Davet kodu ekranından terzi kodu üretip terzinize iletin. Kodu girince burada görünür.</p>
        </div>
      )}

      <div className="terziler">
        {terziler?.map((t) => (
          <article key={t.terziId}>
            <h2>{t.adSoyad}</h2>
            <a href={`tel:${t.telefon}`}>{t.telefon}</a>
            {t.kalemler.length === 0 ? (
              <p className="soluk olcu-yok">Bu dükkan için henüz fiyat girmedi.</p>
            ) : (
              <table className="olcu-tablosu">
                <thead><tr><th>İş</th><th>Fiyat</th><th>Birim</th></tr></thead>
                <tbody>
                  {t.kalemler.map((k) => (
                    <tr key={k.id}><td>{k.ad}</td><td>{tl(k.birimFiyat)}</td><td>{HESAP_BIRIMI_ADI[k.hesapBirimi]}</td></tr>
                  ))}
                </tbody>
              </table>
            )}
          </article>
        ))}
      </div>
    </section>
  )
}
