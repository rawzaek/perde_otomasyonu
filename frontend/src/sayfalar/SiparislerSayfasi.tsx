import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { hataMesaji } from '../api/istemci.ts'
import { tl } from '../api/katalog.ts'
import { bittiMi, DURUMLAR, durumBilgisi, siparisListele, type SiparisDurumKodu, type SiparisOzetResponse } from '../api/siparis.ts'
import { useOturum } from '../oturum/baglam.ts'

// Tarihi kısa Türkçe biçimde yazar (ör. 12 Ara 2026)
const tarih = (iso: string) =>
  new Date(iso).toLocaleDateString('tr-TR', { day: 'numeric', month: 'short', year: 'numeric' })

/**
 * Dükkanın siparişleri (GET /api/siparisler), en yeni üstte. Durum süzgeci adreste (?durum=...) durur;
 * ana sayfadaki kutucuklar buraya bağlanır. Teslim ve iptal edilenleri yalnız patron görebilir.
 */
export default function SiparislerSayfasi() {
  const { kullanici, yetkiVar } = useOturum()
  const [parametreler, setParametreler] = useSearchParams()
  // Seçili durum adresten okunur; boşsa 'Aktif' (teslim ya da iptal edilmemiş hepsi)
  const durum = (parametreler.get('durum') ?? '') as SiparisDurumKodu | ''
  const [arama, setArama] = useState('')
  // Gelen siparişler; ilk yüklemede null
  const [siparisler, setSiparisler] = useState<SiparisOzetResponse[] | null>(null)
  const [hata, setHata] = useState<string | null>(null)
  const patron = kullanici?.rol === 'PATRON'
  // Elemana teslim ya da iptal edilmiş siparişler hiç gösterilmez.
  const gorunenDurumlar = patron ? DURUMLAR : DURUMLAR.filter((d) => !bittiMi(d.kod))

  // Durum ya da arama değişince liste kısa bir beklemeyle yeniden yüklenir
  useEffect(() => {
    const z = window.setTimeout(() => {
      siparisListele({ durum: durum || undefined, musteri: arama })
        .then((l) => { setSiparisler(l); setHata(null) })
        .catch((e) => setHata(hataMesaji(e, 'Siparişler yüklenemedi.')))
    }, 250)
    return () => window.clearTimeout(z)
  }, [durum, arama])

  // Sekme seçilince adresteki ?durum= değeri değişir (geri tuşu geçmişini doldurmadan)
  const durumSec = (d: SiparisDurumKodu | '') => setParametreler(d ? { durum: d } : {}, { replace: true })

  return (
    <section>
      {/* bitisik: düğme sayfanın sağ kenarına itilmez, başlığın hemen yanında durur */}
      <div className="baslik-satiri bitisik">
        <h1>Siparişler</h1>
        {/* Yeni sipariş düğmesi yalnız sipariş oluşturabilene görünür */}
        {yetkiVar('SIPARIS_OLUSTURMA') && (
          <Link to="/siparisler/yeni" className="dugme-baglanti">+ Yeni sipariş</Link>
        )}
      </div>

      {/* Durum sekmeleri */}
      <div className="sekmeler" role="tablist" aria-label="Duruma göre">
        <button type="button" role="tab" aria-selected={durum === ''}
          className={durum === '' ? 'sekme secili' : 'sekme'} onClick={() => durumSec('')}>
          Aktif
        </button>
        {gorunenDurumlar.map((d) => (
          <button key={d.kod} type="button" role="tab" aria-selected={durum === d.kod}
            className={durum === d.kod ? 'sekme secili' : 'sekme'} onClick={() => durumSec(d.kod)}>
            {d.ad}
          </button>
        ))}
      </div>

      <div className="alan arama-alani">
        <input type="search" value={arama} placeholder="Müşteri adıyla ara" aria-label="Müşteri adıyla ara"
          onChange={(e) => setArama(e.target.value)} />
      </div>

      {hata && <p className="hata">{hata}</p>}
      {siparisler === null ? (
        !hata && <p className="bilgi">Yükleniyor…</p>
      ) : siparisler.length === 0 ? (
        <p className="bilgi">Bu süzgece uyan sipariş yok.</p>
      ) : (
        <ul className="liste">
          {siparisler.map((s) => (
            <li key={s.id}>
              {/* Satırın tamamı siparişin ayrıntısına gider */}
              <Link to={`/siparisler/${s.id}`} className="satir-baglanti">
                <div>
                  <strong>{s.musteriAdSoyad}</strong>
                  <small>
                    No {s.id} · {tarih(s.olusturulmaZamani)} · {s.kalemSayisi} kalem
                    {s.tahminiUcret != null && ` · ${tl(s.tahminiUcret)}`}
                  </small>
                </div>
                <span className={`rozet durum-${s.durum.toLowerCase()}`}>{durumBilgisi(s.durum).ad}</span>
              </Link>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
