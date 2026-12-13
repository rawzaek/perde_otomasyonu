import { createContext, useContext } from 'react'
import type { Rol, Yetki } from '../api/uyelik.ts'

/**
 * Oturumdaki kullanıcı. Rol, dükkan ve yetkiler JWT'nin içinden okunur (sub, rol, dukkanId, yetkiler, exp);
 * arka uç da yetkiyi token'dan kontrol ettiği için ekran aynı listeye bakar.
 * Ad, e-posta ve dükkan adı token'da yok: girişte ve sayfa açılışında GET /api/ben'den alınıp saklanır.
 */
export type Kullanici = {
  id: number
  rol: Rol
  /** Terzide yok: terzi birden çok dükkana bağlı olabilir. */
  dukkanId: number | null
  /** Yalnız elemanda dolu; patron her şeyi yapabilir. */
  yetkiler: Yetki[]
  /** Token'ın bitiş zamanı (ms). */
  bitis: number
  eposta: string
  gorunenAd: string | null
  dukkanAd: string | null
}

// Bağlamın sayfalara verdiği değerler ve fonksiyonlar
export type OturumDegeri = {
  kullanici: Kullanici | null
  /** Giriş yapar; ek bilgiler (ad, dükkan adı) varsa saklanır. */
  girisYap: (eposta: string, sifre: string, ek?: { gorunenAd?: string; dukkanAd?: string }) => Promise<void>
  cikisYap: () => void
  /** Patron her zaman true; eleman token'daki yetkilere bakar. Liste verilirse biri yeter. */
  yetkiVar: (yetki: Yetki | Yetki[]) => boolean
}

// React bağlamı (context): oturum bilgisini bileşenlere prop geçirmeden ulaştırır
export const OturumBaglami = createContext<OturumDegeri | null>(null)

// Sayfalarda oturuma ulaşmanın kısa yolu: const { kullanici } = useOturum()
export function useOturum(): OturumDegeri {
  const deger = useContext(OturumBaglami)
  if (!deger) throw new Error('useOturum, OturumSaglayici içinde kullanılmalı.')
  return deger
}
