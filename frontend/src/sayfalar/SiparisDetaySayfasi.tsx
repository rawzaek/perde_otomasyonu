import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import { dikisTalebiGetir, terziUcreti, type DikisTalebi } from '../api/dikisTalebi.ts'
import { gunAy } from '../api/fabrikaListesi.ts'
import { alanHatalariListesi, hataMesaji } from '../api/istemci.ts'
import { katalogSecim, tl, type KatalogSecim } from '../api/katalog.ts'
import { beklenenSahaIsi } from '../api/sahaIsi.ts'
import {
  bittiMi, durumBilgisi, durumIlerlet, kalemDegisebilir, kalemEkle, kalemSil, olcuDegisebilir, olculeriKaydet,
  siparisGetir, siparisIptal, STOR_ADI,
  type SiparisDurumResponse, type SiparisKalemiResponse, type SiparisResponse,
} from '../api/siparis.ts'
import type { TadilatResponse } from '../api/tadilat.ts'
import Alan from '../bilesenler/Alan.tsx'
import DikisTalebiKutusu from '../bilesenler/DikisTalebiKutusu.tsx'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import KumasOrnegi from '../bilesenler/KumasOrnegi.tsx'
import { ornekAdi } from '../bilesenler/kumasGorunumu.ts'
import SahaIsiKutusu from '../bilesenler/SahaIsiKutusu.tsx'
import Simge from '../bilesenler/Simge.tsx'
import { siparisAdimlari } from '../bilesenler/siparisAdimlari.ts'
import { DurumRozeti } from '../bilesenler/SiparisDurumu.tsx'
import { KalemFormu, OlcuSatirlari } from '../bilesenler/SiparisFormlari.tsx'
import {
  BOS_KALEM, BOS_OLCU, kalemIstegi, olcuIstegi, type KalemTaslagi, type OlcuTaslagi,
} from '../bilesenler/siparisTaslak.ts'
import { useOturum } from '../oturum/baglam.ts'

// Sayıyı Türkçe ondalıkla (virgülle) yazar; boşsa boş metin
const sayiYaz = (n: number | null) => (n == null ? '' : String(n).replace('.', ','))

// Siparişin alış, işçilik ve kâr toplamları
type Maliyet = { alis: number; iscilik: number; kar: number }

// Fiyatı hesaplanmış kalemlerin maliyetlerini toplar; hiçbiri hesaplanmadıysa null
function maliyetToplami(kalemler: SiparisKalemiResponse[]): Maliyet | null {
  const hesaplananlar = kalemler.filter((k) => k.satisFiyati != null)
  if (hesaplananlar.length === 0) return null
  return {
    alis: hesaplananlar.reduce((toplam, k) => toplam + (k.alisFiyati ?? 0), 0),
    iscilik: hesaplananlar.reduce((toplam, k) => toplam + (k.iscilikUcreti ?? 0), 0),
    kar: hesaplananlar.reduce((toplam, k) => toplam + (k.karTutari ?? 0), 0),
  }
}

/**
 * Siparişin ayrıntısı (GET /api/siparisler/{id}): kalemler ve ölçüleri.
 * Buradan evde ölçü girilir, kalem eklenip silinir, sipariş bir sonraki duruma geçirilir ya da iptal edilir.
 * Alış, işçilik ve kâr yalnız patrona gelir; ekranda da yalnız doluysa gösterilir.
 */
