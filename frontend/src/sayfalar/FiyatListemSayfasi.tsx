import { useCallback, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { hataMesaji } from '../api/istemci.ts'
import { HESAP_BIRIMI_ADI, tl, type HesapBirimi } from '../api/katalog.ts'
import {
  anaListedenKopyala, eksikIsler, fiyatEkle, fiyatGuncelle, fiyatListelerim, fiyatSil,
  type TerziFiyatKalemi, type TerziFiyatListesi,
} from '../api/terziFiyat.ts'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import KayitYoneticisi, { type AlanTanimi } from '../bilesenler/KayitYoneticisi.tsx'
import Simge from '../bilesenler/Simge.tsx'

// Fiyat formunun alanları
const ALANLAR: AlanTanimi[] = [
  { ad: 'ad', etiket: 'İşin adı (Dikiş, Ekstrafor…)', tur: 'metin', zorunlu: true },
  { ad: 'birimFiyat', etiket: 'Birim fiyat (TL)', tur: 'sayi', zorunlu: true },
  { ad: 'hesapBirimi', etiket: 'Neyle çarpılır', tur: 'secim', zorunlu: true,
    secenekler: (Object.keys(HESAP_BIRIMI_ADI) as HesapBirimi[]).map((b) => ({ deger: b, ad: HESAP_BIRIMI_ADI[b] })) },
]

/**
 * Terzinin iş fiyatları: bir ana liste ve bağlı olduğu her dükkan için ayrı bir liste.
 * Açık liste adreste (?dukkan=...) durur; ana sayfadaki kartlar buraya bağlanır. ?yeni=1 ekleme formunu açık getirir.
 * Terzi bir dükkana bağlanınca arka uç ana listeyi o dükkana kopyalar; listeler sonra birbirini etkilemez.
 */
export default function FiyatListemSayfasi() {
  // Bütün listeler (ilki ana liste); yüklenene kadar boş
  const [listeler, setListeler] = useState<TerziFiyatListesi[]>([])
  // Açık listenin dükkanı; null: ana liste
  const [parametreler, setParametreler] = useSearchParams()
  const dukkanId = Number(parametreler.get('dukkan')) || null
  // Kopyalamadan sonra artar; liste yeniden yüklensin diye key'de kullanılır
  const [surum, setSurum] = useState(0)
  const [mesaj, setMesaj] = useState<string | null>(null)
  const [hata, setHata] = useState<string | null>(null)
  const [kopyalaniyor, setKopyalaniyor] = useState(false)

  // Bütün listeleri tek istekte yükler, açık olanın işlerini döndürür
  const yukle = useCallback(async () => {
    const gelen = await fiyatListelerim()
    setListeler(gelen)
    const bulunan = gelen.find((l) => l.dukkanId === dukkanId)
    // Adresteki dükkan terziye bağlı değilse ana listeye dönülür
    if (!bulunan) setParametreler({}, { replace: true })
    return bulunan?.kalemler ?? []
  }, [dukkanId, setParametreler])

  const acik = listeler.find((l) => l.dukkanId === dukkanId)
  const anaListe = listeler.find((l) => l.dukkanId === null)
  // Ana listede olup açık dükkanın listesinde olmayan işler
  const eksikler = anaListe && acik && dukkanId !== null ? eksikIsler(anaListe.kalemler, acik.kalemler) : []

  function listeSec(id: number | null) {
    setParametreler(id === null ? {} : { dukkan: String(id) }, { replace: true })
    setMesaj(null)
    setHata(null)
  }

  async function kopyala(id: number) {
    setKopyalaniyor(true)
    setMesaj(null)
    setHata(null)
    try {
      await anaListedenKopyala(id)
      setMesaj(`Ana listeden ${eksikler.length} iş eklendi.`)
      setSurum((s) => s + 1)
    } catch (e) {
      setHata(hataMesaji(e, 'Ana listeden kopyalanamadı.'))
    } finally {
      setKopyalaniyor(false)
    }
  }

  return (
    <section>
      <div className="sayfa-basligi">
        <div>
          <h1>Fiyat listem</h1>
          <p>
            {dukkanId === null
              ? 'Ana listeniz, bağlanacağınız her yeni dükkana kopyalanır. Sonradan yaptığınız değişiklik dükkanların listesini etkilemez.'
              : `Bu fiyatlar yalnız ${acik?.dukkanAd ?? 'bu dükkan'} içindir ve dükkanın patronu bunları görür.`}
          </p>
        </div>
      </div>

      {/* Ana liste ve dükkanlar; hiç dükkan yoksa sekmeye gerek kalmaz */}
      {listeler.length > 1 && (
        <div className="sekmeler" role="group" aria-label="Fiyat listesi">
          {listeler.map((l) => (
            <button key={l.dukkanId ?? 'ana'} type="button" aria-pressed={l.dukkanId === dukkanId}
              onClick={() => listeSec(l.dukkanId)}>
              {l.dukkanAd ?? 'Ana liste'}
            </button>
          ))}
        </div>
      )}

      {mesaj && <p className="bildirim basari" role="status">{mesaj}</p>}
      <HataKutusu mesaj={hata} />
      {dukkanId !== null && eksikler.length > 0 && (
        <div className="bildirim uyari">
          <span>Ana listenizdeki {eksikler.length} iş burada yok: {eksikler.map((k) => k.ad).join(', ')}.</span>
          <button type="button" className="dugme kucuk" disabled={kopyalaniyor} onClick={() => kopyala(dukkanId)}>
            <Simge ad="kopya" />
            {kopyalaniyor ? 'Ekleniyor…' : 'Ana listeden ekle'}
          </button>
        </div>
      )}

      <KayitYoneticisi<TerziFiyatKalemi>
        key={`${dukkanId ?? 'ana'}/${surum}`}
        yeniEtiketi="İş ekle"
        formAcikBasla={parametreler.get('yeni') === '1'}
        alanlar={ALANLAR}
        bosKayit={{ ad: '', birimFiyat: '', hesapBirimi: '' }}
        yukle={yukle}
        ekle={(veri) => fiyatEkle(dukkanId, veri)}
        guncelle={fiyatGuncelle}
        sil={fiyatSil}
        formaCevir={(k) => ({ ad: k.ad, birimFiyat: String(k.birimFiyat), hesapBirimi: k.hesapBirimi })}
        satir={(k) => (<><strong>{k.ad}</strong><small>{tl(k.birimFiyat)} / {HESAP_BIRIMI_ADI[k.hesapBirimi]}</small></>)}
      />
    </section>
  )
}
