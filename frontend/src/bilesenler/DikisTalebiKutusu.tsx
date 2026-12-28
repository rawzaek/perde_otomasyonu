import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { dikisTalebiGeriCek, dikisTalebiGonder, type DikisTalebi, type DikisTalebiDurumKodu } from '../api/dikisTalebi.ts'
import { hataMesaji } from '../api/istemci.ts'
import { tl } from '../api/katalog.ts'
import { dukkaninTerzileri, type DukkanTerzisi, type TerziFiyatKalemi } from '../api/terziFiyat.ts'
import HataKutusu from './HataKutusu.tsx'

// Talep durumunun dükkana görünen adı ve etiketinin rengi (index.css'teki sipariş durumu renkleri kullanılır)
const DURUM: Record<DikisTalebiDurumKodu, { ad: string; renk: string }> = {
  BEKLIYOR: { ad: 'Terzi bekleniyor', renk: 'durum-olcu_bekliyor' },
  KABUL_EDILDI: { ad: 'Dikiliyor', renk: 'durum-hazirlaniyor' },
  TAMAMLANDI: { ad: 'Terzide hazır', renk: 'durum-teslim_edildi' },
  IPTAL_EDILDI: { ad: 'İptal edildi', renk: 'durum-iptal_edildi' },
}

/** Sipariş detayındaki dikiş bölümü: patron terzilere gönderir ya da geri çeker, eleman yalnız durumu görür. */
export default function DikisTalebiKutusu(p: {
  siparisId: number
  talep: DikisTalebi | null
  // Verilen terzi fiyatlarıyla bu işin ücreti; terzinin eksik fiyatı varsa null
  ucret: (fiyatlar: TerziFiyatKalemi[]) => number | null
  patron: boolean
  // Gönderme ya da geri çekmeden sonra (hata alınsa da) sayfa güncel hali yükler
  degisti: () => void
}) {
  const [hata, setHata] = useState<string | null>(null)
  const [gonderiliyor, setGonderiliyor] = useState(false)

  async function yap(istek: () => Promise<unknown>, hataYazisi: string) {
    setGonderiliyor(true)
    setHata(null)
    try {
      await istek()
    } catch (e) {
      setHata(hataMesaji(e, hataYazisi))
    } finally {
      setGonderiliyor(false)
      p.degisti()
    }
  }

  const { talep } = p
  return (
    <section className="dikis-kutusu" aria-label="Dikiş">
      <div className="kalem-basligi">
        <h3>Dikiş</h3>
        {talep && <span className={`rozet ${DURUM[talep.durum].renk}`}>{DURUM[talep.durum].ad}</span>}
      </div>
      <HataKutusu mesaj={hata} />
      {talep ? (
        <>
          <p>
            {talep.kabulEdenAdSoyad
              ? <><strong>{talep.kabulEdenAdSoyad}</strong>{talep.ucret != null && `, dikiş ücreti ${tl(talep.ucret)}`}</>
              : `Gönderildi: ${talep.terziler.join(', ')}. İlk kabul eden alır.`}
          </p>
          {talep.durum !== 'TAMAMLANDI' && <p className="soluk">Dikiş bitmeden sipariş ilerletilemez.</p>}
          {p.patron && talep.durum === 'BEKLIYOR' && (
            <button type="button" className="dugme" disabled={gonderiliyor}
              onClick={() => yap(() => dikisTalebiGeriCek(p.siparisId), 'Talep geri çekilemedi.')}>
              {gonderiliyor ? 'Geri çekiliyor…' : 'Talebi geri çek'}
            </button>
          )}
        </>
      ) : (
        <TerziSecimi ucret={p.ucret} gonderiliyor={gonderiliyor}
          gonder={(idler) => yap(() => dikisTalebiGonder(p.siparisId, idler), 'Terzilere gönderilemedi.')} />
      )}
    </section>
  )
}

// Dükkana bağlı terzilerden bir ya da birkaçını seçip gönderme
function TerziSecimi(p: {
  ucret: (fiyatlar: TerziFiyatKalemi[]) => number | null
  gonderiliyor: boolean
  gonder: (terziIdler: number[]) => void
}) {
  const [terziler, setTerziler] = useState<DukkanTerzisi[] | null>(null)
  const [secilenler, setSecilenler] = useState<number[]>([])
  const [hata, setHata] = useState<string | null>(null)

  useEffect(() => {
    dukkaninTerzileri().then(setTerziler).catch((e) => setHata(hataMesaji(e, 'Terziler yüklenemedi.')))
  }, [])

  if (hata) return <HataKutusu mesaj={hata} />
  if (!terziler) return <p className="soluk">Terziler yükleniyor…</p>
  if (terziler.length === 0) {
    return <p className="soluk">Dükkana bağlı terzi yok. <Link to="/davet">Terzi davet edin</Link>.</p>
  }

  return (
    <form onSubmit={(e) => { e.preventDefault(); p.gonder(secilenler) }}>
      <p className="soluk">Seçtiğiniz terzilerden ilk kabul eden işi alır.</p>
      <fieldset className="yetkiler">
        <legend>Terziler</legend>
        {terziler.map((t) => {
          const ucret = p.ucret(t.kalemler)
          return (
            <label key={t.terziId}>
              <input type="checkbox" checked={secilenler.includes(t.terziId)}
                onChange={(e) => setSecilenler((s) => e.target.checked ? [...s, t.terziId] : s.filter((x) => x !== t.terziId))} />
              <span>
                {t.adSoyad}{' '}
                <small className="soluk">{ucret == null ? 'Bu iş için fiyatı eksik' : tl(ucret)}</small>
              </span>
            </label>
          )
        })}
      </fieldset>
      <button type="submit" className="dugme" disabled={p.gonderiliyor || secilenler.length === 0}>
        {p.gonderiliyor ? 'Gönderiliyor…' : 'Terzilere gönder'}
      </button>
    </form>
  )
}
