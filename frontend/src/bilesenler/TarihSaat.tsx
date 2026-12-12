import { useEffect, useState } from 'react'

// Takvimin başlık satırı; hafta pazartesiden başlar
const GUNLER = ['Pzt', 'Sal', 'Çar', 'Per', 'Cum', 'Cmt', 'Paz']

/** Bugünün günü, saat ve bu ayın küçük takvimi. Saat her 10 saniyede bir yenilenir. */
export default function TarihSaat() {
  // Şu anki zaman; aşağıdaki zamanlayıcıyla yenilenir
  const [simdi, setSimdi] = useState(() => new Date())

  useEffect(() => {
    // Dakika değişimini kaçırmamak için 10 saniyede bir yenile; bileşen kalkınca durdur
    const zamanlayici = window.setInterval(() => setSimdi(new Date()), 10_000)
    return () => window.clearInterval(zamanlayici)
  }, [])

  // Türkçe biçimlerde saat, gün adı, tarih ve ay adı
  const saat = simdi.toLocaleTimeString('tr-TR', { hour: '2-digit', minute: '2-digit' })
  const gunAdi = simdi.toLocaleDateString('tr-TR', { weekday: 'long' })
  const tarih = simdi.toLocaleDateString('tr-TR', { day: 'numeric', month: 'long', year: 'numeric' })
  const ayAdi = simdi.toLocaleDateString('tr-TR', { month: 'long', year: 'numeric' })

  // Takvim pazartesiden başlar; ayın ilk gününden önceki kutular boş kalır.
  const ilkGun = new Date(simdi.getFullYear(), simdi.getMonth(), 1)
  // getDay pazarı 0 sayar; pazartesiyi 0 yapmak için kaydırılır
  const bosluk = (ilkGun.getDay() + 6) % 7
  // Sonraki ayın 0. günü = bu ayın son günü, yani ayın gün sayısı
  const gunSayisi = new Date(simdi.getFullYear(), simdi.getMonth() + 1, 0).getDate()
  const bugun = simdi.getDate()

  return (
    <aside className="tarih-saat" aria-label="Tarih ve saat">
      <p className="gun-adi">{gunAdi}</p>
      <p className="saat">
        <time dateTime={simdi.toISOString()}>{saat}</time>
      </p>
      <p className="tarih">{tarih}</p>

      <table className="takvim">
        <caption>{ayAdi}</caption>
        <thead>
          <tr>{GUNLER.map((g) => <th key={g} scope="col">{g}</th>)}</tr>
        </thead>
        <tbody>
          {/* Her satır bir hafta; boşluk + gün sayısı kadar kutu 7'şerli satırlara bölünür */}
          {Array.from({ length: Math.ceil((bosluk + gunSayisi) / 7) }, (_, hafta) => (
            <tr key={hafta}>
              {Array.from({ length: 7 }, (_, i) => {
                // Bu kutunun ayın kaçıncı günü olduğu; ay dışındaysa boş kutu çizilir
                const gun = hafta * 7 + i - bosluk + 1
                if (gun < 1 || gun > gunSayisi) return <td key={i} />
                return (
                  <td key={i} className={gun === bugun ? 'bugun' : undefined}
                    aria-current={gun === bugun ? 'date' : undefined}>
                    {gun}
                  </td>
                )
              })}
            </tr>
          ))}
        </tbody>
      </table>
    </aside>
  )
}
