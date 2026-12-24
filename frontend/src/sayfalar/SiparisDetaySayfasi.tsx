import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import { alanHatalariListesi, hataMesaji } from '../api/istemci.ts'
import { katalogSecim, tl, type KatalogSecim } from '../api/katalog.ts'
import {
  bittiMi, durumBilgisi, durumIlerlet, kalemDegisebilir, kalemEkle, kalemSil, olcuDegisebilir, olculeriKaydet,
  siparisGetir, siparisIptal,
  type SiparisDurumKodu, type SiparisDurumResponse, type SiparisKalemiResponse, type SiparisResponse,
} from '../api/siparis.ts'
import Alan from '../bilesenler/Alan.tsx'
import { KalemFormu, OlcuSatirlari } from '../bilesenler/SiparisFormlari.tsx'
import {
  BOS_KALEM, BOS_OLCU, kalemIstegi, olcuIstegi, type KalemTaslagi, type OlcuTaslagi,
} from '../bilesenler/siparisTaslak.ts'
import { useOturum } from '../oturum/baglam.ts'

// Stor türünün ekranda görünen adı
const STOR_ADI = { NORMAL: 'normal stor', ZEBRA: 'zebra stor' } as const
// Sayıyı Türkçe ondalıkla (virgülle) yazar; boşsa boş metin
const sayiYaz = (n: number | null) => (n == null ? '' : String(n).replace('.', ','))
const cm = (n: number | null) => (n == null ? '' : `${sayiYaz(n)}`)

// Kumaş metresi ve (yalnız patrona gelen) alış, işçilik, kâr; boş olanlar yazılmaz.
const maliyetSatiri = (k: SiparisKalemiResponse) =>
  [
    k.kumasMetresi != null && `Kumaş: ${sayiYaz(k.kumasMetresi)} m`,
    k.alisFiyati != null && `Alış ${tl(k.alisFiyati)}`,
    k.iscilikUcreti != null && `İşçilik ${tl(k.iscilikUcreti)}`,
    k.karTutari != null && `Kâr ${tl(k.karTutari)}`,
  ].filter(Boolean).join(' · ')

// Durum çizgisinin adımları. Teslim şekli seçilene kadar o adım genel adıyla ("Teslim bekliyor") görünür.
const adimlar = (d: SiparisDurumKodu) => {
  const teslim = d === 'MONTAJ_BEKLIYOR' || d === 'DUKKANDAN_TESLIM_BEKLIYOR' ? d : null
  const kodlar = ['TALEP_ALINDI', 'OLCU_BEKLIYOR', 'ONAY_BEKLIYOR', 'HAZIRLANIYOR'] as const
  return [
    ...kodlar.map((kod) => ({ ad: durumBilgisi(kod).ad, simdi: kod === d })),
    { ad: teslim ? durumBilgisi(teslim).ad : 'Teslim bekliyor', simdi: teslim !== null },
    { ad: durumBilgisi('TESLIM_EDILDI').ad, simdi: d === 'TESLIM_EDILDI' },
  ]
}

