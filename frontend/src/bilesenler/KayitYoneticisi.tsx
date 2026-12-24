import { useCallback, useEffect, useState, type FormEvent, type ReactNode } from 'react'
import { ApiHatasi, hataMesaji } from '../api/istemci.ts'
import { katalogGorseli, type GorselBolumu } from '../api/katalog.ts'
import GorselSecici, { type GorselSecimi } from './GorselSecici.tsx'
import HataKutusu from './HataKutusu.tsx'
import { gorseliUnut } from './katalogGorselleri.ts'
import KatalogFotografi from './KatalogFotografi.tsx'
import KumasOrnegi from './KumasOrnegi.tsx'
import Simge from './Simge.tsx'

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

/** Kumaş örneğiyle gösterilen listelerin (kumaş, stor/jaluzi, korniş) ek bilgileri. */
export type OrnekTanimi<T> = {
  /** Kayıttan örneğin çizileceği ad. */
  kayittan: (kayit: T) => string
  /** Formda yazılanlardan örneğin çizileceği ad. */
  formdan: (veri: Veri) => string
  /** Arama kutusunun bakacağı metin (ad ve kod). */
  aramaMetni: (kayit: T) => string
  /** Kayda eklenen gerçek fotoğrafın arka uçtaki bölümü ve çekim ipucu. */
  fotograf: { bolum: GorselBolumu; ipucu: string }
}

type Ozellikler<T extends { id: number; gorselVar?: boolean }> = {
  alanlar: AlanTanimi[]
  bosKayit: Veri
  yukle: () => Promise<T[]>
  ekle: (veri: Record<string, unknown>) => Promise<T>
  /** Arka uçta güncelleme ucu yoksa verilmez; o zaman "Düzenle" düğmesi çıkmaz. */
  guncelle?: (id: number, veri: Record<string, unknown>) => Promise<unknown>
  /** Arka uçta silme ucu yoksa verilmez; o zaman "Sil" düğmesi çıkmaz. */
  sil?: (id: number) => Promise<unknown>
  /** Listede bir satırın nasıl görüneceği. */
  satir: (kayit: T) => ReactNode
  /** Düzenlenecek kaydı form değerlerine çevirir. */
  formaCevir?: (kayit: T) => Veri
  /** Bu satır düzenlenebilir mi (ör. hazır korniş tipleri değil). */
  duzenlenebilir?: (kayit: T) => boolean
  yeniEtiketi: string
  /** true ise ekleme formu açık gelir. */
  formAcikBasla?: boolean
  /** Verilirse kayıtlar kumaş örnekli kartlar olarak çizilir ve arama kutusu çıkar. */
  ornekli?: OrnekTanimi<T>
  /** Liste değişince üst bileşene haber verir (ör. tedarikçi seçeneklerini yenilemek için). */
  degisti?: () => void
}

/**
 * Katalog kayıtları ve terzi fiyatları için ortak liste + ekleme/düzenleme formu. Alanlar tanım listesinden
 * üretilir; sayı alanları gönderilirken sayıya çevrilir, boş bırakılanlar null gider.
 * Silme iki adımlıdır: "Sil"e basınca aynı satırda onay istenir.
 */