export default function SiparisDetaySayfasi() {
  const { id } = useParams()
  // Adresteki :id (ör. /siparisler/5 → 5)
  const siparisId = Number(id)
  const konum = useLocation()
  const git = useNavigate()
  const { kullanici, yetkiVar } = useOturum()
  const [siparis, setSiparis] = useState<SiparisResponse | null>(null)
  // Siparişin dikiş talebi: yüklenene kadar undefined, terziye gönderilmediyse null
  const [dikis, setDikis] = useState<DikisTalebi | null>()
  const [hata, setHata] = useState<string | null>(null)
  // Başarı mesajı; yeni sipariş sayfasından gelindiyse 'oluşturuldu' ile başlar
  const [mesaj, setMesaj] = useState<string | null>(
    (konum.state as { yeni?: boolean } | null)?.yeni ? 'Sipariş oluşturuldu.' : null,
  )
  // Ölçü formu açık olan kalemin id'si (aynı anda tek kalem)
  const [olcuKalemi, setOlcuKalemi] = useState<number | null>(null)
  // Kalem ekleme formu açık mı
  const [kalemEkleniyor, setKalemEkleniyor] = useState(false)
  const [ilerletiliyor, setIlerletiliyor] = useState(false)
  // İptal formu açık mı
  const [iptalAcik, setIptalAcik] = useState(false)

  const patron = kullanici?.rol === 'PATRON'

  // Siparişi ve dikiş talebini arka uçtan (yeniden) yükler
  const yukle = useCallback(() => {
    siparisGetir(siparisId)
      .then((s) => { setSiparis(s); setHata(null) })
      .catch((e) => setHata(hataMesaji(e, 'Sipariş yüklenemedi.')))
    dikisTalebiGetir(siparisId).then(setDikis).catch(() => {}) // Asıl hatayı siparişin kendi isteği gösterir
  }, [siparisId])
  useEffect(yukle, [yukle])

  // Sipariş hiç yüklenemediyse (ör. bulunamadı) yalnız hata gösterilir
  if (hata && !siparis) {
    return (
      <section>
        <GeriBaglantisi />
        <HataKutusu mesaj={hata} />
      </section>
    )
  }
  if (!siparis) return <p className="soluk">Yükleniyor…</p>

  const adres = siparis.adres
  const durum = durumBilgisi(siparis.durum)
  // Bu kullanıcı hangi düğmeleri görecek: arka uçtaki kuralların aynısı (asıl kontrolü yine arka uç yapar)
  const ilerletebilir = durum.ilerletYetkisi !== null && (patron || yetkiVar(durum.ilerletYetkisi))
  const iptalEdebilir = !bittiMi(siparis.durum) && yetkiVar('SIPARIS_IPTAL')
  // Terzideki dikiş bitmeden sipariş ilerletilemez (arka uç da engeller)
  const dikisSuruyor = dikis?.durum === 'BEKLIYOR' || dikis?.durum === 'KABUL_EDILDI'
  // Terzinin işi: kumaşlı ürünün dikişi ya da kumaş perdenin tadilatı; stor, jaluzi ve korniş gitmez
  const terziyeGonderilebilir = dikis === null && patron && siparis.durum === 'HAZIRLANIYOR' &&
    siparis.kalemler.some((k) => k.aile === 'KUMASLI' || k.tadilat?.perdeTuru === 'KUMAS')
  // Şu an beklenen ev işi (ölçü ya da montaj) ve varsa kayıtları
  const beklenenIs = beklenenSahaIsi(siparis.durum)
  const olcuyeGiden = siparis.sahaIsleri.find((i) => i.tur === 'OLCU')
  const montajaGiden = siparis.sahaIsleri.find((i) => i.tur === 'MONTAJ')?.gidenAdSoyad
  // Ölçüyü girebilecek tek kişi (patron dışında): ölçüye giden, o belli değilse ölçüyü ilk giren. Kimse yoksa herkes girebilir.
  const olcuyuBaskasiAldi = !patron && siparis.olcuyuAlanId != null && siparis.olcuyuAlanId !== kullanici?.id
  const olcuyeBaskasiGidiyor = !patron && olcuyeGiden?.gidenId != null && olcuyeGiden.gidenId !== kullanici?.id
  const olcuyeBenGidiyorum = olcuyeGiden?.gidenId != null && olcuyeGiden.gidenId === kullanici?.id
  const isiBaskasiAldi = olcuyuBaskasiAldi && !olcuyeBenGidiyorum
  const olcuGirebilir = !siparis.tadilat && olcuDegisebilir(siparis.durum) && !isiBaskasiAldi && !olcuyeBaskasiGidiyor &&
    yetkiVar('OLCU_GIRME_DUZENLEME')
  const kalemDegistirebilir = kalemDegisebilir(siparis.durum) && !isiBaskasiAldi &&
    yetkiVar(['SIPARIS_OLUSTURMA', 'OLCU_GIRME_DUZENLEME'])

  // Durumu değiştiren isteği (ilerletme ya da iptal) gönderir ve sayfayı yeniler
  async function durumDegistir(istek: () => Promise<SiparisDurumResponse>) {
    setIlerletiliyor(true)
    setHata(null)
    setMesaj(null)
    try {
      const c = await istek()
      setIptalAcik(false)
      setOlcuKalemi(null)
      setKalemEkleniyor(false)
      // Eleman teslim ya da iptal edilmiş siparişi göremez; listeye döner
      if (!patron && bittiMi(c.yeniDurum)) return git('/siparisler')
      setMesaj(`Sipariş "${durumBilgisi(c.yeniDurum).ad}" durumuna geçti.`)
      yukle()
    } catch (e) {
      setHata(alanHatalariListesi(e)[0] ?? hataMesaji(e, 'Durum değiştirilemedi.'))
      // Başkası değiştirmiş olabilir: güncel hali getir (hata mesajı ekranda kalsın)
      siparisGetir(siparisId).then(setSiparis).catch(() => {})
      dikisTalebiGetir(siparisId).then(setDikis).catch(() => {})
    } finally {
      setIlerletiliyor(false)
    }
  }

  // Kalemi siler; cevap güncel sipariş olduğu için doğrudan ekrana yazılır
  async function sil(k: SiparisKalemiResponse) {
    setHata(null)
    setMesaj(null)
    try {
      setSiparis(await kalemSil(siparisId, k.id))
      setMesaj(`${k.odaAdi} / ${k.urunTuruAd} silindi.`)
    } catch (e) {
      setHata(hataMesaji(e, 'Kalem silinemedi.'))
    }
  }

  // Uyarılar: cevaptakiler, yoksa yeni sipariş sayfasından taşınanlar
  const uyarilar = siparis.uyarilar.length > 0
    ? siparis.uyarilar
    : ((konum.state as { uyarilar?: string[] } | null)?.uyarilar ?? [])

  // Patrona gelen maliyetlerin toplamı; elemana bu alanlar boş (null) gelir
  // Tadilatta malzeme ve kâr yoktur, dağılım gösterilmez
  const maliyet = patron && !siparis.tadilat ? maliyetToplami(siparis.kalemler) : null
  // Tadilat, Talep alındı ve Ölçü bekliyor adımlarından geçmez
  const atlanan = siparis.tadilat ? 2 : 0
  const { adlar, sira } = siparisAdimlari(siparis.durum)

  return (
    <section>
      <GeriBaglantisi />
      {/* Başlık: müşteri adı ve durum etiketi; altında sipariş no, adres ve ölçüyü alan */}
      <div className="sayfa-basligi">
        <div>
          <h1>{siparis.musteriAdSoyad}</h1>
          <p>
            {siparis.tadilat ? 'Tadilat siparişi' : 'Sipariş'} no {siparis.id}.
            {adres && ` ${adres.baslik ? `${adres.baslik}: ` : ''}${adres.acikAdres}, ${adres.mahalle ? `${adres.mahalle}, ` : ''}${adres.ilce}/${adres.il}.`}
            {siparis.olcuyuAlanAdSoyad && ` Ölçüyü alan: ${siparis.olcuyuAlanAdSoyad}.`}
            {siparis.durum === 'TESLIM_EDILDI' && montajaGiden && ` Montaja giden: ${montajaGiden}.`}
          </p>
        </div>
        <DurumRozeti durum={siparis.durum} />
      </div>

      {/* Durum adımları: geçilenler tema renginde, şu anki adım kendi durum renginde */}
      {siparis.durum === 'IPTAL_EDILDI' ? (
        <p className="bildirim uyari">Sipariş iptal edildi. Gerekçe: {siparis.iptalGerekcesi}</p>
      ) : (
        <ol className={siparis.tadilat ? 'durum-adimlari kisa' : 'durum-adimlari'} aria-label="Sipariş durumu">
          {adlar.slice(atlanan).map((ad, i) => (
            <li key={ad} aria-current={i === sira - atlanan ? 'step' : undefined}
              className={i < sira - atlanan ? 'gecti' : i === sira - atlanan ? `simdi durum-${siparis.durum.toLowerCase()}` : undefined}>
              {ad}
            </li>
          ))}
        </ol>
      )}

      {/* Bildirimler: başarı, hata ve uyarılar */}
      {mesaj && <p className="bildirim basari" role="status">{mesaj}</p>}
      <HataKutusu mesaj={hata} />
      {uyarilar.map((u) => <p key={u} className="bildirim uyari">{u}</p>)}
      {isiBaskasiAldi && (
        <p className="bildirim uyari">
          Bu siparişin ölçüsünü {siparis.olcuyuAlanAdSoyad} aldı; değişiklikleri o ya da patron yapabilir.
        </p>
      )}
      {!isiBaskasiAldi && olcuyeBaskasiGidiyor && olcuDegisebilir(siparis.durum) && yetkiVar('OLCU_GIRME_DUZENLEME') && (
        <p className="bildirim uyari">Ölçüye {olcuyeGiden.gidenAdSoyad} gidiyor; ölçüyü o ya da patron girebilir.</p>
      )}

      <div className="ozetli-duzen">
        <div>
          <h2>{siparis.kalemler.length} {siparis.tadilat ? 'perde' : 'kalem'}</h2>
          {siparis.kalemler.map((k) => (
            <article key={k.id} className="siparis-kalemi">
              <KumasOrnegi ad={ornekAdi(k.katalogKalemiAd, k.urunTuruAd)} />
              <div>
                <div className="kalem-basligi">
                  <h3>{k.odaAdi}</h3>
                  <strong>{k.satisFiyati == null ? 'Fiyat yok' : tl(k.satisFiyati)}</strong>
                </div>
                <p className="soluk">
                  {k.urunTuruAd}{k.storTuru && ` (${STOR_ADI[k.storTuru]})`}, {k.katalogKalemiAd}
                  {k.kumasMetresi != null && `, ${sayiYaz(k.kumasMetresi)} m kumaş`}
                </p>
                {/* Fabrika listesindeki işaret; tadilatta fabrikadan ürün istenmez */}
                {k.fabrikaIptaliBekliyor ? (
                  <p className="bildirim uyari">
                    Bu ürün fabrikaya verilmişti, iptalin bildirilmesi gerekiyor. <Link to="/fabrika">Fabrika listesine git</Link>
                  </p>
                ) : k.fabrikaSiparisZamani ? (
                  <p>Fabrikaya {gunAy(k.fabrikaSiparisZamani)} günü sipariş verildi.</p>
                ) : siparis.durum === 'HAZIRLANIYOR' && !siparis.tadilat && (
                  <p className="soluk">Fabrikaya henüz sipariş verilmedi.</p>
                )}

                {/* Ölçü formu açıksa form, değilse ölçü tablosu ve kalemin düğmeleri */}
                {olcuKalemi === k.id ? (
                  <OlcuFormu kalem={k}
                    vazgec={() => setOlcuKalemi(null)}
                    kaydet={async (olculer) => {
                      const guncel = await olculeriKaydet(siparisId, k.id, olculer.map((o) => olcuIstegi(o, k.aile)))
                      setSiparis(guncel)
                      setOlcuKalemi(null)
                      setMesaj(`${k.odaAdi} ölçüleri kaydedildi.`)
                    }} />
                ) : (
                  <>
                    {k.tadilat ? <TadilatTablosu tadilat={k.tadilat} /> : <OlcuTablosu kalem={k} />}
                    {(olcuGirebilir || kalemDegistirebilir) && (
                      <div className="dugmeler">
                        {olcuGirebilir && (
                          <button type="button" className="dugme kucuk"
                            onClick={() => { setOlcuKalemi(k.id); setMesaj(null) }}>
                            <Simge ad="cetvel" />
                            {k.olculer.some((o) => o.kesinOlcu) ? 'Ölçüyü düzenle' : 'Evde ölçü gir'}
                          </button>
                        )}
                        {kalemDegistirebilir && siparis.kalemler.length > 1 && (
                          <button type="button" className="dugme kucuk tehlike" onClick={() => sil(k)}>
                            <Simge ad="cop" />
                            Kalemi sil
                          </button>
                        )}
                      </div>
                    )}
                  </>
                )}
              </div>
            </article>
          ))}

          {/* Siparişe yeni kalem ekleme (yalnız Talep alındı / Ölçü bekliyor durumunda) */}
          {kalemDegistirebilir && (
            kalemEkleniyor ? (
              <KalemEkleFormu vazgec={() => setKalemEkleniyor(false)}
                ekle={async (istekler) => {
                  setSiparis(await kalemEkle(siparisId, istekler))
                  setKalemEkleniyor(false)
                  setMesaj('Kalem eklendi.')
                }} />
            ) : (
              <button type="button" className="dugme" onClick={() => setKalemEkleniyor(true)}>
                <Simge ad="arti" />
                Kalem ekle
              </button>
            )
          )}
        </div>

        {/* Tahmini ücret, (yalnız patrona) maliyet dağılımı, durumu ilerletme düğmeleri ve iptal */}
        <aside className="ozet-kutusu">
          <div>
            <p className="soluk">Tahmini ücret</p>
            {siparis.tahminiUcret == null
              ? <p><strong>Ölçü girilince hesaplanır.</strong></p>
              : <p className="buyuk-tutar">{tl(siparis.tahminiUcret)}</p>}
          </div>
          {maliyet && <MaliyetDagilimi {...maliyet} />}
          {beklenenIs && (
            <SahaIsiKutusu siparisId={siparisId} tur={beklenenIs} is={siparis.sahaIsleri.find((i) => i.tur === beklenenIs)}
              olcuyuBaskasiAldi={beklenenIs === 'OLCU' && olcuyuBaskasiAldi} degisti={yukle} />
          )}
          {(dikis || terziyeGonderilebilir) && (
            <DikisTalebiKutusu siparisId={siparisId} talep={dikis ?? null} patron={patron}
              ucret={(fiyatlar) => terziUcreti(fiyatlar, siparis)} degisti={yukle} />
          )}
          {iptalAcik && iptalEdebilir ? (
            <IptalFormu gonderiliyor={ilerletiliyor} vazgec={() => setIptalAcik(false)}
              iptalEt={(gerekce) => durumDegistir(() => siparisIptal(siparisId, gerekce))} />
          ) : (
            <>
              {ilerletebilir && durum.ilerlet.map((d) => (
                <button key={d.yazi} type="button" className="dugme ana" disabled={ilerletiliyor || dikisSuruyor}
                  onClick={() => durumDegistir(() => durumIlerlet(siparisId, siparis.durum, d.teslimSekli))}>
                  {ilerletiliyor ? 'Kaydediliyor…' : d.yazi}
                </button>
              ))}
              {iptalEdebilir && (
                <button type="button" className="dugme tehlike" disabled={ilerletiliyor} onClick={() => setIptalAcik(true)}>
                  Siparişi iptal et
                </button>
              )}
            </>
          )}
          {siparis.durum === 'TESLIM_EDILDI' && <p><strong>Bu sipariş tamamlandı.</strong></p>}
        </aside>
      </div>
    </section>
  )
}

