import { Link } from 'react-router-dom'
import type { useMusteriSecimi } from './useMusteriSecimi.ts'

/** Müşteri seçimi: arama, müşteri ve adres. Seçimi useMusteriSecimi tutar. */
export default function MusteriSecimi({ secim: s }: { secim: ReturnType<typeof useMusteriSecimi> }) {
  return (
    <fieldset className="siparis-bolumu">
      <legend>Müşteri</legend>
      <div className="iki-sutun">
        <div className="alan">
          <label>
            Müşteri ara
            <input type="search" value={s.arama} placeholder="Ad ya da soyad"
              onChange={(e) => s.setArama(e.target.value)} />
          </label>
        </div>
        <div className="alan">
          <label>
            Müşteri
            <select required value={s.musteriId} onChange={(e) => s.musteriSec(e.target.value)}>
              <option value="">Seçin</option>
              {s.musteriler.map((m) => (
                <option key={m.id} value={m.id}>{m.gorunenAd}, {m.telefon}</option>
              ))}
            </select>
          </label>
          <small className="soluk">
            Listede yoksa önce <Link to="/musteri?yeni=1">müşteriyi kaydedin</Link>.
          </small>
        </div>
      </div>
      {s.musteri && (
        <div className="alan">
          <label>
            Adres
            <select required value={s.seciliAdres} onChange={(e) => s.setAdresId(e.target.value)}>
              <option value="">Seçin</option>
              {s.musteri.adresler.map((a) => (
                <option key={a.id} value={a.id}>
                  {a.baslik ? `${a.baslik}: ` : ''}{a.mahalle ? `${a.mahalle}, ` : ''}{a.ilce}/{a.il}
                </option>
              ))}
            </select>
          </label>
        </div>
      )}
    </fieldset>
  )
}
