import { useCallback, useEffect, useState } from 'react'
import { hataMesaji } from '../api/istemci.ts'
import {
  AILE_ADI, HESAP_BIRIMI_ADI, KAR_BIRIMI_ADI, dahiliFiyatlar, karKurallari, kornisModelleri, kornisTipleri,
  kumaslar, storJaluziModelleri, tedarikciler, tl, urunTurleri,
  type DahiliFiyatKalemi, type HesapBirimi, type KarBirimi, type KarKurali, type KornisTipi, type Kumas,
  type StorJaluziModeli, type Tedarikci, type UrunAilesi, type UrunTuru,
} from '../api/katalog.ts'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import KayitYoneticisi, { type AlanTanimi, type OrnekTanimi } from '../bilesenler/KayitYoneticisi.tsx'
import { ornekAdi } from '../bilesenler/kumasGorunumu.ts'

// Katalogdaki bölümler (her biri ayrı bir arka uç kaynağı)
type Sekme = 'tedarikci' | 'urunTuru' | 'kumas' | 'kornisModeli' | 'storJaluzi' | 'kornisTipi' | 'dahili' | 'kar'

// Üstteki sekmelerin sırası ve adları
const SEKMELER: { deger: Sekme; ad: string }[] = [
  { deger: 'kumas', ad: 'Kumaşlar' },
  { deger: 'storJaluzi', ad: 'Stor / jaluzi' },
  { deger: 'kornisModeli', ad: 'Korniş modelleri' },
  { deger: 'tedarikci', ad: 'Tedarikçiler' },
  { deger: 'urunTuru', ad: 'Ürün türleri' },
  { deger: 'kornisTipi', ad: 'Korniş tipleri' },
  { deger: 'dahili', ad: 'Dahili fiyatlar' },
  { deger: 'kar', ad: 'Kâr kuralları' },
]

// Kod → ad sözlüğünden seçim kutusu seçenekleri üretir (ör. AILE_ADI)
const secenekler = <K extends string>(adlar: Record<K, string>) =>
  (Object.keys(adlar) as K[]).map((k) => ({ deger: k, ad: adlar[k] }))

// Kod + ad + fiyat + tedarikçi: kumaş, korniş modeli ve stor/jaluzi modelinde ortak alanlar.
const modelAlanlari = (tedarikciSecenekleri: { deger: string; ad: string }[], fiyatEtiketi: string): AlanTanimi[] => [
  { ad: 'kod', etiket: 'Kod', tur: 'metin', zorunlu: true },
  { ad: 'ad', etiket: 'Ad', tur: 'metin', zorunlu: true, ipucu: 'Adındaki renk ve dokuma örneği çizer (ör. Kadife Bordo).' },
  { ad: 'fiyat', etiket: fiyatEtiketi, tur: 'sayi', zorunlu: true, ipucu: 'Alış fiyatı (TL).' },
  { ad: 'tedarikciId', etiket: 'Tedarikçi', tur: 'secim', zorunlu: true, secenekler: tedarikciSecenekleri },
]

// Düzenlenecek kaydı form değerlerine (metin) çevirir
const modelFormu = (k: Kumas) => ({ kod: k.kod, ad: k.ad, fiyat: String(k.fiyat), tedarikciId: String(k.tedarikciId) })

// Kumaş/model kartının yazıları: ad, fiyat, kod ve tedarikçi
const modelSatiri = (k: Kumas, birim: string) => (
  <>
    <span className="kart-basligi"><strong>{k.ad}</strong><strong>{tl(k.fiyat)}</strong></span>
    <small>{k.kod}, {birim}<br />{k.tedarikciAd}</small>
  </>
)

// Stor, jaluzi ve kornişte fotoğraf kutusunun altındaki çekim ipucu
const MODEL_IPUCU = 'Deseni ve rengi belli olsun; gün ışığında, flaşsız çekin.'

