import { useEffect, useId, useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { alanHatalariListesi, hataMesaji } from '../api/istemci.ts'
import { tl } from '../api/katalog.ts'
import {
  tadilatOlustur, tadilatSecenekleri, type TadilatIslemSecenegi, type TadilatIslemTuru, type TadilatPerdeTuru,
  type TadilatSecenegi,
} from '../api/tadilat.ts'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import MusteriSecimi from '../bilesenler/MusteriSecimi.tsx'
import Simge from '../bilesenler/Simge.tsx'
import { useMusteriSecimi } from '../bilesenler/useMusteriSecimi.ts'

// Formdaki seçili bir işlem; sayılar metin olarak tutulur (virgüllü ondalık yazılabilsin)
type IslemTaslagi = { adet: string; yeniOlcu: string }
type PerdeTaslagi = {
  perdeTuru: TadilatPerdeTuru
  odaAdi: string
  aciklama: string
  // Seçili işlemler; seçilmeyen işlem burada yoktur
  islemler: Partial<Record<TadilatIslemTuru, IslemTaslagi>>
}
const BOS_PERDE: PerdeTaslagi = { perdeTuru: 'KUMAS', odaAdi: '', aciklama: '', islemler: {} }

// Perdenin tutarı: seçili işlemlerin birim fiyatı × adedi. Kesin tutarı arka uç hesaplar.
const perdeTutari = (p: PerdeTaslagi, secenek: TadilatSecenegi | undefined) =>
  (secenek?.islemler ?? []).reduce((t, i) => t + (i.birimFiyat ?? 0) * (Number(p.islemler[i.tur]?.adet) || 0), 0)

/**
 * Yeni tadilat siparişi (POST /api/siparisler/tadilat): müşterinin kendi perdelerine yapılacak işlemler.
 * Yeni ölçü ve fiyat baştan belli olduğu için sipariş "Onay bekliyor" durumuyla açılır.
 */
export default function YeniTadilatSayfasi() {
  const git = useNavigate()
  // Perde türleri ve işlemleri; yüklenene kadar null
  const [secenekler, setSecenekler] = useState<TadilatSecenegi[] | null>(null)
  const [perdeler, setPerdeler] = useState<PerdeTaslagi[]>([BOS_PERDE])
  const [hata, setHata] = useState<string | null>(null)
  const [ayrintilar, setAyrintilar] = useState<string[]>([])
  const [gonderiliyor, setGonderiliyor] = useState(false)
  const musteriSecimi = useMusteriSecimi(setHata)

  useEffect(() => {
    tadilatSecenekleri().then(setSecenekler).catch((e) => setHata(hataMesaji(e, 'Tadilat işlemleri yüklenemedi.')))
  }, [])

  const secenek = (p: PerdeTaslagi) => secenekler?.find((s) => s.perdeTuru === p.perdeTuru)
  const toplam = perdeler.reduce((t, p) => t + perdeTutari(p, secenek(p)), 0)
  const islemsizPerdeVar = perdeler.some((p) => Object.keys(p.islemler).length === 0)

  async function gonder(e: FormEvent) {
    e.preventDefault()
    setGonderiliyor(true)
    setHata(null)
    setAyrintilar([])
    try {
      const cevap = await tadilatOlustur({
        musteriId: Number(musteriSecimi.musteriId),
        adresId: Number(musteriSecimi.seciliAdres),
        perdeler: perdeler.map((p) => ({
          perdeTuru: p.perdeTuru,
          odaAdi: p.odaAdi,
          aciklama: p.aciklama.trim() || null,
          islemler: (Object.entries(p.islemler) as [TadilatIslemTuru, IslemTaslagi][]).map(([tur, i]) => ({
            tur, adet: Number(i.adet), yeniOlcu: i.yeniOlcu === '' ? null : Number(i.yeniOlcu.replace(',', '.')),
          })),
        })),
      })
      git(`/siparisler/${cevap.id}`, { state: { yeni: true } })
    } catch (err) {
      setHata(hataMesaji(err, 'Tadilat siparişi oluşturulamadı.'))
      setAyrintilar(alanHatalariListesi(err))
    } finally {
      setGonderiliyor(false)
    }
  }

  return (
    <section>
      <Link to="/siparisler" className="geri"><Simge ad="solOk" />Siparişler</Link>
      <div className="sayfa-basligi">
        <div>
          <h1>Yeni tadilat</h1>
          <p>Müşterinin kendi perdesine yapılacak işlemler. Yeni perde için ayrı sipariş açın.</p>
        </div>
      </div>

      <form className="ozetli-duzen" onSubmit={gonder}>
        <div>
          <MusteriSecimi secim={musteriSecimi} />
          {!secenekler ? (
            !hata && <p className="soluk">İşlemler yükleniyor…</p>
          ) : (
            perdeler.map((p, i) => (
              <PerdeFormu key={i} secenekler={secenekler} deger={p} baslik={`${i + 1}. perde`}
                degistir={(y) => setPerdeler((l) => l.map((x, j) => (j === i ? y : x)))}
                cikar={perdeler.length > 1 ? () => setPerdeler((l) => l.filter((_, j) => j !== i)) : undefined} />
            ))
          )}
          <button type="button" className="dugme" onClick={() => setPerdeler((l) => [...l, BOS_PERDE])}>
            <Simge ad="arti" />
            Başka perde ekle
          </button>
        </div>

        <aside className="ozet-kutusu">
          <h2>Tadilat özeti</h2>
          <p>{musteriSecimi.musteri ? musteriSecimi.musteri.gorunenAd : <span className="soluk">Müşteri seçilmedi</span>}</p>
          <dl>
            {perdeler.map((p, i) => (
              <div key={i}><dt>{p.odaAdi.trim() || `${i + 1}. perde`}</dt><dd>{tl(perdeTutari(p, secenek(p)))}</dd></div>
            ))}
          </dl>
          <p className="buyuk-tutar">{tl(toplam)}</p>
          <HataKutusu mesaj={hata} ayrintilar={ayrintilar} />
          <button type="submit" className="dugme ana" disabled={gonderiliyor || !secenekler || islemsizPerdeVar}>
            {gonderiliyor ? 'Kaydediliyor…' : 'Tadilat siparişi aç'}
          </button>
          {islemsizPerdeVar && <p className="soluk">Her perde için en az bir işlem seçin.</p>}
        </aside>
      </form>
    </section>
  )
}

// Bir perde: türü, odası ve yapılacak işlemler
function PerdeFormu(p: {
  secenekler: TadilatSecenegi[]
  deger: PerdeTaslagi
  degistir: (p: PerdeTaslagi) => void
  baslik: string
  cikar?: () => void
}) {
  const { deger } = p
  // Sayfada birden çok perde formu olabildiği için radyo grubunun adı her formda farklıdır
  const grupAdi = useId()
  const guncelle = (parca: Partial<PerdeTaslagi>) => p.degistir({ ...deger, ...parca })
  const islemler = p.secenekler.find((s) => s.perdeTuru === deger.perdeTuru)?.islemler ?? []

  // İşlemi seçer (i verilir) ya da seçimden çıkarır (null)
  function islemDegistir(tur: TadilatIslemTuru, i: IslemTaslagi | null) {
    const yeni = { ...deger.islemler }
    if (i) yeni[tur] = i
    else delete yeni[tur]
    guncelle({ islemler: yeni })
  }

  return (
    <fieldset className="siparis-bolumu">
      <legend>{p.baslik}</legend>
      <fieldset>
        <legend className="alan-etiketi">Perde türü</legend>
        <div className="secim-dugmeleri">
          {p.secenekler.map((s) => (
            <label key={s.perdeTuru}>
              {/* Tür değişince işlemler temizlenir: her türde yapılabilenler farklıdır */}
              <input type="radio" name={grupAdi} checked={deger.perdeTuru === s.perdeTuru}
                onChange={() => guncelle({ perdeTuru: s.perdeTuru, islemler: {} })} />
              <span>{s.ad}</span>
            </label>
          ))}
        </div>
      </fieldset>

      <div className="iki-sutun">
        <div className="alan">
          <label>
            Oda
            <input required value={deger.odaAdi} maxLength={100} placeholder="Salon"
              onChange={(e) => guncelle({ odaAdi: e.target.value })} />
          </label>
        </div>
        <div className="alan">
          <label>
            Açıklama (isteğe bağlı)
            <input value={deger.aciklama} maxLength={200} placeholder="Ör. zincir tarafı kırık"
              onChange={(e) => guncelle({ aciklama: e.target.value })} />
          </label>
        </div>
      </div>

      <fieldset>
        <legend className="alan-etiketi">Yapılacak işlemler</legend>
        {islemler.map((i) => (
          <IslemSatiri key={i.tur} secenek={i} deger={deger.islemler[i.tur]} degistir={(d) => islemDegistir(i.tur, d)}
            engelleyen={i.birlikteSecilemeyen && deger.islemler[i.birlikteSecilemeyen]
              ? islemler.find((x) => x.tur === i.birlikteSecilemeyen)?.ad : undefined} />
        ))}
      </fieldset>

      {p.cikar && (
        <div className="dugmeler">
          <button type="button" className="dugme kucuk tehlike" onClick={p.cikar}><Simge ad="cop" />Bu perdeyi çıkar</button>
        </div>
      )}
    </fieldset>
  )
}

// Bir işlem: onay kutusu ve fiyatı; seçilince adedi (kısaltmada yeni ölçüsü de) sorulur
function IslemSatiri(p: {
  secenek: TadilatIslemSecenegi
  deger: IslemTaslagi | undefined
  degistir: (i: IslemTaslagi | null) => void
  // Birlikte seçilemeyen ve şu an seçili olan işlemin adı
  engelleyen: string | undefined
}) {
  const { secenek: s, deger } = p
  const not = s.birimFiyat == null ? 'Dahili fiyat listesinde adet başı fiyatı yok'
    : p.engelleyen ? `${p.engelleyen} ile birlikte seçilemez` : `${tl(s.birimFiyat)}, adet başı`
  return (
    <div className="tadilat-islemi">
      <label>
        <input type="checkbox" checked={!!deger} disabled={s.birimFiyat == null || !!p.engelleyen}
          onChange={(e) => p.degistir(e.target.checked ? { adet: '1', yeniOlcu: '' } : null)} />
        <span>{s.ad} <small className="soluk">{not}</small></span>
      </label>
      {deger && (
        <div className="olcu-satiri">
          {s.olcuGerekir && (
            <div className="alan">
              <label>
                {s.tur === 'EN_KISALTMA' ? 'Yeni en (cm)' : 'Yeni boy (cm)'}
                <input required inputMode="decimal" value={deger.yeniOlcu} pattern="[0-9]+([.,][0-9]{1,2})?"
                  title="Sayı girin, ör. 240 ya da 240,5" onChange={(e) => p.degistir({ ...deger, yeniOlcu: e.target.value })} />
              </label>
            </div>
          )}
          <div className="alan">
            <label>
              {s.tur === 'EKSIK_DUGME' ? 'Düğme sayısı' : 'Parça sayısı'}
              <input required type="number" min={1} max={1000} value={deger.adet}
                onChange={(e) => p.degistir({ ...deger, adet: e.target.value })} />
            </label>
          </div>
        </div>
      )}
    </div>
  )
}
