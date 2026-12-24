import { useState, type FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { ApiHatasi, hataMesaji } from '../api/istemci.ts'
import { terziDukkanaBaglan, type DukkanaBaglanmaResponse } from '../api/uyelik.ts'
import Alan from '../bilesenler/Alan.tsx'
import HataKutusu from '../bilesenler/HataKutusu.tsx'

/**
 * Terzi, patronun verdiği terzi koduyla bir dükkana bağlanır (POST /api/terzi/dukkan-ekle).
 * Burada yalnız yeni eklenenler gösterilir; bağlı dükkanların tümü "Fiyat listem" ekranındadır.
 */
export default function DukkanEkleSayfasi() {
  const [eklenenler, setEklenenler] = useState<DukkanaBaglanmaResponse[]>([])
  const [hata, setHata] = useState<string | null>(null)
  const [alanHatasi, setAlanHatasi] = useState<string | undefined>()
  const [gonderiliyor, setGonderiliyor] = useState(false)

  async function gonder(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    // Form, await'ten sonra sıfırlanacağı için önceden bir değişkene alınır
    const formEl = e.currentTarget
    // Kodlar büyük harfle üretilir; küçük yazılsa da eşleşsin diye büyütülür
    const kod = String(new FormData(formEl).get('kod') ?? '').trim().toUpperCase()
    setGonderiliyor(true)
    setHata(null)
    setAlanHatasi(undefined)
    try {
      const dukkan = await terziDukkanaBaglan(kod)
      // Yeni bağlanılan dükkan listenin en üstüne eklenir
      setEklenenler((l) => [dukkan, ...l])
      formEl.reset()
    } catch (err) {
      setHata(hataMesaji(err, 'Dükkana bağlanılamadı.'))
      // Arka uç kod alanı için ayrı bir hata döndüyse kutunun altında göster
      if (err instanceof ApiHatasi) setAlanHatasi(err.alanlar.kod)
    } finally {
      setGonderiliyor(false)
    }
  }

  return (
    <section>
      <div className="sayfa-basligi">
        <div>
          <h1>Dükkan ekle</h1>
          <p>Birlikte çalışacağınız dükkanın patronundan aldığınız terzi kodunu yazın.</p>
        </div>
      </div>
      <form className="form-kutusu dar" onSubmit={gonder}>
        <Alan etiket="Terzi kodu" name="kod" autoCapitalize="characters" maxLength={20} className="kod-girdisi"
          placeholder="ör. K7MPX2QA" required hata={alanHatasi} />
        <HataKutusu mesaj={hata} />
        <div className="dugmeler">
          <button type="submit" className="dugme ana" disabled={gonderiliyor}>
            {gonderiliyor ? 'Bağlanılıyor…' : 'Dükkana bağlan'}
          </button>
        </div>
      </form>
      {/* Bu oturumda bağlanılan dükkanlar */}
      {eklenenler.map((d) => (
        <p key={d.dukkanId} className="bildirim basari" role="status">
          {d.dukkanAd} dükkanına bağlandınız.
          <Link to="/fiyat-listem" className="dugme kucuk">Fiyat listemi aç</Link>
        </p>
      ))}
    </section>
  )
}
