import { useCallback, useEffect, useState, type FormEvent, type ReactNode } from 'react'
import { ApiHatasi, hataMesaji } from '../api/istemci.ts'

/** Formdaki bir alanın tanımı. */
export type AlanTanimi = {
  ad: string
  etiket: string
  tur: 'metin' | 'sayi' | 'secim'
  secenekler?: { deger: string; ad: string }[]
  zorunlu?: boolean
  ipucu?: string
}

// Formdaki değerler: alan adı → yazılan metin
export type Veri = Record<string, string>

type Ozellikler<T extends { id: number }> = {
  alanlar: AlanTanimi[]
  bosKayit: Veri
  yukle: () => Promise<T[]>
  ekle: (veri: Record<string, unknown>) => Promise<unknown>
  /** Arka uçta güncelleme ucu yoksa verilmez; o zaman "Düzenle" düğmesi çıkmaz. */
  guncelle?: (id: number, veri: Record<string, unknown>) => Promise<unknown>
  /** Listede bir satırın nasıl görüneceği. */
  satir: (kayit: T) => ReactNode
  /** Düzenlenecek kaydı form değerlerine çevirir. */
  formaCevir?: (kayit: T) => Veri
  /** Bu satır düzenlenebilir mi (ör. hazır korniş tipleri değil). */
  duzenlenebilir?: (kayit: T) => boolean
  yeniEtiketi: string
  /** Liste değişince üst bileşene haber verir (ör. tedarikçi seçeneklerini yenilemek için). */
  degisti?: () => void
}

/**
 * Katalog kayıtları için ortak liste + ekleme/düzenleme formu. Alanlar tanım listesinden
 * üretilir; sayı alanları gönderilirken sayıya çevrilir, boş bırakılanlar null gider.
 * Arka uçta silme ucu olmadığı için silme düğmesi yoktur.
 */