export default function KayitYoneticisi<T extends { id: number; gorselVar?: boolean }>(o: Ozellikler<T>) {
  const { yukle, ornekli } = o
  // Arka uçtan gelen kayıt listesi
  const [kayitlar, setKayitlar] = useState<T[]>([])
  const [yukleniyor, setYukleniyor] = useState(true)
  // undefined: form kapalı, null: yeni kayıt, sayı: düzenlenen kaydın id'si
  const [duzenlenen, setDuzenlenen] = useState<number | null | undefined>(o.formAcikBasla ? null : undefined)
  // Açık formdaki değerler
  const [veri, setVeri] = useState<Veri>(o.bosKayit)
  const [hata, setHata] = useState<string | null>(null)
  const [alanHatalari, setAlanHatalari] = useState<Record<string, string>>({})
  const [gonderiliyor, setGonderiliyor] = useState(false)
  // Formdaki fotoğraf seçimi ve fotoğrafın küçültülmesinin sürüp sürmediği
  const [gorsel, setGorsel] = useState<GorselSecimi>(null)
  const [gorselHazirlaniyor, setGorselHazirlaniyor] = useState(false)
  // Fotoğraf değiştikçe artar; ekrandaki fotoğraflar yeniden indirilsin diye key olarak kullanılır
  const [gorselSurumu, setGorselSurumu] = useState(0)
  const [arama, setArama] = useState('')
  // Silme onayı beklenen kaydın id'si
  const [silinecek, setSilinecek] = useState<number | null>(null)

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
    setGorsel(null)
    setSilinecek(null)
    setDuzenlenen(kayit ? kayit.id : null)
    setVeri(kayit && o.formaCevir ? o.formaCevir(kayit) : o.bosKayit)
  }

  // Onaylanan kaydı siler ve listeyi yeniler
  async function kaydiSil(id: number) {
    setHata(null)
    setGonderiliyor(true)
    try {
      await o.sil?.(id)
      setSilinecek(null)
      yenile()
      o.degisti?.()
    } catch (err) {
      setHata(hataMesaji(err, 'Silinemedi.'))
    } finally {
      setGonderiliyor(false)
    }
  }

  // Seçilen fotoğrafı yükler ya da kaldırılanı siler; dokunulmadıysa bir şey yapmaz
  async function gorseliKaydet(id: number) {
    if (!gorsel || !ornekli) return
    const { bolum } = ornekli.fotograf
    if (gorsel === 'sil') {
      await katalogGorseli.sil(bolum, id)
      gorseliUnut(bolum, id)
    } else {
      await katalogGorseli.kaydet(bolum, id, gorsel)
      gorseliUnut(bolum, id)
      setGorselSurumu((s) => s + 1)
    }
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
    // Kaydın kendisi yazıldı mı; hata fotoğraftan mı geldi anlamak için
    let kayitTamam = false
    try {
      // Yeni kayıtsa ekle, değilse güncelle; sonra formu kapat ve listeyi yenile
      let id = duzenlenen
      if (id == null) {
        id = (await o.ekle(gonderilecek)).id
        // Kayıt artık var: aşağıda fotoğraf yüklenemezse "Kaydet" ikinci bir kayıt açmasın, bunu güncellesin
        if (gorsel) setDuzenlenen(id)
      } else await o.guncelle?.(id, gonderilecek)
      kayitTamam = true
      await gorseliKaydet(id)
      setDuzenlenen(undefined)
      yenile()
      o.degisti?.()
    } catch (err) {
      const mesaj = hataMesaji(err, 'Kaydedilemedi.')
      setHata(kayitTamam ? `Bilgiler kaydedildi ama fotoğraf kaydedilemedi: ${mesaj}` : mesaj)
      // Liste sessizce tazelenir; yenile() yukarıdaki hata mesajını silerdi
      if (kayitTamam) yukle().then(setKayitlar, () => {})
      if (err instanceof ApiHatasi) setAlanHatalari(err.alanlar)
    } finally {
      setGonderiliyor(false)
    }
  }

  // Aramaya uyan kayıtlar (arama kutusu yalnız örnekli listelerde vardır)
  const aranan = arama.trim().toLocaleLowerCase('tr')
  const gorunenler = ornekli
    ? kayitlar.filter((k) => ornekli.aramaMetni(k).toLocaleLowerCase('tr').includes(aranan))
    : kayitlar
  const formAcik = duzenlenen !== undefined
  const duzenlenenKayit = kayitlar.find((k) => k.id === duzenlenen)

  // Kaydın "Düzenle" düğmesi; güncellenemeyen kayıtlarda çıkmaz
  const duzenleDugmesi = (k: T) =>
    o.guncelle && (o.duzenlenebilir?.(k) ?? true) && (
      <button type="button" className="dugme kucuk" onClick={() => ac(k)}>
        <Simge ad="kalem" />
        Düzenle
      </button>
    )

  // Kaydın "Sil" düğmesi; basınca yerine onay düğmeleri gelir
  const silDugmesi = (k: T) => o.sil && (silinecek === k.id ? (
    <>
      <button type="button" className="dugme kucuk tehlike" autoFocus disabled={gonderiliyor} onClick={() => kaydiSil(k.id)}>
        Evet, sil
      </button>
      <button type="button" className="dugme kucuk" onClick={() => setSilinecek(null)}>Vazgeç</button>
    </>
  ) : (
    <button type="button" className="dugme kucuk tehlike" onClick={() => setSilinecek(k.id)}>
      <Simge ad="cop" />
      Sil
    </button>
  ))

  return (
    <div>
      {/* Üstte (örnekli listelerde) arama kutusu ve ekleme düğmesi */}
      <div className="arac-cubugu">
        {ornekli && (
          <div className="alan arama">
            <label htmlFor="katalog-arama">Ad veya kod</label>
            <Simge ad="ara" />
            <input id="katalog-arama" type="search" value={arama} onChange={(e) => setArama(e.target.value)} />
          </div>
        )}
        {!formAcik && (
          <button type="button" className="dugme ana" onClick={() => ac(null)}>
            <Simge ad="arti" />
            {o.yeniEtiketi}
          </button>
        )}
      </div>

      {formAcik && (
        <form className={ornekli ? 'form-kutusu ornekli' : 'form-kutusu'} onSubmit={gonder}>
          {/* Adı yazıldıkça kumaşın örneği çizilir; fotoğraf seçilirse yerine o gelir */}
          {ornekli && (
            <GorselSecici
              secim={gorsel}
              degistir={setGorsel}
              kayitliVar={duzenlenenKayit?.gorselVar ?? false}
              kayitli={duzenlenenKayit && (
                <KatalogFotografi bolum={ornekli.fotograf.bolum} id={duzenlenenKayit.id} ad={ornekli.formdan(veri)}
                  boyut="BUYUK" />
              )}
              ornek={<KumasOrnegi ad={ornekli.formdan(veri)} />}
              ipucu={ornekli.fotograf.ipucu}
              hazirlaniyor={gorselHazirlaniyor}
              hazirlaniyorDegisti={setGorselHazirlaniyor}
            />
          )}
          <div className="form">
            <h2>{duzenlenen === null ? o.yeniEtiketi : 'Düzenle'}</h2>
            <div className="iki-sutun">
              {o.alanlar.map((a) => (
                <AlanGirdisi
                  key={a.ad}
                  alan={a}
                  deger={veri[a.ad]}
                  hata={alanHatalari[a.ad]}
                  degistir={(d) => setVeri((v) => ({ ...v, [a.ad]: d }))}
                />
              ))}
            </div>
            <HataKutusu mesaj={hata} />
            <div className="dugmeler">
              <button type="submit" className="dugme ana" disabled={gonderiliyor || gorselHazirlaniyor}>
                {gonderiliyor ? 'Kaydediliyor…' : 'Kaydet'}
              </button>
              <button type="button" className="dugme" onClick={() => setDuzenlenen(undefined)}>
                Vazgeç
              </button>
            </div>
          </div>
        </form>
      )}

      {!formAcik && <HataKutusu mesaj={hata} />}

      {/* Kayıtlar: örnekli listelerde kumaş kartları, diğerlerinde sade satırlar */}
      {yukleniyor ? (
        <p className="soluk">Yükleniyor…</p>
      ) : gorunenler.length === 0 ? (
        <div className="bos-durum"><h2>{aranan ? 'Aramaya uyan kayıt yok' : 'Henüz kayıt yok'}</h2></div>
      ) : ornekli ? (
        <ul className="kumas-kartlari">
          {gorunenler.map((k) => (
            <li key={k.id}>
              {k.gorselVar
                ? <KatalogFotografi key={gorselSurumu} bolum={ornekli.fotograf.bolum} id={k.id} ad={ornekli.kayittan(k)} />
                : <KumasOrnegi ad={ornekli.kayittan(k)} />}
              {o.satir(k)}
              {duzenleDugmesi(k)}
            </li>
          ))}
        </ul>
      ) : (
        <ul>
          {gorunenler.map((k) => (
            <li key={k.id} className="sade-satir">
              <div>{o.satir(k)}</div>
              {/* Form açıkken silinmez: düzenlenen kayıt altından silinmesin */}
              {o.sil
                ? !formAcik && <div className="dugmeler">{silinecek !== k.id && duzenleDugmesi(k)}{silDugmesi(k)}</div>
                : duzenleDugmesi(k)}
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
      {alan.ipucu && <small className="soluk">{alan.ipucu}</small>}
      {p.hata && <small className="alan-hatasi">{p.hata}</small>}
    </div>
  )
}
