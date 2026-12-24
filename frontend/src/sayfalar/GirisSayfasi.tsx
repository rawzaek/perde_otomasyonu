import { useState, type FormEvent } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { hataMesaji } from '../api/istemci.ts'
import Alan from '../bilesenler/Alan.tsx'
import HataKutusu from '../bilesenler/HataKutusu.tsx'
import KumasDuvari from '../bilesenler/KumasDuvari.tsx'
import { useOturum } from '../oturum/baglam.ts'

// Giriş ekranı (POST /api/giris). Başarılı girişten sonra kullanıcı geldiği sayfaya döner.
export default function GirisSayfasi() {
  const { kullanici, girisYap } = useOturum()
  const yonlendir = useNavigate()
  // Korumalı bir sayfadan buraya gönderildiyse o sayfanın adresi; yoksa ana sayfa
  const geri = (useLocation().state as { geri?: string } | null)?.geri ?? '/'
  const [hata, setHata] = useState<string | null>(null)
  const [gonderiliyor, setGonderiliyor] = useState(false)

  // Zaten giriş yapılmışsa formu gösterme, doğrudan yönlendir
  if (kullanici) return <Navigate to={geri} replace />

  async function gonder(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    // Form alanlarını name özelliklerine göre oku (eposta, sifre)
    const form = new FormData(e.currentTarget)
    setGonderiliyor(true)
    setHata(null)
    try {
      // Token alınır, saklanır; ardından /api/ben ile ad ve dükkan bilgisi gelir
      await girisYap(String(form.get('eposta')).trim(), String(form.get('sifre')))
      yonlendir(geri, { replace: true })
    } catch (err) {
      setHata(hataMesaji(err, 'Sunucuya ulaşılamadı.'))
    } finally {
      setGonderiliyor(false)
    }
  }

  return (
    <KumasDuvari>
      <form className="form" onSubmit={gonder}>
        <h1>Giriş yap</h1>
        <Alan etiket="E-posta" name="eposta" type="email" autoComplete="email" required />
        <Alan etiket="Şifre" name="sifre" type="password" autoComplete="current-password" required />
        <HataKutusu mesaj={hata} />
        <button type="submit" className="dugme ana" disabled={gonderiliyor}>
          {gonderiliyor ? 'Giriş yapılıyor…' : 'Giriş yap'}
        </button>
        <p className="soluk">
          Hesabınız yok mu? <Link to="/kayit">Kaydolun</Link>
        </p>
      </form>
    </KumasDuvari>
  )
}
