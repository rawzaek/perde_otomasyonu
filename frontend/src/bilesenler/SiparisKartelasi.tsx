import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { tl } from '../api/katalog.ts'
import type { SiparisOzetResponse } from '../api/siparis.ts'
import KumasOrnegi from './KumasOrnegi.tsx'
import Simge from './Simge.tsx'
import { DurumRozeti } from './SiparisDurumu.tsx'
import { gecenGun } from './siparisSuresi.ts'
import type { SiparisKumasi } from './useSiparisKumaslari.ts'

// Bir parçada üst üste gösterilen en fazla kumaş sayısı
const EN_FAZLA_KUMAS = 4

/**
 * Aktif siparişler, kumaş kartelası gibi yan yana. Her parça siparişin kendi kumaşlarını gösterir;
 * birine basınca o parça genişler ve siparişin künyesi açılır. Sığmazsa yana kaydırılır.
 */
export default function SiparisKartelasi(p: {
  siparisler: SiparisOzetResponse[]
  kumaslar: (s: SiparisOzetResponse) => SiparisKumasi[] | undefined
}) {
  // Kullanıcının seçtiği sipariş; seçim yoksa en eski sipariş açık durur
  const [secilenId, setSecilenId] = useState<number | null>(null)
  const acikId = p.siparisler.some((s) => s.id === secilenId) ? secilenId : p.siparisler[0]?.id

  // Açılan künye; seçimden sonra klavye odağı buraya taşınır (basılan düğme ekrandan kalktığı için)
  const kunye = useRef<HTMLDivElement>(null)
  useEffect(() => {
    if (secilenId !== null) kunye.current?.focus({ preventScroll: true })
  }, [secilenId])

  return (
    <div className="kartela" role="group" aria-label="Aktif siparişler, en eskiden yeniye">
      <div className="kartela-kapagi">
        <span><strong>{p.siparisler.length}</strong>aktif sipariş</span>
        <span>Eskiden yeniye. Bir kumaşa dokunun.</span>
      </div>
      {p.siparisler.map((s) => {
        const acik = s.id === acikId
        const kumaslar = p.kumaslar(s) ?? []
        const gun = gecenGun(s.olusturulmaZamani)
        return (
          <div key={s.id} className={acik ? 'kartela-parcasi acik' : 'kartela-parcasi'}>
            <span className="parca-kumaslari" aria-hidden="true">
              {kumaslar.length > 0
                ? kumaslar.slice(0, EN_FAZLA_KUMAS).map((k) => <KumasOrnegi key={k.ad} ad={k.ornek} />)
                : <span className="kumas-bekliyor tirtikli" />}
            </span>
            {acik ? (
              <div className="kunye" ref={kunye} tabIndex={-1}>
                <strong className="kunye-adi">{s.musteriAdSoyad}</strong>
                <DurumRozeti durum={s.durum} />
                <p>{gun === 0 ? 'Bugün açıldı' : `${gun} gündür açık`}</p>
                <p className="kunye-kumaslari">{kumaslar.map((k) => k.ad).join(', ')}</p>
                <p className="kunye-tutari">{s.tahminiUcret == null ? 'Fiyat yok' : tl(s.tahminiUcret)}</p>
                <Link to={`/siparisler/${s.id}`} className="dugme">Siparişi aç<Simge ad="sagOk" /></Link>
              </div>
            ) : (
              // Düğme bütün parçayı kaplar; üzerinde yalnız müşterinin adı dikey yazar
              <button type="button" className="parca-dugmesi" aria-label={`${s.musteriAdSoyad} siparişini göster`}
                onClick={() => setSecilenId(s.id)}>
                <span>{s.musteriAdSoyad}</span>
              </button>
            )}
          </div>
        )
      })}
    </div>
  )
}
