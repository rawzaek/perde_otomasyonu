const GUN_BICIMI: Intl.DateTimeFormatOptions = { day: 'numeric', month: 'long', year: 'numeric', weekday: 'long' }

// Günün ekranda görünen adı: Bugün, Dün ya da "27 Aralık 2026 Pazar"
function gunAdi(gun: Date): string {
  const dun = new Date()
  dun.setDate(dun.getDate() - 1)
  if (gun.toDateString() === new Date().toDateString()) return 'Bugün'
  if (gun.toDateString() === dun.toDateString()) return 'Dün'
  return gun.toLocaleDateString('tr-TR', GUN_BICIMI)
}

/** Zamana göre sıralı kayıtları günlere böler; her gün kendi başlığıyla gösterilir. */
export function gunlereAyir<T extends { zaman: string }>(kayitlar: T[]): { gun: string; kayitlar: T[] }[] {
  const gunler: { gun: string; kayitlar: T[] }[] = []
  for (const kayit of kayitlar) {
    const gun = gunAdi(new Date(kayit.zaman))
    const son = gunler.at(-1)
    if (son?.gun === gun) son.kayitlar.push(kayit)
    else gunler.push({ gun, kayitlar: [kayit] })
  }
  return gunler
}

/** Saat ve dakika (ör. 14:32). */
export const saat = (zaman: string) =>
  new Date(zaman).toLocaleTimeString('tr-TR', { hour: '2-digit', minute: '2-digit' })
