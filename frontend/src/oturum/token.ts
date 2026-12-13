import type { Rol, Yetki } from '../api/uyelik.ts'

/** JWT'nin içerik kısmı (TokenUretici'nin yazdığı alanlar). */
export type TokenIcerigi = {
  sub: string
  rol: Rol
  dukkanId?: number
  yetkiler?: Yetki[]
  exp: number
  iat: number
}

/**
 * Token'ın ortadaki (payload) kısmını çözer. İmza burada DOĞRULANMAZ; bu yalnız
 * ekranda neyin gösterileceğine karar vermek içindir. Asıl kontrolü arka uç yapar.
 */
export function tokenCoz(token: string): TokenIcerigi | null {
  try {
    // JWT üç parçadır: başlık.içerik.imza; ortadaki parça içeriktir
    const parca = token.split('.')[1]
    // JWT'deki base64url biçimini normal base64'e çevir ve eksik '=' dolgusunu ekle
    const base64 = parca.replace(/-/g, '+').replace(/_/g, '/')
    const dolgulu = base64 + '='.repeat((4 - (base64.length % 4)) % 4)
    // Türkçe karakterler bozulmasın diye baytlar UTF-8 olarak çözülür
    const bayt = Uint8Array.from(atob(dolgulu), (c) => c.charCodeAt(0))
    return JSON.parse(new TextDecoder().decode(bayt)) as TokenIcerigi
  // Token bozuksa null: oturum yok sayılır
  } catch {
    return null
  }
}
