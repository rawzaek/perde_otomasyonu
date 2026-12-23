import { useEffect, useRef, useState, type ChangeEvent, type ReactNode } from 'react'
import { GorselHatasi, gorselKucult, type HazirGorsel } from './gorselKucult.ts'
import Simge from './Simge.tsx'

// Formdaki fotoğrafın durumu: HazirGorsel yeni seçilen, 'sil' kaydedince silinecek, null dokunulmadı
export type GorselSecimi = HazirGorsel | 'sil' | null

/** Fotoğraf seçme alanı: önizleme, seçme/değiştirme, kaldırma. Fotoğraf form kaydedilince yüklenir. */
export default function GorselSecici(p: {
  secim: GorselSecimi
  degistir: (s: GorselSecimi) => void
  /** Kaydın şu an fotoğrafı var mı. */
  kayitliVar: boolean
  /** Kayıtlı fotoğraf. */
  kayitli: ReactNode
  /** Fotoğraf yokken görünen, adından çizilen örnek. */
  ornek: ReactNode
  /** Fotoğrafın nasıl çekileceği. */
  ipucu: string
  /** Fotoğraf hazırlanırken üst bileşen "Kaydet"i kapatabilsin diye. */
  hazirlaniyor: boolean
  hazirlaniyorDegisti: (h: boolean) => void
}) {
  const { secim, hazirlaniyor } = p
  const [hata, setHata] = useState<string | null>(null)
  const yeni = secim && secim !== 'sil' ? secim.buyuk : null

  async function sec(e: ChangeEvent<HTMLInputElement>) {
    const dosya = e.target.files?.[0]
    // Aynı dosya yeniden seçilirse de olay gelsin
    e.target.value = ''
    if (!dosya) return
    setHata(null)
    p.hazirlaniyorDegisti(true)
    try {
      p.degistir(await gorselKucult(dosya))
    } catch (err) {
      setHata(err instanceof GorselHatasi ? err.message : 'Fotoğraf hazırlanamadı.')
    } finally {
      p.hazirlaniyorDegisti(false)
    }
  }

  const kayitliGorunur = p.kayitliVar && secim === null
  const fotografVar = yeni !== null || kayitliGorunur

  return (
    <div className="gorsel-secici">
      {yeni ? <Onizleme dosya={yeni} />
        : kayitliGorunur ? p.kayitli : p.ornek}
      <div className="dugmeler">
        {/* Etiket düğme gibi görünür; içindeki gizli kutu dosya penceresini (telefonda kamerayı da) açar */}
        <label className="dugme kucuk">
          <input type="file" accept="image/jpeg,image/png,image/webp" disabled={hazirlaniyor} onChange={sec} />
          <Simge ad="fotograf" />
          {hazirlaniyor ? 'Hazırlanıyor…' : fotografVar ? 'Fotoğrafı değiştir' : 'Fotoğraf seç'}
        </label>
        {fotografVar && (
          <button type="button" className="dugme kucuk" disabled={hazirlaniyor}
            onClick={() => p.degistir(p.kayitliVar ? 'sil' : null)}>
            <Simge ad="cop" />
            Kaldır
          </button>
        )}
      </div>
      {hata
        ? <small className="alan-hatasi" role="alert">{hata}</small>
        : <small className="soluk">{p.ipucu}</small>}
    </div>
  )
}

// Henüz yüklenmemiş fotoğrafı gösterir; geçici adresi fotoğraf değişince ya da form kapanınca bellekten atılır
function Onizleme({ dosya }: { dosya: Blob }) {
  const resim = useRef<HTMLImageElement>(null)
  useEffect(() => {
    const adres = URL.createObjectURL(dosya)
    if (resim.current) resim.current.src = adres
    return () => URL.revokeObjectURL(adres)
  }, [dosya])
  return <span aria-hidden="true" className="kumas-ornegi fotografli tirtikli"><img ref={resim} alt="" /></span>
}