// Sayfanın başındaki sipariş listesine dönüş bağlantısı
function GeriBaglantisi() {
  return <Link to="/siparisler" className="geri"><Simge ad="solOk" />Siparişler</Link>
}

// Kalemin ölçüleri; sütunlar ürün ailesine göre değişir (kornişte boy, yalnız kumaşlıda pile)
function OlcuTablosu({ kalem }: { kalem: SiparisKalemiResponse }) {
  if (kalem.olculer.length === 0) return <p className="soluk olcu-yok">Ölçü girilmedi. Girilince fiyat hesaplanır.</p>
  return (
    <table className="olcu-tablosu">
      <thead>
        <tr>
          <th>Cam</th><th>En</th>
          {kalem.aile !== 'METRELIK' && <th>Boy</th>}
          {kalem.aile === 'KUMASLI' && <th>Pile</th>}
          <th>Ölçü</th>
        </tr>
      </thead>
      <tbody>
        {kalem.olculer.map((o) => (
          <tr key={o.id}>
            <td>{o.camAciklamasi ?? 'Belirtilmedi'}</td>
            <td>{sayiYaz(o.en)} cm</td>
            {kalem.aile !== 'METRELIK' && <td>{sayiYaz(o.boy)} cm</td>}
            {kalem.aile === 'KUMASLI' && <td>{sayiYaz(o.pileOrani)}</td>}
            <td>{o.kesinOlcu ? 'Kesin' : 'Tahmini'}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}

// Tadilat kaleminde yapılacak işlemler ve fiyatları
function TadilatTablosu({ tadilat }: { tadilat: TadilatResponse }) {
  return (
    <>
      {tadilat.aciklama && <p>{tadilat.aciklama}</p>}
      <table className="olcu-tablosu">
        <thead><tr><th>İşlem</th><th>Yeni ölçü</th><th>Adet</th><th>Tutar</th></tr></thead>
        <tbody>
          {tadilat.islemler.map((i) => (
            <tr key={i.id}>
              <td>{i.ad}</td><td>{i.yeniOlcu == null ? '-' : `${sayiYaz(i.yeniOlcu)} cm`}</td><td>{i.adet}</td><td>{tl(i.tutar)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  )
}

// Alış, işçilik ve kârın ücret içindeki payı: oranlı bir çubuk ve tutarlar
function MaliyetDagilimi(p: Maliyet) {
  return (
    <>
      <div className="maliyet-cubugu" aria-hidden="true">
        <span className="pay-alis" style={{ flexGrow: p.alis }} />
        <span className="pay-iscilik" style={{ flexGrow: p.iscilik }} />
        <span className="pay-kar" style={{ flexGrow: p.kar }} />
      </div>
      <dl>
        <div><dt><span className="pay-alis" />Alış</dt><dd>{tl(p.alis)}</dd></div>
        <div><dt><span className="pay-iscilik" />İşçilik</dt><dd>{tl(p.iscilik)}</dd></div>
        <div><dt><span className="pay-kar" />Kâr</dt><dd>{tl(p.kar)}</dd></div>
      </dl>
      <p className="soluk">Alış, işçilik ve kârı yalnız patron görür.</p>
    </>
  )
}

/** Sipariş iptali: gerekçe zorunlu. Geri alınamadığı için ayrı bir onay adımıdır. */
function IptalFormu(p: { gonderiliyor: boolean; iptalEt: (gerekce: string) => void; vazgec: () => void }) {
  const [gerekce, setGerekce] = useState('')
  return (
    <form className="iptal-formu" onSubmit={(e) => { e.preventDefault(); p.iptalEt(gerekce.trim()) }}>
      <Alan etiket="İptal gerekçesi" name="gerekce" value={gerekce} maxLength={500} autoFocus
        onChange={(e) => setGerekce(e.target.value)} />
      <p className="soluk">İptal edilen sipariş geri açılamaz.</p>
      <div className="dugmeler">
        <button type="submit" className="dugme tehlike" disabled={p.gonderiliyor || !gerekce.trim()}>
          {p.gonderiliyor ? 'Kaydediliyor…' : 'Siparişi iptal et'}
        </button>
        <button type="button" className="dugme" onClick={p.vazgec}>Vazgeç</button>
      </div>
    </form>
  )
}

/** Evde alınan ölçüler. Gönderilen liste kalemin bütün ölçüleridir; eskiler silinir. */
function OlcuFormu(p: {
  kalem: SiparisKalemiResponse
  kaydet: (o: OlcuTaslagi[]) => Promise<void>
  vazgec: () => void
}) {
  const { kalem } = p
  // Form, kalemin var olan ölçüleriyle doldurulur; ölçü yoksa bir boş satırla başlar
  const [olculer, setOlculer] = useState<OlcuTaslagi[]>(() =>
    kalem.olculer.length > 0
      ? kalem.olculer.map((o) => ({
          en: sayiYaz(o.en), boy: sayiYaz(o.boy), pileOrani: sayiYaz(o.pileOrani), camAciklamasi: o.camAciklamasi ?? '',
        }))
      : [{ ...BOS_OLCU }],
  )
  const [hata, setHata] = useState<string | null>(null)
  const [ayrintilar, setAyrintilar] = useState<string[]>([])
  const [gonderiliyor, setGonderiliyor] = useState(false)

  async function gonder(e: FormEvent) {
    e.preventDefault()
    setGonderiliyor(true)
    setHata(null)
    setAyrintilar([])
    try {
      // Kaydetme işi üst bileşende (istek + ekranı güncelleme); burada yalnız hata yakalanır
      await p.kaydet(olculer)
    } catch (err) {
      setHata(hataMesaji(err, 'Ölçüler kaydedilemedi.'))
      setAyrintilar(alanHatalariListesi(err))
    } finally {
      setGonderiliyor(false)
    }
  }

  return (
    <form className="form-kutusu" onSubmit={gonder}>
      {/* enAzBir: evde ölçüde en az bir cam satırı kalmalı */}
      <OlcuSatirlari aile={kalem.aile} olculer={olculer} degistir={setOlculer} enAzBir />
      <HataKutusu mesaj={hata} ayrintilar={ayrintilar} />
      <div className="dugmeler">
        <button type="submit" className="dugme ana" disabled={gonderiliyor}>{gonderiliyor ? 'Kaydediliyor…' : 'Ölçüleri kaydet'}</button>
        <button type="button" className="dugme" onClick={p.vazgec}>Vazgeç</button>
      </div>
    </form>
  )
}

/** Var olan siparişe yeni kalem (ör. evde yeni oda çıktı). */
function KalemEkleFormu(p: {
  ekle: (k: ReturnType<typeof kalemIstegi>[]) => Promise<void>
  vazgec: () => void
}) {
  const [secim, setSecim] = useState<KatalogSecim | null>(null)
  // Katalog seçim listesi form açılınca yüklenir; tek bir yeni kalem doldurulur
  const [kalem, setKalem] = useState<KalemTaslagi>({ ...BOS_KALEM })
  const [hata, setHata] = useState<string | null>(null)
  const [ayrintilar, setAyrintilar] = useState<string[]>([])
  const [gonderiliyor, setGonderiliyor] = useState(false)

  useEffect(() => {
    katalogSecim().then(setSecim).catch((e) => setHata(hataMesaji(e, 'Katalog yüklenemedi.')))
  }, [])

  async function gonder(e: FormEvent) {
    e.preventDefault()
    if (!secim) return
    setGonderiliyor(true)
    setHata(null)
    setAyrintilar([])
    try {
      // Taslak isteğe çevrilir; ekleme ve ekranı güncelleme üst bileşende
      await p.ekle([kalemIstegi(kalem, secim)])
    } catch (err) {
      setHata(hataMesaji(err, 'Kalem eklenemedi.'))
      setAyrintilar(alanHatalariListesi(err))
    } finally {
      setGonderiliyor(false)
    }
  }

  return (
    <form className="form-kutusu" onSubmit={gonder}>
      {secim ? (
        <KalemFormu secim={secim} deger={kalem} degistir={setKalem} baslik="Yeni kalem" />
      ) : (
        !hata && <p className="soluk">Katalog yükleniyor…</p>
      )}
      <HataKutusu mesaj={hata} ayrintilar={ayrintilar} />
      <div className="dugmeler">
        <button type="submit" className="dugme ana" disabled={gonderiliyor || !secim}>{gonderiliyor ? 'Kaydediliyor…' : 'Kalemi ekle'}</button>
        <button type="button" className="dugme" onClick={p.vazgec}>Vazgeç</button>
      </div>
    </form>
  )
}
