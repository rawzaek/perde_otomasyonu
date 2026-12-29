import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { hareketleriListele, type Hareket } from '../api/bildirim.ts'
import { hataMesaji } from '../api/istemci.ts'
import { gunlereAyir, saat } from '../bilesenler/gunler.ts'
import HataKutusu from '../bilesenler/HataKutusu.tsx'

/** Patronun dükkanında kim ne yaptı: saat, kişi, yapılan iş ve ilgili sipariş. Kayıtlar değiştirilemez. */
export default function HareketlerSayfasi() {
  // Hareketler; yüklenene kadar null
  const [hareketler, setHareketler] = useState<Hareket[] | null>(null)
  const [devamiVar, setDevamiVar] = useState(false)
  const [hata, setHata] = useState<string | null>(null)
  const [bekliyor, setBekliyor] = useState(false)

  // oncekiId verilmezse en yeniler gelir, verilirse daha eskiler listenin sonuna eklenir
  const yukle = useCallback((oncekiId?: number) => hareketleriListele(oncekiId)
    .then((c) => {
      setHareketler((eski) => (oncekiId ? [...(eski ?? []), ...c.hareketler] : c.hareketler))
      setDevamiVar(c.devamiVar)
      setHata(null)
    })
    .catch((e) => setHata(hataMesaji(e, 'Hareketler yüklenemedi.'))), [])
  useEffect(() => { yukle() }, [yukle])

  async function dahaEskiler() {
    setBekliyor(true)
    await yukle(hareketler?.at(-1)?.id)
    setBekliyor(false)
  }

  return (
    <section>
      <div className="sayfa-basligi">
        <div>
          <h1>Sistem hareketleri</h1>
          <p>Dükkanınızda kim, ne zaman, ne yaptı. Bu sayfayı yalnız patron görür.</p>
        </div>
      </div>

      <HataKutusu mesaj={hata} />
      {hareketler === null && !hata && <p className="soluk">Yükleniyor…</p>}
      {hareketler?.length === 0 && (
        <div className="bos-durum">
          <h2>Henüz hareket yok</h2>
          <p className="soluk">Sipariş açma, durum değiştirme, dikiş ve ödeme işlemleri yapıldıkça burada listelenir.</p>
        </div>
      )}

      {gunlereAyir(hareketler ?? []).map((g) => (
        <section key={g.gun} className="gun-grubu">
          <h2>{g.gun}</h2>
          <ul>
            {g.kayitlar.map((h) => (
              <li key={h.id} className="hareket-satiri">
                <time dateTime={h.zaman}>{saat(h.zaman)}</time>
                <strong>{h.yapanAdi ?? 'Sistem'}</strong>
                <p>{h.aciklama}</p>
                {h.siparisId != null && (
                  <Link to={`/siparisler/${h.siparisId}`}>{h.siparisId} numaralı sipariş, {h.musteriAdi}</Link>
                )}
              </li>
            ))}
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
