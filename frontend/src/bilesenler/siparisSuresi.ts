// Siparişin ne kadar süredir açık olduğunu hesaplayan yardımcılar.

// Bu kadar gün ve üzeri açık kalan siparişin gün sayısı kalın yazılır
export const UZUN_BEKLEME_GUNU = 7

/** Siparişin açıldığı günden bugüne geçen takvim günü sayısı (bugün açıldıysa 0). */
export function gecenGun(olusturulmaZamani: string): number {
  // Saatler sıfırlanır: dün akşam açılan sipariş bu sabah "1 gün" sayılır
  const acilis = new Date(olusturulmaZamani).setHours(0, 0, 0, 0)
  const bugun = new Date().setHours(0, 0, 0, 0)
  // Yaz saati geçişlerinde gün 23 ya da 25 saat olabildiği için yuvarlanır
  return Math.max(0, Math.round((bugun - acilis) / 86_400_000))
}
