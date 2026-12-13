import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { SIPARIS_GOREN_YETKILER, siparisListele, type SiparisDurumKodu } from '../api/siparis.ts'
import { ROL_ADI, YETKILER } from '../api/uyelik.ts'
import TarihSaat from '../bilesenler/TarihSaat.tsx'
import { useOturum } from '../oturum/baglam.ts'

// Aktif siparişlerin aşamaları, sırasıyla (arka uçtaki SiparisDurumKodu; teslim edilenler sayılmaz).
// Üretim aşamaları arka uca eklenince buraya yeni kutucuk olarak gelir.
const ASAMALAR: { kod: SiparisDurumKodu; ad: string }[] = [
  { kod: 'TALEP_ALINDI', ad: 'Talep alındı' },
  { kod: 'OLCU_BEKLIYOR', ad: 'Ölçü bekliyor' },
  { kod: 'ONAY_BEKLIYOR', ad: 'Onay bekliyor' },
]

// Her durumdaki sipariş sayısı (durum kodu → sayı)
type Sayilar = Partial<Record<SiparisDurumKodu, number>>

// Ana sayfa: karşılama, kısayol, aktif sipariş sayıları, rol bilgisi ve sağda tarih-saat
export default function AnaSayfa() {
  const { kullanici, yetkiVar } = useOturum()
  const [ozet, setOzet] = useState<Sayilar | null>(null)

  // Hangi bölümlerin görüneceği rol ve yetkiye göre belirlenir
  const siparisGorur = kullanici?.rol !== 'TERZI' && yetkiVar(SIPARIS_GOREN_YETKILER)
  const musteriEkler = kullanici?.rol !== 'TERZI' && yetkiVar('SIPARIS_OLUSTURMA')

  useEffect(() => {
    // Ayrı bir özet ucu yok: aktif siparişler listelenip duruma göre sayılır.
    if (!siparisGorur) return
    siparisListele()
      .then((l) => {
        const sayilar: Sayilar = {}
        // Her siparişi kendi durumunun sayacına ekle
        for (const s of l) sayilar[s.durum] = (sayilar[s.durum] ?? 0) + 1
        setOzet(sayilar)
      })
      .catch(() => setOzet(null))
  }, [siparisGorur])

  if (!kullanici) return null

  return (
    <div className="ana-sayfa">
      <section className="ana-akis">
        <h1>Merhaba{kullanici.gorunenAd ? `, ${kullanici.gorunenAd}` : ''}</h1>
        <p className="bilgi">
          {ROL_ADI[kullanici.rol]}
          {kullanici.dukkanAd && `, ${kullanici.dukkanAd}`}
        </p>

        {/* Tek kısayol: yeni müşteri ekleme */}
        {musteriEkler && (
          <p className="hizli-islem">
            <Link to="/musteri" className="dugme-baglanti">Yeni müşteri ekle</Link>
          </p>
        )}

        {/* Aktif siparişler: her kutucuk o durumdaki siparişlere süzülmüş listeye gider */}
        {siparisGorur && (
          <>
            <h2>Aktif siparişler</h2>
            <nav className="asamalar" aria-label="Aşamalarına göre aktif siparişler">
              {ASAMALAR.map((a) => (
                <Link key={a.kod} to={`/siparisler?durum=${a.kod}`} className="asama">
                  <span className="asama-sayi">{ozet ? (ozet[a.kod] ?? 0) : '–'}</span>
                  <span className="asama-ad">{a.ad}</span>
                </Link>
              ))}
            </nav>
          </>
        )}

        {/* Eleman kendi yetkilerini görür */}
        {kullanici.rol === 'ELEMAN' && (
          <>
            <h2>Yetkileriniz</h2>
            {kullanici.yetkiler.length === 0 ? (
              <p className="bilgi">Size henüz yetki verilmemiş.</p>
            ) : (
              <ul className="liste">
                {YETKILER.filter((y) => kullanici.yetkiler.includes(y.kod)).map((y) => (
                  <li key={y.kod}>{y.ad}</li>
                ))}
              </ul>
            )}
            <p className="uyari">
              Patron yetkilerinizi değiştirirse yenileri çıkış yapıp yeniden girince görünür.
            </p>
          </>
        )}

        {/* Terziye dükkan ekleme yönlendirmesi */}
        {kullanici.rol === 'TERZI' && (
          <p>
            Bir dükkanla çalışmak için patronun verdiği terzi kodunu{' '}
            <Link to="/dukkan-ekle">Dükkan ekle</Link> ekranına girin.
          </p>
        )}
      </section>

      {/* Sağda gün, saat ve küçük takvim (telefonda üstte tek satır) */}
      <TarihSaat />
    </div>
  )
}
