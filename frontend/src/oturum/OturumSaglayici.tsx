import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { OTURUM_DUSTU, tokenOku, tokenYaz } from '../api/istemci.ts'
import { ben, giris, type BenResponse, type Yetki } from '../api/uyelik.ts'
import { OturumBaglami, type Kullanici } from './baglam.ts'
import { tokenCoz } from './token.ts'

// Token'da olmayan bilgilerin (ad, e-posta, dükkan adı) tarayıcıda saklandığı anahtar
const EK_ANAHTARI = 'perde.kullanici-ek'

// Token'da olmayan ve /api/ben'den gelen ek bilgiler
type EkBilgi = { eposta: string; gorunenAd: string | null; dukkanAd: string | null }

// Saklanan ek bilgileri okur; yoksa null
function ekOku(): EkBilgi | null {
  const ham = localStorage.getItem(EK_ANAHTARI)
  return ham ? (JSON.parse(ham) as EkBilgi) : null
}

/** Kayıtlı token'dan kullanıcıyı kurar; token yoksa ya da süresi dolmuşsa null döner. */
function kullaniciKur(token: string | null): Kullanici | null {
  if (!token) return null
  const icerik = tokenCoz(token)
  // exp saniye cinsinden; Date.now milisaniye. Süresi dolmuş token geçersiz sayılır.
  if (!icerik || icerik.exp * 1000 <= Date.now()) return null
  const ek = ekOku()
  return {
    id: Number(icerik.sub),
    rol: icerik.rol,
    dukkanId: icerik.dukkanId ?? null,
    yetkiler: icerik.yetkiler ?? [],
    bitis: icerik.exp * 1000,
    eposta: ek?.eposta ?? '',
    gorunenAd: ek?.gorunenAd ?? null,
    dukkanAd: ek?.dukkanAd ?? null,
  }
}

// Oturumu bütün uygulamaya sağlayan bileşen: kullanıcı, giriş, çıkış ve yetki kontrolü
export default function OturumSaglayici({ children }: { children: ReactNode }) {
  // Sayfa açılırken saklanan token'dan kullanıcı kurulur; geçersizse token silinir
  const [kullanici, setKullanici] = useState<Kullanici | null>(() => {
    const k = kullaniciKur(tokenOku())
    if (!k) tokenYaz(null)
    return k
  })

  // Ad ve dükkan adını GET /api/ben'den alıp saklar (token'da yoklar).
  const benUygula = useCallback((b: BenResponse) => {
    const yeni: EkBilgi = { eposta: b.eposta, gorunenAd: `${b.ad} ${b.soyad}`.trim(), dukkanAd: b.dukkanAd }
    localStorage.setItem(EK_ANAHTARI, JSON.stringify(yeni))
    setKullanici((k) => (k ? { ...k, ...yeni } : k))
  }, [])

  // Sayfa açılırken oturum varsa bilgileri bir kez tazele. Hata olursa eldeki bilgiyle devam edilir
  // (401 ise istemci zaten oturumu kapatır).
  const acikOturum = kullanici !== null
  useEffect(() => {
    if (acikOturum) ben().then(benUygula).catch(() => {})
  }, [acikOturum, benUygula])

  // Çıkış: token silinir, kullanıcı boşaltılır (KorumaliAlan giriş sayfasına yönlendirir)
  const cikisYap = useCallback(() => {
    tokenYaz(null)
    setKullanici(null)
  }, [])

  // Arka uç 401 dönerse (token geçersiz) çıkış yap.
  useEffect(() => {
    window.addEventListener(OTURUM_DUSTU, cikisYap)
    return () => window.removeEventListener(OTURUM_DUSTU, cikisYap)
  }, [cikisYap])

  // Token süresi dolduğunda (24 saat) kendiliğinden çıkış yap.
  useEffect(() => {
    if (!kullanici) return
    const kalan = kullanici.bitis - Date.now()
    // setTimeout en fazla ~24,8 gün bekleyebildiği için süre sınırlanır
    const zamanlayici = window.setTimeout(cikisYap, Math.min(kalan, 2_147_000_000))
    return () => window.clearTimeout(zamanlayici)
  }, [kullanici, cikisYap])

  // Giriş: POST /api/giris ile token alınır ve saklanır; kullanıcı token'dan kurulur
  const girisYap = useCallback(
    async (eposta: string, sifre: string, ek?: { gorunenAd?: string; dukkanAd?: string }) => {
      const yanit = await giris(eposta, sifre)
      const onceki = ekOku()
      // Aynı kişi yeniden giriş yapıyorsa önceden bilinen adı ve dükkan adını koru.
      const ayniKisi = onceki?.eposta === eposta
      const yeni: EkBilgi = {
        eposta,
        gorunenAd: ek?.gorunenAd ?? (ayniKisi ? onceki.gorunenAd : null),
        dukkanAd: ek?.dukkanAd ?? (ayniKisi ? onceki.dukkanAd : null),
      }
      localStorage.setItem(EK_ANAHTARI, JSON.stringify(yeni))
      tokenYaz(yanit.token)
      // Ad ve dükkan adı, oturum açılınca yukarıdaki etkiyle /api/ben'den gelir.
      setKullanici(kullaniciKur(yanit.token))
    },
    [],
  )

  // Patron her şeyi yapabilir; eleman için verilen yetkilerden biri token'da olmalı
  const yetkiVar = useCallback(
    (yetki: Yetki | Yetki[]) =>
      kullanici?.rol === 'PATRON' ||
      (Array.isArray(yetki) ? yetki : [yetki]).some((y) => kullanici?.yetkiler.includes(y) ?? false),
    [kullanici],
  )

  // Bağlam değeri yalnız içerik değişince yenilenir; gereksiz yeniden çizimi önler
  const deger = useMemo(
    () => ({ kullanici, girisYap, cikisYap, yetkiVar }),
    [kullanici, girisYap, cikisYap, yetkiVar],
  )

  return <OturumBaglami value={deger}>{children}</OturumBaglami>
}
