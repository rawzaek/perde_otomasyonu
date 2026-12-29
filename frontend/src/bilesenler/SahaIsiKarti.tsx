import { Link } from 'react-router-dom'
import { randevuYazisi } from '../api/sahaIsi.ts'
import type { SiparisOzetResponse } from '../api/siparis.ts'
import { DurumRozeti } from './SiparisDurumu.tsx'

/** Elemanın gideceği bir ölçü ya da montaj. Her bilgi kendi başlığının altında durur; karta basınca sipariş açılır. */
export default function SahaIsiKarti({ siparis }: { siparis: SiparisOzetResponse }) {
  const randevu = siparis.sahaIsi?.randevuZamani
  return (
    <Link to={`/siparisler/${siparis.id}`} className="is-karti saha-karti">
      <header>
        <h3>{siparis.musteriAdSoyad}</h3>
        <DurumRozeti durum={siparis.durum} />
      </header>
      <dl className="is-bilgileri">
        <div><dt>Randevu</dt><dd>{randevu ? randevuYazisi(randevu) : 'Belli değil'}</dd></div>
        <div><dt>Sipariş no</dt><dd>{siparis.id}</dd></div>
        <div><dt>{siparis.tadilat ? 'Tadilat' : 'Ürün'}</dt><dd>{siparis.kalemSayisi} {siparis.tadilat ? 'perde' : 'kalem'}</dd></div>
      </dl>
    </Link>
  )
}
