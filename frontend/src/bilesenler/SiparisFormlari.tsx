import type { KatalogSecim, SecimKalemi, UrunAilesi, UrunTuru } from '../api/katalog.ts'
import type { StorTuru } from '../api/siparis.ts'
import { BOS_OLCU, odaListesi, type KalemTaslagi, type OlcuTaslagi } from './siparisTaslak.ts'

// Sipariş oluşturma, kalem ekleme ve ölçü girişinde ortak kullanılan form parçaları.

/** Ürün türünün ailesine göre seçilecek katalog listesi. */
function katalogListesi(secim: KatalogSecim, urunTuru: UrunTuru | undefined): SecimKalemi[] {
  if (!urunTuru) return []
  if (urunTuru.aile === 'KUMASLI') return secim.kumaslar
  if (urunTuru.aile === 'METRELIK') return secim.kornisModelleri
  if (urunTuru.aile === 'MEKANIZMALI') return secim.storJaluziModelleri.filter((m) => m.urunTuruId === urunTuru.id)
  return []
}

// İkinci seçim kutusunun etiketi ailesine göre değişir
const KATALOG_ETIKETI: Record<UrunAilesi, string> = {
  KUMASLI: 'Kumaş',
  MEKANIZMALI: 'Model',
  METRELIK: 'Korniş modeli',
  TADILAT: 'Kalem',
}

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
  // Sipariş alınabilen aileler (tadilat henüz arka uçta yok).
  const turler = secim.urunTurleri.filter((u) => u.aile !== 'TADILAT')

  return (
    <fieldset className="ayar-grubu">
      <legend>{p.baslik}</legend>
      <div className="iki-sutun">
        <div className="alan">
          <label>
            Ürün türü
            <select required value={k.urunTuruId}
              onChange={(e) => {
                // Ürün türü değişince önceki kumaş/model seçimi geçersiz olur; stor türü yeniden önerilir
                const u = secim.urunTurleri.find((x) => String(x.id) === e.target.value)
                guncelle({ urunTuruId: e.target.value, katalogKalemiId: '', storTuru: u ? onerilenStorTuru(u) : '' })
              }}>
              <option value="">Seçin</option>
              {turler.map((u) => <option key={u.id} value={u.id}>{u.ad}</option>)}
            </select>
          </label>
        </div>
        <div className="alan">
          <label>
            {urunTuru ? KATALOG_ETIKETI[urunTuru.aile] : 'Kumaş / model'}
            <select required value={k.katalogKalemiId} disabled={!urunTuru}
              onChange={(e) => guncelle({ katalogKalemiId: e.target.value })}>
              <option value="">Seçin</option>
              {liste.map((m) => <option key={m.id} value={m.id}>{m.ad} ({m.kod})</option>)}
            </select>
          </label>
          {urunTuru && liste.length === 0 && (
            <small className="alan-hatasi">Bu ürün türü için katalogda kayıt yok.</small>
          )}
        </div>
      </div>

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
        <small className="bilgi">Virgülle ayırın; her oda için ayrı kalem açılır.</small>
      </div>

      {/* Tek odada tahmini ölçü girilebilir; çok odada bilgi notu gösterilir */}
      {tekOda ? (
        <OlcuSatirlari aile={urunTuru?.aile} olculer={k.olculer} degistir={(olculer) => guncelle({ olculer })}
          bosMetni="Tahmini ölçü isteğe bağlı; girilirse fiyat hemen hesaplanır." />
      ) : (
        <small className="bilgi">Birden çok oda seçildiğinde ölçüler her odanın kalemine sonradan girilir.</small>
      )}

      {p.cikar && (
        <button type="button" className="ikincil" onClick={p.cikar}>Bu kalemi çıkar</button>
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
      {olculer.length === 0 && p.bosMetni && <small className="bilgi">{p.bosMetni}</small>}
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
            <button type="button" className="baglanti-dugme" aria-label={`${i + 1}. ölçüyü sil`}
              onClick={() => p.degistir(olculer.filter((_, j) => j !== i))}>
              Sil
            </button>
          )}
        </div>
      ))}
      <button type="button" className="ikincil" onClick={() => p.degistir([...olculer, { ...BOS_OLCU }])}>
        + Cam / ölçü ekle
      </button>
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
