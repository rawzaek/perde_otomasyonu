import { useEffect, useState, type FormEvent } from 'react'
import { alanHatalariListesi, hataMesaji } from '../api/istemci.ts'
import {
  gideniSec, isiBirak, isiUstlen, randevuKaldir, randevuVer, randevuYazisi, SAHA_ISI, type SahaIsi, type SahaIsiTuru,
} from '../api/sahaIsi.ts'
import { dukkaninElemanlari, type ElemanResponse } from '../api/uyelik.ts'
import { useOturum } from '../oturum/baglam.ts'
import HataKutusu from './HataKutusu.tsx'

// Zamanı datetime-local kutusunun istediği yerel biçime çevirir (2026-12-30T14:00)
const kutuZamani = (z: Date) => new Date(z.getTime() - z.getTimezoneOffset() * 60_000).toISOString().slice(0, 16)

/** Sipariş detayındaki 'ne zaman, kim gidiyor' bölümü. Ölçü ve montaj beklenirken görünür. */
export default function SahaIsiKutusu(p: {
  siparisId: number
  tur: SahaIsiTuru
  is: SahaIsi | undefined
  // Ölçüyü daha önce başkası girdiyse eleman bu işi üstlenemez
  olcuyuBaskasiAldi: boolean
  // Değişiklikten sonra (hata alınsa da) sayfa güncel hali yükler
  degisti: () => void
}) {
  const { kullanici, yetkiVar } = useOturum()
  const [hata, setHata] = useState<string | null>(null)
  const [gonderiliyor, setGonderiliyor] = useState(false)
  const [randevuAcik, setRandevuAcik] = useState(false)

  async function yap(istek: () => Promise<unknown>) {
    setGonderiliyor(true)
    setHata(null)
    try {
      await istek()
      setRandevuAcik(false)
    } catch (e) {
      setHata(alanHatalariListesi(e)[0] ?? hataMesaji(e, 'Değişiklik kaydedilemedi.'))
    } finally {
      setGonderiliyor(false)
      p.degisti()
    }
  }

  const { yere, yetki } = SAHA_ISI[p.tur]
  const randevu = p.is?.randevuZamani ?? null
  const gidenId = p.is?.gidenId ?? null
  const patron = kullanici?.rol === 'PATRON'
  const ustlenebilir = !patron && gidenId === null && !p.olcuyuBaskasiAldi && yetkiVar('IS_USTLENME') && yetkiVar(yetki)

  return (
    <section className="dikis-kutusu" aria-label={`${yere} gidiş`}>
      <h3>{yere} gidiş</h3>
      <dl>
        <div><dt>Randevu</dt><dd>{randevu ? randevuYazisi(randevu) : 'Belli değil'}</dd></div>
        <div><dt>Giden</dt><dd>{p.is?.gidenAdSoyad ?? 'Belli değil'}</dd></div>
      </dl>
      <HataKutusu mesaj={hata} />

      {ustlenebilir && (
        <button type="button" className="dugme" disabled={gonderiliyor} onClick={() => yap(() => isiUstlen(p.siparisId, p.tur))}>
          Ben gidiyorum
        </button>
      )}
      {!patron && gidenId !== null && gidenId === kullanici?.id && (
        <button type="button" className="dugme" disabled={gonderiliyor} onClick={() => yap(() => isiBirak(p.siparisId, p.tur))}>
          İşi bırak
        </button>
      )}
      {/* key: giden değişince seçim kutusu yeni kişiyle baştan kurulur */}
      {patron && (
        <GidenSecimi key={gidenId} tur={p.tur} gidenId={gidenId} gidenAd={p.is?.gidenAdSoyad ?? ''} gonderiliyor={gonderiliyor}
          kaydet={(id) => yap(() => (id === null ? isiBirak(p.siparisId, p.tur) : gideniSec(p.siparisId, p.tur, id)))} />
      )}

      {yetkiVar('RANDEVU_OLUSTURMA') && (randevuAcik ? (
        <RandevuFormu randevu={randevu} gonderiliyor={gonderiliyor} vazgec={() => { setRandevuAcik(false); setHata(null) }}
          kaydet={(zaman) => yap(() => randevuVer(p.siparisId, p.tur, zaman))}
          kaldir={() => yap(() => randevuKaldir(p.siparisId, p.tur))} />
      ) : (
        <button type="button" className="dugme" disabled={gonderiliyor} onClick={() => setRandevuAcik(true)}>
          {randevu ? 'Randevuyu değiştir' : 'Randevu ver'}
        </button>
      ))}
    </section>
  )
}