/**
 * Siparişin ayrıntısı (GET /api/siparisler/{id}): kalemler ve ölçüleri.
 * Buradan evde ölçü girilir, kalem eklenip silinir sipariş bir sonraki duruma geçirilir ya da iptal edilir.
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

  // Siparişi arka uçtan (yeniden) yükler
  const yukle = useCallback(() => {
    siparisGetir(siparisId)
      .then((s) => { setSiparis(s); setHata(null) })
      .catch((e) => setHata(hataMesaji(e, 'Sipariş yüklenemedi.')))
  }, [siparisId])
  useEffect(yukle, [yukle])

  // Sipariş hiç yüklenemediyse (ör. bulunamadı) yalnız hata gösterilir
  if (hata && !siparis) {
    return (
      <section>
        <p className="geri"><Link to="/siparisler">← Siparişler</Link></p>
        <p className="hata">{hata}</p>
      </section>
    )
  }
  if (!siparis) return <p className="bilgi">Yükleniyor…</p>

  const adres = siparis.adres
  const durum = durumBilgisi(siparis.durum)
  // Bu kullanıcı hangi düğmeleri görecek: arka uçtaki kuralların aynısı (asıl kontrolü yine arka uç yapar)
  const ilerletebilir = durum.ilerletYetkisi !== null && (patron || yetkiVar(durum.ilerletYetkisi))
  const iptalEdebilir = !bittiMi(siparis.durum) && yetkiVar('SIPARIS_IPTAL')
  // İşi alan belliyse ölçü ve kalem değişikliğini yalnız o ve patron yapar.
  const isiBaskasiAldi = !patron && siparis.olcuyuAlanId != null && siparis.olcuyuAlanId !== kullanici?.id
  const olcuGirebilir = olcuDegisebilir(siparis.durum) && !isiBaskasiAldi && yetkiVar('OLCU_GIRME_DUZENLEME')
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

  return (
    <section className="siparis-detay">
      <p className="geri"><Link to="/siparisler">← Siparişler</Link></p>
      <div className="baslik-satiri">
        {/* Başlık: müşteri adı ve durum rozeti; altında sipariş no, adres ve ölçüyü alan */}
        <h1>{siparis.musteriAdSoyad}</h1>
        <span className={`rozet durum-${siparis.durum.toLowerCase()}`}>{durum.ad}</span>
      </div>
      <p className="bilgi">
        Sipariş no {siparis.id}
        {adres && ` · ${adres.baslik ? `${adres.baslik}: ` : ''}${adres.acikAdres}, ${adres.mahalle ? `${adres.mahalle}, ` : ''}${adres.ilce}/${adres.il}`}
        {siparis.olcuyuAlanAdSoyad && ` · Ölçüyü alan: ${siparis.olcuyuAlanAdSoyad}`}
      </p>

      {/* Durum çizgisi: geçilen adımlar soluk, şu anki adım koyu */}
      {siparis.durum === 'IPTAL_EDILDI' ? (
        <p className="uyari">Sipariş iptal edildi. Gerekçe: {siparis.iptalGerekcesi}</p>
      ) : (
        <ol className="durum-cizgisi" aria-label="Sipariş durumu" style={{ gridTemplateColumns: 'repeat(3, 1fr)' }}>
          {adimlar(siparis.durum).map((a, i, hepsi) => (
            <li key={a.ad} className={a.simdi ? 'simdi' : i < hepsi.findIndex((x) => x.simdi) ? 'gecti' : ''}
              aria-current={a.simdi ? 'step' : undefined}>
              {a.ad}
            </li>
          ))}
        </ol>
      )}

      {/* Tahmini ücret (fiyatı hesaplanmış kalemlerin toplamı) */}
      <div className="tutar-karti">
        <span className="bilgi">Tahmini ücret</span>
        <strong>{siparis.tahminiUcret == null ? 'Ölçü girilince hesaplanır' : tl(siparis.tahminiUcret)}</strong>
      </div>

      {/* Bildirimler: başarı, hata ve uyarılar */}
      {mesaj && <p className="basari">{mesaj}</p>}
      {hata && <p className="hata">{hata}</p>}
      {uyarilar.map((u) => <p key={u} className="uyari">{u}</p>)}
      {isiBaskasiAldi && (
        <p className="uyari">Bu siparişin ölçüsünü {siparis.olcuyuAlanAdSoyad} aldı; değişiklikleri o ya da patron yapabilir.</p>
      )}

      {/* Durumu ilerletme düğmeleri (yazıları şu anki duruma göre değişir) ve iptal */}
      {iptalAcik && iptalEdebilir ? (
        <IptalFormu gonderiliyor={ilerletiliyor} vazgec={() => setIptalAcik(false)}
          iptalEt={(gerekce) => durumDegistir(() => siparisIptal(siparisId, gerekce))} />
      ) : (ilerletebilir || iptalEdebilir) && (
        <p className="dugmeler">
          {ilerletebilir && durum.ilerlet.map((d) => (
            <button key={d.yazi} type="button" disabled={ilerletiliyor}
              onClick={() => durumDegistir(() => durumIlerlet(siparisId, siparis.durum, d.teslimSekli))}>
              {ilerletiliyor ? 'Kaydediliyor…' : d.yazi}
            </button>
          ))}
          {iptalEdebilir && (
            <button type="button" className="ikincil" disabled={ilerletiliyor} onClick={() => setIptalAcik(true)}>
              Siparişi iptal et
            </button>
          )}
        </p>
      )}

      <h2>Kalemler</h2>
      <ul className="kalemler">
        {siparis.kalemler.map((k) => (
          <li key={k.id} className="kart kalem-karti">
            <div className="baslik-satiri">
              <div>
                <strong>{k.odaAdi}</strong>
                <small className="bilgi">
                  {' '}· {k.urunTuruAd}{k.storTuru && ` (${STOR_ADI[k.storTuru]})`} · {k.katalogKalemiAd}
                </small>
              </div>
              <strong>{k.satisFiyati == null ? '—' : tl(k.satisFiyati)}</strong>
            </div>

            {/* Kalemin ölçüleri tablo olarak; sütunlar ürün ailesine göre değişir */}
            {k.olculer.length === 0 ? (
              <small className="bilgi">Ölçü girilmedi.</small>
            ) : (
              <table className="olcu-tablosu">
                <thead>
                  <tr>
                    <th>Cam</th><th>En</th>{k.aile !== 'METRELIK' && <th>Boy</th>}
                    {k.aile === 'KUMASLI' && <th>Pile</th>}<th></th>
                  </tr>
                </thead>
                <tbody>
                  {k.olculer.map((o) => (
                    <tr key={o.id}>
                      <td>{o.camAciklamasi ?? '—'}</td>
                      <td>{cm(o.en)}</td>
                      {k.aile !== 'METRELIK' && <td>{cm(o.boy)}</td>}
                      {k.aile === 'KUMASLI' && <td>{sayiYaz(o.pileOrani)}</td>}
                      <td><span className={o.kesinOlcu ? 'rozet durum-gecerli' : 'rozet'}>{o.kesinOlcu ? 'Kesin' : 'Tahmini'}</span></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}

            {/* Kumaş metresi ve (yalnız patrona) maliyet ayrıntısı */}
            {maliyetSatiri(k) && <small className="bilgi">{maliyetSatiri(k)}</small>}

            {/* Ölçü formu açıksa form, değilse kalemin düğmeleri */}
            {olcuKalemi === k.id ? (
              <OlcuFormu kalem={k}
                vazgec={() => setOlcuKalemi(null)}
                kaydet={async (olculer) => {
                  const s = await olculeriKaydet(siparisId, k.id, olculer.map((o) => olcuIstegi(o, k.aile)))
                  setSiparis(s)
                  setOlcuKalemi(null)
                  setMesaj(`${k.odaAdi} ölçüleri kaydedildi.`)
                }} />
            ) : (
              (olcuGirebilir || kalemDegistirebilir) && (
                <div className="dugmeler">
                  {olcuGirebilir && (
                    <button type="button" className="ikincil" onClick={() => { setOlcuKalemi(k.id); setMesaj(null) }}>
                      {k.olculer.some((o) => o.kesinOlcu) ? 'Ölçüyü düzenle' : 'Evde ölçü gir'}
                    </button>
                  )}
                  {kalemDegistirebilir && siparis.kalemler.length > 1 && (
                    <button type="button" className="ikincil" onClick={() => sil(k)}>Kalemi sil</button>
                  )}
                </div>
              )
            )}
          </li>
        ))}
      </ul>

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
          <button type="button" className="ikincil" onClick={() => setKalemEkleniyor(true)}>+ Kalem ekle</button>
        )
      )}
    </section>
  )
}

