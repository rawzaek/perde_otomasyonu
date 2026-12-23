// Seçilen fotoğrafı yüklemeden önce tarayıcıda küçültür: hem hızlı yüklenir hem veritabanı şişmez.
// Sınırlar arka uçtaki KatalogGorseliServiceImpl ile aynıdır.

// Uzun kenarın en fazla piksel sayısı
const BUYUK_KENAR = 1200
const KUCUK_KENAR = 400
// JPEG kalitesi (0-1); 0,85'te kumaşın dokusu belirgin kalır
const KALITE = 0.85

/** Yüklenmeye hazır fotoğraf: yakından bakmak için büyük, listeler için küçük hâli. */
export type HazirGorsel = { buyuk: Blob; kucuk: Blob }

/** Kullanıcıya gösterilecek fotoğraf hatası. */
export class GorselHatasi extends Error {}

/** Seçilen dosyadan iki boy JPEG üretir. Dosya açılamazsa GorselHatasi verir. */
export async function gorselKucult(dosya: File): Promise<HazirGorsel> {
  let resim: ImageBitmap
  try {
    // from-image: telefonda yan çekilen fotoğraf doğru yönde açılır
    resim = await createImageBitmap(dosya, { imageOrientation: 'from-image' })
  } catch {
    throw new GorselHatasi('Bu dosya açılamadı. JPG ya da PNG bir fotoğraf seçin.')
  }
  try {
    return { buyuk: await jpegYap(resim, BUYUK_KENAR), kucuk: await jpegYap(resim, KUCUK_KENAR) }
  } finally {
    resim.close()
  }
}

// Resmi, uzun kenarı verilen sınırı geçmeyecek şekilde yeniden çizer (küçük resim büyütülmez)
async function jpegYap(resim: ImageBitmap, enFazlaKenar: number): Promise<Blob> {
  const oran = Math.min(1, enFazlaKenar / Math.max(resim.width, resim.height))
  const tuval = document.createElement('canvas')
  tuval.width = Math.max(1, Math.round(resim.width * oran))
  tuval.height = Math.max(1, Math.round(resim.height * oran))
  const kalem = tuval.getContext('2d')
  if (!kalem) throw new GorselHatasi('Fotoğraf hazırlanamadı.')
  // JPEG saydamlık tutmaz; saydam PNG'nin arkası siyah değil beyaz olsun
  kalem.fillStyle = '#fff'
  kalem.fillRect(0, 0, tuval.width, tuval.height)
  kalem.imageSmoothingQuality = 'high'
  kalem.drawImage(resim, 0, 0, tuval.width, tuval.height)
  const dosya = await new Promise<Blob | null>((bitti) => tuval.toBlob(bitti, 'image/jpeg', KALITE))
  if (!dosya) throw new GorselHatasi('Fotoğraf hazırlanamadı.')
  return dosya
}