// Müşteriyle konuşulan gün ve saat
function RandevuFormu(p: {
  randevu: string | null
  gonderiliyor: boolean
  kaydet: (zaman: string) => void
  kaldir: () => void
  vazgec: () => void
}) {
  const [zaman, setZaman] = useState(() => (p.randevu ? kutuZamani(new Date(p.randevu)) : ''))
  const [enErken] = useState(() => kutuZamani(new Date()))

  function gonder(e: FormEvent) {
    e.preventDefault()
    // Kutudaki yerel saat, dünya saatine (UTC) çevrilip gönderilir
    p.kaydet(new Date(zaman).toISOString())
  }

  return (
    <form onSubmit={gonder}>
      <div className="alan">
        <label htmlFor="randevu-zamani">Gün ve saat</label>
        <input id="randevu-zamani" type="datetime-local" value={zaman} min={enErken} required
          onChange={(e) => setZaman(e.target.value)} />
      </div>
      <div className="dugmeler">
        <button type="submit" className="dugme ana" disabled={p.gonderiliyor || !zaman}>
          {p.gonderiliyor ? 'Kaydediliyor…' : 'Randevuyu kaydet'}
        </button>
        {p.randevu && (
          <button type="button" className="dugme tehlike" disabled={p.gonderiliyor} onClick={p.kaldir}>Randevuyu kaldır</button>
        )}
        <button type="button" className="dugme" disabled={p.gonderiliyor} onClick={p.vazgec}>Vazgeç</button>
      </div>
    </form>
  )
}

// Patron gidecek kişiyi seçer: kendisi ya da girişi açık ve bu işin yetkisi olan bir eleman
function GidenSecimi(p: {
  tur: SahaIsiTuru
  gidenId: number | null
  gidenAd: string
  gonderiliyor: boolean
  kaydet: (calisanId: number | null) => void
}) {
  const { kullanici } = useOturum()
  const [elemanlar, setElemanlar] = useState<ElemanResponse[]>([])
  const [secili, setSecili] = useState(p.gidenId === null ? '' : String(p.gidenId))
  const [hata, setHata] = useState<string | null>(null)

  useEffect(() => {
    dukkaninElemanlari().then(setElemanlar).catch((e) => setHata(hataMesaji(e, 'Elemanlar yüklenemedi.')))
  }, [])

  const gidebilenler = elemanlar.filter((e) => e.aktif && e.yetkiler.includes(SAHA_ISI[p.tur].yetki))
  // Seçili kişi listede yoksa (yüklenmedi ya da yetkisi sonradan alındı) adı yine görünsün
  const listedeYok = p.gidenId !== null && p.gidenId !== kullanici?.id && !gidebilenler.some((e) => e.id === p.gidenId)

  return (
    <form onSubmit={(e) => { e.preventDefault(); p.kaydet(secili === '' ? null : Number(secili)) }}>
      <HataKutusu mesaj={hata} />
      <div className="alan">
        <label htmlFor="giden-kisi">Kim gidecek?</label>
        <select id="giden-kisi" value={secili} onChange={(e) => setSecili(e.target.value)}>
          <option value="">Belli değil</option>
          {kullanici && <option value={kullanici.id}>Ben</option>}
          {listedeYok && <option value={p.gidenId ?? ''}>{p.gidenAd}</option>}
          {gidebilenler.map((e) => <option key={e.id} value={e.id}>{e.ad} {e.soyad}</option>)}
        </select>
        <small className="soluk">Yalnız {p.tur === 'OLCU' ? 'ölçü girme' : 'teslim ve montaj'} yetkisi olan elemanlar listelenir.</small>
      </div>
      <button type="submit" className="dugme" disabled={p.gonderiliyor || secili === (p.gidenId === null ? '' : String(p.gidenId))}>
        Kişiyi kaydet
      </button>
    </form>
  )
}
