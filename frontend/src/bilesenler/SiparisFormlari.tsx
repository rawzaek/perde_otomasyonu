import { useId } from 'react'
import type { GorselBolumu, KatalogSecim, UrunAilesi, UrunTuru } from '../api/katalog.ts'
import type { StorTuru } from '../api/siparis.ts'
import KatalogFotografi from './KatalogFotografi.tsx'
import KumasOrnegi from './KumasOrnegi.tsx'
import { ornekAdi } from './kumasGorunumu.ts'
import Simge from './Simge.tsx'
import { BOS_OLCU, katalogListesi, odaListesi, type KalemTaslagi, type OlcuTaslagi } from './siparisTaslak.ts'

// Sipariş oluşturma, kalem ekleme ve ölçü girişinde ortak kullanılan form parçaları.

// Kumaş/model seçiminin başlığı ürün ailesine göre değişir
const KATALOG_ETIKETI: Record<UrunAilesi, string> = {
  KUMASLI: 'Kumaş',
  MEKANIZMALI: 'Model',
  METRELIK: 'Korniş modeli',
  TADILAT: 'Kalem',
}

// Seçilecek kaydın fotoğrafının arka uçta hangi bölümde olduğu (bkz. katalogListesi)
const gorselBolumu = (aile: UrunAilesi): GorselBolumu =>
  aile === 'METRELIK' ? 'kornis-modelleri' : aile === 'MEKANIZMALI' ? 'stor-jaluzi-modelleri' : 'kumaslar'

// Ürün türünün adında "stor" geçiyorsa normal stor, geçmiyorsa jaluzi önerilir; kullanıcı değiştirebilir.
const onerilenStorTuru = (u: UrunTuru): '' | StorTuru =>
  u.ad.toLocaleLowerCase('tr').includes('stor') ? 'NORMAL' : ''

/** Bir sipariş kalemi: ürün türü, kumaş/model, odalar ve isteğe bağlı tahmini ölçüler. */
export function KalemFormu(p: {
  secim: KatalogSecim
  deger: KalemTaslagi
  degistir: (k: KalemTaslagi) => void
  baslik: string
  cikar?: () => void
}) {
  const { secim, deger: k } = p
  // Seçili ürün türü ve ona göre seçilebilecek kumaş/model listesi
  const urunTuru = secim.urunTurleri.find((u) => String(u.id) === k.urunTuruId)
  const liste = katalogListesi(secim, urunTuru)
  // Ölçü yalnız tek oda yazıldığında girilebilir (birden çok odada hangi ölçünün hangi odaya ait olduğu belli olmaz)
  const tekOda = odaListesi(k.odalar).length <= 1
  // Kalemin bazı alanlarını değiştirip üst bileşene bildirir
  const guncelle = (parca: Partial<KalemTaslagi>) => p.degistir({ ...k, ...parca })
  // Sipariş alınabilen aileler (tadilat ayrı sayfada, kendi siparişiyle alınır).
  const turler = secim.urunTurleri.filter((u) => u.aile !== 'TADILAT')

  // Sayfada birden çok kalem formu olabildiği için seçim kutularının grup adı her formda farklıdır
  const grupAdi = useId()

  // Ürün türü değişince önceki kumaş/model seçimi geçersiz olur; stor türü yeniden önerilir
  function urunTuruSec(u: UrunTuru) {
    guncelle({ urunTuruId: String(u.id), katalogKalemiId: '', storTuru: onerilenStorTuru(u) })
  }

  return (
    <fieldset className="siparis-bolumu">
      <legend>{p.baslik}</legend>

      <fieldset>
        <legend className="alan-etiketi">Ürün türü</legend>
        <div className="secim-dugmeleri">
          {turler.map((u) => (
            <label key={u.id}>
              <input type="radio" required name={`${grupAdi}-tur`} checked={k.urunTuruId === String(u.id)}
                onChange={() => urunTuruSec(u)} />
              <span>{u.ad}</span>
            </label>
          ))}
        </div>
        {turler.length === 0 && <small className="alan-hatasi">Katalogda ürün türü yok.</small>}
      </fieldset>

      {/* Kumaş ya da model, örneğine bakılarak seçilir */}
      {urunTuru && (
        <fieldset>
          <legend className="alan-etiketi">{KATALOG_ETIKETI[urunTuru.aile]}</legend>
          {liste.length === 0 ? (
            <small className="alan-hatasi">Bu ürün türü için katalogda kayıt yok.</small>
          ) : (
            <div className="kumas-secici">
              {liste.map((m) => (
                <label key={m.id}>
                  <input type="radio" required name={`${grupAdi}-kumas`} checked={k.katalogKalemiId === String(m.id)}
                    onChange={() => guncelle({ katalogKalemiId: String(m.id) })} />
                  {m.gorselVar
                    ? <KatalogFotografi bolum={gorselBolumu(urunTuru.aile)} id={m.id} ad={ornekAdi(m.ad, urunTuru.ad)} />
                    : <KumasOrnegi ad={ornekAdi(m.ad, urunTuru.ad)} />}
                  <span className="secildi-isareti"><Simge ad="onay" /></span>
                  <span className="kumas-adi">{m.ad} <small>{m.kod}</small></span>
                </label>
              ))}
            </div>
          )}
        </fieldset>
      )}

      {/* Mekanizmalı ailede stor mu jaluzi mi; fiyat hesabı buna göre değişir */}
      {urunTuru?.aile === 'MEKANIZMALI' && (
        <div className="alan">
          <label>
            Mekanizma
            <select value={k.storTuru} onChange={(e) => guncelle({ storTuru: e.target.value as '' | StorTuru })}>
              <option value="">Jaluzi</option>
              <option value="NORMAL">Stor (normal)</option>
              <option value="ZEBRA">Stor (zebra)</option>
            </select>
          </label>
        </div>
      )}

      <div className="alan">
        <label>
          Oda(lar)
          {/* Birden çok oda yazılırsa girilmiş ölçüler temizlenir */}
          <input required value={k.odalar} maxLength={500} placeholder="Salon, Yatak odası"
            onChange={(e) => guncelle({ odalar: e.target.value, olculer: odaListesi(e.target.value).length > 1 ? [] : k.olculer })} />
        </label>
        <small className="soluk">Virgülle ayırın; her oda için ayrı kalem açılır.</small>
      </div>

      {/* Tek odada tahmini ölçü girilebilir; çok odada bilgi notu gösterilir */}
      {tekOda ? (
        <OlcuSatirlari aile={urunTuru?.aile} olculer={k.olculer} degistir={(olculer) => guncelle({ olculer })}
          bosMetni="Tahmini ölçü isteğe bağlı; girilirse sipariş kaydedilince fiyat hesaplanır." />
      ) : (
        <small className="soluk">Birden çok oda seçildiğinde ölçüler her odanın kalemine sonradan girilir.</small>
      )}

      {p.cikar && (
        <div className="dugmeler">
          <button type="button" className="dugme kucuk tehlike" onClick={p.cikar}>
            <Simge ad="cop" />
            Bu kalemi çıkar
          </button>
        </div>
      )}
    </fieldset>
  )
}

