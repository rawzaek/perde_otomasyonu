import Simge from './Simge.tsx'

/** Hata mesajı ve varsa arka uçtan gelen alan hatalarının listesi. Mesaj yoksa hiçbir şey çizmez. */
export default function HataKutusu({ mesaj, ayrintilar = [] }: { mesaj: string | null; ayrintilar?: string[] }) {
  if (!mesaj) return null
  return (
    // role="alert": hata çıkınca ekran okuyucu hemen okur
    <div className="bildirim hata" role="alert">
      <Simge ad="uyari" />
      <div>
        {mesaj}
        {ayrintilar.length > 0 && <ul>{ayrintilar.map((a) => <li key={a}>{a}</li>)}</ul>}
      </div>
    </div>
  )
}
