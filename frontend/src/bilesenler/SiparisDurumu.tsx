import { bittiMi, durumBilgisi, type SiparisDurumKodu } from '../api/siparis.ts'
import Simge from './Simge.tsx'
import { siparisAdimlari } from './siparisAdimlari.ts'
import { gecenGun, UZUN_BEKLEME_GUNU } from './siparisSuresi.ts'

// Sipariş durumunu gösteren ortak parçalar. Her durumun rengi index.css'teki .durum-* sınıflarındadır;
// aynı durum bütün ekranlarda ve temalarda aynı renkte görünür.

/** Durumun adı, kendi renginde bir etiket içinde. */
export function DurumRozeti({ durum }: { durum: SiparisDurumKodu }) {
  return <span className={`rozet durum-${durum.toLowerCase()}`}>{durumBilgisi(durum).ad}</span>
}

/** Etiket ve yanında altı adımlık çizgi; siparişin yolun neresinde olduğu bir bakışta görülür. İptalde çizgi yoktur. */
export function DurumIlerlemesi({ durum }: { durum: SiparisDurumKodu }) {
  const { adlar, sira } = siparisAdimlari(durum)
  return (
    <span className={`durum-ilerlemesi durum-${durum.toLowerCase()}`}>
      <DurumRozeti durum={durum} />
      {sira >= 0 && (
        <span className="adim-cizgisi" aria-hidden="true">
          {adlar.map((ad, i) => <span key={ad} className={i <= sira ? 'dolu' : undefined} />)}
        </span>
      )}
    </span>
  )
}

/** Siparişin kaç gündür açık olduğu; teslim ya da iptal edildiyse açıldığı tarih. */
export function BeklemeSuresi({ durum, olusturulmaZamani }: { durum: SiparisDurumKodu; olusturulmaZamani: string }) {
  if (bittiMi(durum)) {
    return (
      <span className="bekleme">
        {new Date(olusturulmaZamani).toLocaleDateString('tr-TR', { day: 'numeric', month: 'short', year: 'numeric' })}
      </span>
    )
  }
  const gun = gecenGun(olusturulmaZamani)
  return (
    <span className={gun >= UZUN_BEKLEME_GUNU ? 'bekleme uzun' : 'bekleme'}>
      <Simge ad="saat" />
      {gun === 0 ? 'Bugün' : `${gun} gün`}
    </span>
  )
}