/** Bir kalemin camları: en, boy (korniş hariç), pile oranı (yalnız kumaşlı) ve açıklama. */
export function OlcuSatirlari(p: {
  aile: UrunAilesi | undefined
  olculer: OlcuTaslagi[]
  degistir: (o: OlcuTaslagi[]) => void
  bosMetni?: string
  enAzBir?: boolean
}) {
  const { aile, olculer } = p
  // i. ölçü satırının bazı alanlarını değiştirir
  const satirDegistir = (i: number, parca: Partial<OlcuTaslagi>) =>
    p.degistir(olculer.map((o, j) => (j === i ? { ...o, ...parca } : o)))

  return (
    <div className="olculer">
      {olculer.length === 0 && p.bosMetni && <small className="soluk">{p.bosMetni}</small>}
      {olculer.map((o, i) => (
        <div key={i} className="olcu-satiri">
          <OlcuGirdisi etiket="En (cm)" deger={o.en} zorunlu degistir={(d) => satirDegistir(i, { en: d })} />
          {/* Boy korniş dışında, pile oranı yalnız kumaşlı üründe sorulur */}
          {aile !== 'METRELIK' && (
            <OlcuGirdisi etiket="Boy (cm)" deger={o.boy} zorunlu degistir={(d) => satirDegistir(i, { boy: d })} />
          )}
          {aile === 'KUMASLI' && (
            <OlcuGirdisi etiket="Pile" deger={o.pileOrani} zorunlu ipucu="ör. 2,5"
              degistir={(d) => satirDegistir(i, { pileOrani: d })} />
          )}
          <div className="alan olcu-aciklama">
            <label>
              Cam
              <input value={o.camAciklamasi} maxLength={200} placeholder="Sol pencere"
                onChange={(e) => satirDegistir(i, { camAciklamasi: e.target.value })} />
            </label>
          </div>
          {/* Evde ölçü girişinde en az bir satır kalmalı (enAzBir) */}
          {(!p.enAzBir || olculer.length > 1) && (
            <button type="button" className="simge-dugmesi" aria-label={`${i + 1}. ölçüyü sil`}
              onClick={() => p.degistir(olculer.filter((_, j) => j !== i))}>
              <Simge ad="cop" />
            </button>
          )}
        </div>
      ))}
      <div className="dugmeler">
        <button type="button" className="dugme kucuk" onClick={() => p.degistir([...olculer, { ...BOS_OLCU }])}>
          <Simge ad="arti" />
          Cam / ölçü ekle
        </button>
      </div>
    </div>
  )
}

// Ondalıklı sayı kutusu: telefonda sayı klavyesi açar, en fazla 2 ondalık kabul eder
function OlcuGirdisi(p: { etiket: string; deger: string; degistir: (d: string) => void; zorunlu?: boolean; ipucu?: string }) {
  return (
    <div className="alan">
      <label>
        {p.etiket}
        <input value={p.deger} required={p.zorunlu} inputMode="decimal" placeholder={p.ipucu}
          pattern="[0-9]+([.,][0-9]{1,2})?" title="Sayı girin, ör. 120 ya da 2,5"
          onChange={(e) => p.degistir(e.target.value)} />
      </label>
    </div>
  )
}