// Kumaşlı kartların örnek ve arama tanımları; türleri sabit olduğundan sayfanın dışında durur
const KUMAS_ORNEGI: OrnekTanimi<Kumas> = {
  kayittan: (k) => k.ad,
  formdan: (veri) => veri.ad ?? '',
  aramaMetni: (k) => `${k.ad} ${k.kod}`,
  fotograf: { bolum: 'kumaslar', ipucu: 'Kumaşı düz serin; gün ışığında, flaşsız ve yakından çekin.' },
}
const KORNIS_ORNEGI: OrnekTanimi<Kumas> = {
  ...KUMAS_ORNEGI,
  fotograf: { bolum: 'kornis-modelleri', ipucu: MODEL_IPUCU },
  kayittan: (k) => ornekAdi(k.ad, 'Korniş'),
  formdan: (veri) => ornekAdi(veri.ad ?? '', 'Korniş'),
}

/** Patronun katalog yönetimi. Tüm uçlar /api/katalog altında, dükkan token'dan okunur. */
export default function KatalogSayfasi() {
  // Açık olan sekme
  const [sekme, setSekme] = useState<Sekme>('kumas')
  // Seçim kutularında kullanılan listeler (tedarikçi ve ürün türü)
  const [tedarikciListesi, setTedarikciListesi] = useState<Tedarikci[]>([])
  const [urunTuruListesi, setUrunTuruListesi] = useState<UrunTuru[]>([])
  // Liste gelmeden "önce tedarikçi ekleyin" uyarısı gösterilmesin diye
  const [seceneklerHazir, setSeceneklerHazir] = useState(false)
  const [hata, setHata] = useState<string | null>(null)

  // Seçim kutularında kullanılan tedarikçi ve ürün türü listeleri.
  const seceneklerYenile = useCallback(() => {
    Promise.all([tedarikciler.listele(), urunTurleri.listele()])
      .then(([t, u]) => {
        setTedarikciListesi(t)
        setUrunTuruListesi(u)
        setSeceneklerHazir(true)
      })
      .catch((e) => setHata(hataMesaji(e, 'Katalog yüklenemedi.')))
  }, [])

  // Sayfa açılınca seçenek listelerini yükle
  useEffect(seceneklerYenile, [seceneklerYenile])

  // Seçim kutularına uygun biçim: { deger, ad }
  const tedarikciSecenekleri = tedarikciListesi.map((t) => ({ deger: String(t.id), ad: t.ad }))
  const tumUrunTurleri = urunTuruListesi.map((u) => ({ deger: String(u.id), ad: `${u.ad} (${AILE_ADI[u.aile]})` }))
  // Stor/jaluzi modeli yalnız mekanizmalı ailedeki bir ürün türüne bağlanabilir
  const mekanizmaliTurler = urunTuruListesi
    .filter((u) => u.aile === 'MEKANIZMALI')
    .map((u) => ({ deger: String(u.id), ad: u.ad }))

  // Tedarikçisi olmayan dükkan kumaş/model ekleyemez; kullanıcı uyarılır
  const tedarikciGerekli = seceneklerHazir &&
    ['kumas', 'kornisModeli', 'storJaluzi'].includes(sekme) && tedarikciListesi.length === 0

  return (
    <section>
      <div className="sayfa-basligi"><h1>Katalog</h1></div>
      {/* Bölüm sekmeleri; sığmazsa yana kaydırılır */}
      <div className="sekmeler" role="group" aria-label="Katalog bölümü">
        {SEKMELER.map((s) => (
          <button key={s.deger} type="button" aria-pressed={sekme === s.deger} onClick={() => setSekme(s.deger)}>
            {s.ad}
          </button>
        ))}
      </div>

      <HataKutusu mesaj={hata} />
      {tedarikciGerekli && <p className="bildirim uyari">Önce “Tedarikçiler” bölümünden en az bir tedarikçi ekleyin.</p>}
      {sekme === 'storJaluzi' && seceneklerHazir && mekanizmaliTurler.length === 0 && (
        <p className="bildirim uyari">Stor/jaluzi modeli için önce ailesi “Mekanizmalı” olan bir ürün türü ekleyin.</p>
      )}

      {/* Her sekme aynı KayitYoneticisi bileşenini kendi alanlarıyla kullanır */}
      {sekme === 'tedarikci' && (
        <KayitYoneticisi<Tedarikci>
          yeniEtiketi="Tedarikçi ekle"
          alanlar={[
            { ad: 'ad', etiket: 'Firma adı', tur: 'metin', zorunlu: true },
            { ad: 'telefon', etiket: 'Telefon', tur: 'metin', zorunlu: true },
          ]}
          bosKayit={{ ad: '', telefon: '' }}
          yukle={tedarikciler.listele}
          ekle={tedarikciler.ekle}
          degisti={seceneklerYenile}
          satir={(t) => (<><strong>{t.ad}</strong><small>{t.telefon}</small></>)}
        />
      )}

      {sekme === 'urunTuru' && (
        <KayitYoneticisi<UrunTuru>
          yeniEtiketi="Ürün türü ekle"
          alanlar={[
            { ad: 'ad', etiket: 'Ad (Tül, Fon, Stor…)', tur: 'metin', zorunlu: true },
            { ad: 'aile', etiket: 'Aile', tur: 'secim', zorunlu: true, secenekler: secenekler<UrunAilesi>(AILE_ADI) },
          ]}
          bosKayit={{ ad: '', aile: '' }}
          yukle={urunTurleri.listele}
          ekle={urunTurleri.ekle}
          degisti={seceneklerYenile}
          satir={(u) => (<><strong>{u.ad}</strong><small>{AILE_ADI[u.aile]}</small></>)}
        />
      )}

      {sekme === 'kumas' && (
        <KayitYoneticisi<Kumas>
          key="kumas"
          yeniEtiketi="Kumaş ekle"
          ornekli={KUMAS_ORNEGI}
          alanlar={modelAlanlari(tedarikciSecenekleri, 'Metre fiyatı')}
          bosKayit={{ kod: '', ad: '', fiyat: '', tedarikciId: '' }}
          yukle={kumaslar.listele}
          ekle={kumaslar.ekle}
          guncelle={kumaslar.guncelle}
          formaCevir={modelFormu}
          satir={(k) => modelSatiri(k, 'metre fiyatı')}
        />
      )}

      {sekme === 'kornisModeli' && (
        <KayitYoneticisi<Kumas>
          key="kornisModeli"
          yeniEtiketi="Korniş modeli ekle"
          ornekli={KORNIS_ORNEGI}
          alanlar={modelAlanlari(tedarikciSecenekleri, 'Metre fiyatı')}
          bosKayit={{ kod: '', ad: '', fiyat: '', tedarikciId: '' }}
          yukle={kornisModelleri.listele}
          ekle={kornisModelleri.ekle}
          guncelle={kornisModelleri.guncelle}
          formaCevir={modelFormu}
          satir={(k) => modelSatiri(k, 'metre fiyatı')}
        />
      )}

      {sekme === 'storJaluzi' && (
        <KayitYoneticisi<StorJaluziModeli>
          key="storJaluzi"
          yeniEtiketi="Stor / jaluzi modeli ekle"
          ornekli={{
            kayittan: (m) => ornekAdi(m.ad, m.urunTuruAd),
            formdan: (veri) => ornekAdi(veri.ad ?? '', urunTuruListesi.find((u) => String(u.id) === veri.urunTuruId)?.ad ?? ''),
            aramaMetni: (m) => `${m.ad} ${m.kod}`,
            fotograf: { bolum: 'stor-jaluzi-modelleri', ipucu: MODEL_IPUCU },
          }}
          alanlar={[
            ...modelAlanlari(tedarikciSecenekleri, 'Fiyat'),
            { ad: 'urunTuruId', etiket: 'Ürün türü', tur: 'secim', zorunlu: true, secenekler: mekanizmaliTurler },
          ]}
          bosKayit={{ kod: '', ad: '', fiyat: '', tedarikciId: '', urunTuruId: '' }}
          yukle={storJaluziModelleri.listele}
          ekle={storJaluziModelleri.ekle}
          guncelle={storJaluziModelleri.guncelle}
          formaCevir={(m) => ({ ...modelFormu(m), urunTuruId: String(m.urunTuruId) })}
          satir={(m) => modelSatiri(m, m.urunTuruAd)}
        />
      )}

      {sekme === 'kornisTipi' && (
        <KayitYoneticisi<KornisTipi>
          yeniEtiketi="Korniş tipi ekle"
          alanlar={[
            { ad: 'kod', etiket: 'Kod', tur: 'metin', zorunlu: true },
            { ad: 'ad', etiket: 'Ad', tur: 'metin', zorunlu: true },
          ]}
          bosKayit={{ kod: '', ad: '' }}
          yukle={kornisTipleri.listele}
          ekle={kornisTipleri.ekle}
          satir={(t) => (
            <>
              <strong>{t.ad} {t.hazirMi && <span className="rozet">Hazır</span>}</strong>
              <small>{t.kod}</small>
            </>
          )}
        />
      )}

      {sekme === 'dahili' && (
        <KayitYoneticisi<DahiliFiyatKalemi>
          yeniEtiketi="Dahili fiyat ekle"
          alanlar={[
            { ad: 'ad', etiket: 'İşlem adı (Dikiş, Montaj…)', tur: 'metin', zorunlu: true },
            { ad: 'birimFiyat', etiket: 'Birim fiyat', tur: 'sayi', zorunlu: true },
            { ad: 'hesapBirimi', etiket: 'Neyle çarpılır', tur: 'secim', zorunlu: true,
              secenekler: secenekler<HesapBirimi>(HESAP_BIRIMI_ADI) },
          ]}
          bosKayit={{ ad: '', birimFiyat: '', hesapBirimi: '' }}
          yukle={dahiliFiyatlar.listele}
          ekle={dahiliFiyatlar.ekle}
          guncelle={dahiliFiyatlar.guncelle}
          formaCevir={(d) => ({ ad: d.ad, birimFiyat: String(d.birimFiyat), hesapBirimi: d.hesapBirimi })}
          satir={(d) => (<><strong>{d.ad}</strong><small>{tl(d.birimFiyat)} / {HESAP_BIRIMI_ADI[d.hesapBirimi]}</small></>)}
        />
      )}

      {/* Kâr kuralı ürün türü başına tektir: ekleme ve düzenleme aynı PUT ucunu çağırır */}
      {sekme === 'kar' && (
        <KayitYoneticisi<KarKurali>
          yeniEtiketi="Kâr kuralı ekle"
          alanlar={[
            { ad: 'urunTuruId', etiket: 'Ürün türü', tur: 'secim', zorunlu: true, secenekler: tumUrunTurleri,
              ipucu: 'Her ürün türünün tek kuralı olur; var olanı seçerseniz güncellenir.' },
            { ad: 'birim', etiket: 'Birim', tur: 'secim', zorunlu: true, secenekler: secenekler<KarBirimi>(KAR_BIRIMI_ADI) },
            { ad: 'tutar', etiket: 'Kâr tutarı (TL)', tur: 'sayi', zorunlu: true },
          ]}
          bosKayit={{ urunTuruId: '', birim: '', tutar: '' }}
          yukle={karKurallari.listele}
          ekle={(v) => karKurallari.kaydet(Number(v.urunTuruId), { birim: v.birim, tutar: v.tutar })}
          guncelle={(_, v) => karKurallari.kaydet(Number(v.urunTuruId), { birim: v.birim, tutar: v.tutar })}
          formaCevir={(k) => ({ urunTuruId: String(k.urunTuruId), birim: k.birim, tutar: String(k.tutar) })}
          satir={(k) => (<><strong>{k.urunTuruAd}</strong><small>{tl(k.tutar)} / {KAR_BIRIMI_ADI[k.birim]}</small></>)}
        />
      )}
    </section>
  )
}