export default function KayitYoneticisi<T extends { id: number }>(o: Ozellikler<T>) {
  const { yukle } = o
  // Arka uçtan gelen kayıt listesi
  const [kayitlar, setKayitlar] = useState<T[]>([])
  const [yukleniyor, setYukleniyor] = useState(true)
  // undefined: form kapalı, null: yeni kayıt, sayı: düzenlenen kaydın id'si
  const [duzenlenen, setDuzenlenen] = useState<number | null | undefined>(undefined)
  // Açık formdaki değerler
  const [veri, setVeri] = useState<Veri>(o.bosKayit)
  const [hata, setHata] = useState<string | null>(null)
  const [alanHatalari, setAlanHatalari] = useState<Record<string, string>>({})
  const [gonderiliyor, setGonderiliyor] = useState(false)

  // Listeyi arka uçtan yeniden yükler
  const yenile = useCallback(() => {
    yukle()
      .then((liste) => {
        setKayitlar(liste)
        setHata(null)
      })
      .catch((e) => setHata(hataMesaji(e, 'Liste yüklenemedi.')))
      .finally(() => setYukleniyor(false))
  }, [yukle])

  // Bileşen açılınca listeyi yükle
  useEffect(yenile, [yenile])

  // Formu açar: kayıt verilirse düzenleme (değerleri doldurulmuş), null ise boş yeni kayıt
  function ac(kayit: T | null) {
    setHata(null)
    setAlanHatalari({})
    setDuzenlenen(kayit ? kayit.id : null)
    setVeri(kayit && o.formaCevir ? o.formaCevir(kayit) : o.bosKayit)
  }

  async function gonder(e: FormEvent) {
    e.preventDefault()
    // Form metinlerini arka ucun beklediği değerlere çevir: boş → null, sayı alanı → sayı (virgül de kabul)
    const gonderilecek: Record<string, unknown> = {}
    for (const alan of o.alanlar) {
      const deger = veri[alan.ad]?.trim() ?? ''
      if (deger === '') gonderilecek[alan.ad] = null
      else if (alan.tur === 'sayi') gonderilecek[alan.ad] = Number(deger.replace(',', '.'))
      else gonderilecek[alan.ad] = deger
    }
    setHata(null)
    setAlanHatalari({})
    setGonderiliyor(true)
    try {
      // Yeni kayıtsa ekle, değilse güncelle; sonra formu kapat ve listeyi yenile
      if (duzenlenen == null) await o.ekle(gonderilecek)
      else await o.guncelle?.(duzenlenen, gonderilecek)
      setDuzenlenen(undefined)
      yenile()
      o.degisti?.()
    } catch (err) {
      setHata(hataMesaji(err, 'Kaydedilemedi.'))
      if (err instanceof ApiHatasi) setAlanHatalari(err.alanlar)
    } finally {
      setGonderiliyor(false)
    }
  }

  return (
    <div>
      {/* Form kapalıyken yalnız 'ekle' düğmesi, açıkken form görünür */}
      {duzenlenen === undefined ? (
        <button type="button" onClick={() => ac(null)}>
          + {o.yeniEtiketi}
        </button>
      ) : (
        <form className="kart" onSubmit={gonder}>
          <h2>{duzenlenen === null ? o.yeniEtiketi : 'Düzenle'}</h2>
          {o.alanlar.map((a) => (
            <AlanGirdisi
              key={a.ad}
              alan={a}
              deger={veri[a.ad]}
              hata={alanHatalari[a.ad]}
              degistir={(d) => setVeri((v) => ({ ...v, [a.ad]: d }))}
            />
          ))}
          {hata && <p className="hata">{hata}</p>}
          <div className="dugmeler">
            <button type="submit" disabled={gonderiliyor}>
              {gonderiliyor ? 'Kaydediliyor…' : 'Kaydet'}
            </button>
            <button type="button" className="ikincil" onClick={() => setDuzenlenen(undefined)}>
              Vazgeç
            </button>
          </div>
        </form>
      )}

      {duzenlenen === undefined && hata && <p className="hata">{hata}</p>}

      {/* Kayıt listesi */}
      {yukleniyor ? (
        <p className="bilgi">Yükleniyor…</p>
      ) : kayitlar.length === 0 ? (
        <p className="bilgi">Henüz kayıt yok.</p>
      ) : (
        <ul className="liste">
          {kayitlar.map((k) => (
            <li key={k.id}>
              <div>{o.satir(k)}</div>
              {o.guncelle && (o.duzenlenebilir?.(k) ?? true) && (
                <button type="button" className="ikincil" onClick={() => ac(k)}>
                  Düzenle
                </button>
              )}
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}

// Alan tanımına göre tek bir form kutusu çizer: seçim kutusu ya da metin/sayı girdisi
function AlanGirdisi(p: {
  alan: AlanTanimi
  deger: string | undefined
  hata?: string
  degistir: (d: string) => void
}) {
  const { alan, deger } = p
  const id = `alan-${alan.ad}`
  return (
    <div className="alan">
      <label htmlFor={id}>{alan.etiket}</label>
      {alan.tur === 'secim' ? (
        <select id={id} value={deger ?? ''} required={alan.zorunlu} onChange={(e) => p.degistir(e.target.value)}
          aria-invalid={p.hata ? true : undefined}>
          <option value="">Seçin</option>
          {alan.secenekler?.map((s) => (
            <option key={s.deger} value={s.deger}>
              {s.ad}
            </option>
          ))}
        </select>
      ) : (
        // inputMode decimal: sayı alanında telefonda sayı klavyesi açılır
        <input id={id} value={deger ?? ''} required={alan.zorunlu}
          inputMode={alan.tur === 'sayi' ? 'decimal' : undefined}
          onChange={(e) => p.degistir(e.target.value)} aria-invalid={p.hata ? true : undefined} />
      )}
      {alan.ipucu && <small className="bilgi">{alan.ipucu}</small>}
      {p.hata && <small className="alan-hatasi">{p.hata}</small>}
    </div>
  )
}