/** Sipariş iptali: gerekçe zorunlu. Geri alınamadığı için ayrı bir onay adımıdır. */
function IptalFormu(p: { gonderiliyor: boolean; iptalEt: (gerekce: string) => void; vazgec: () => void }) {
  const [gerekce, setGerekce] = useState('')
  return (
    <form className="kart" onSubmit={(e) => { e.preventDefault(); p.iptalEt(gerekce.trim()) }}>
      <Alan etiket="İptal gerekçesi" name="gerekce" value={gerekce} maxLength={500} autoFocus
        onChange={(e) => setGerekce(e.target.value)} />
      <small className="bilgi">İptal edilen sipariş geri açılamaz.</small>
      <div className="dugmeler">
        <button type="submit" disabled={p.gonderiliyor || !gerekce.trim()}>
          {p.gonderiliyor ? 'Kaydediliyor…' : 'Siparişi iptal et'}
        </button>
        <button type="button" className="ikincil" onClick={p.vazgec}>Vazgeç</button>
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
    <form className="olcu-formu" onSubmit={gonder}>
      {/* enAzBir: evde ölçüde en az bir cam satırı kalmalı */}
      <OlcuSatirlari aile={kalem.aile} olculer={olculer} degistir={setOlculer} enAzBir />
      {hata && (
        <div className="hata">
          {hata}
          {ayrintilar.length > 0 && <ul>{ayrintilar.map((a) => <li key={a}>{a}</li>)}</ul>}
        </div>
      )}
      <div className="dugmeler">
        <button type="submit" disabled={gonderiliyor}>{gonderiliyor ? 'Kaydediliyor…' : 'Ölçüleri kaydet'}</button>
        <button type="button" className="ikincil" onClick={p.vazgec}>Vazgeç</button>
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
    <form className="kart genis-kart" onSubmit={gonder}>
      {secim ? (
        <KalemFormu secim={secim} deger={kalem} degistir={setKalem} baslik="Yeni kalem" />
      ) : (
        !hata && <p className="bilgi">Katalog yükleniyor…</p>
      )}
      {hata && (
        <div className="hata">
          {hata}
          {ayrintilar.length > 0 && <ul>{ayrintilar.map((a) => <li key={a}>{a}</li>)}</ul>}
        </div>
      )}
      <div className="dugmeler">
        <button type="submit" disabled={gonderiliyor || !secim}>{gonderiliyor ? 'Kaydediliyor…' : 'Kalemi ekle'}</button>
        <button type="button" className="ikincil" onClick={p.vazgec}>Vazgeç</button>
      </div>
    </form>
  )
}
