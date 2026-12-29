import { Link } from 'react-router-dom'
import type { DikisIsi } from '../api/dikisTalebi.ts'
import { tl } from '../api/katalog.ts'

const tarih = (zaman: string) => new Date(zaman).toLocaleDateString('tr-TR', { day: 'numeric', month: 'long' })

/** Terzinin ana sayfasındaki kısa iş kartı. Basınca İşlerim sayfasında işin bulunduğu sekme açılır. */
export default function DikisIsiKarti({ is, yol }: { is: DikisIsi; yol: string }) {
  return (
    <Link to={yol} className="is-karti saha-karti">
      <header>
        <h3>{is.dukkanAd}</h3>
        {is.tadilat && <span className="rozet durum-montaj_bekliyor">Tadilat</span>}
      </header>
      <dl className="is-bilgileri">
        <div><dt>Müşteri</dt><dd>{is.musteriAd}</dd></div>
        <div><dt>Gönderildi</dt><dd>{tarih(is.gonderilmeZamani)}</dd></div>
        {!is.tadilat && <div><dt>Toplam kumaş</dt><dd>{is.kumasMetresi.toLocaleString('tr-TR')} m</dd></div>}
        {/* Fiyat eksikse ücret hesaplanamaz; hangi fiyatın eksik olduğu İşlerim sayfasında yazar */}
        <div><dt>Ücretiniz</dt><dd>{is.ucret == null ? 'Fiyat eksik' : tl(is.ucret)}</dd></div>
      </dl>
    </Link>
  )
}
