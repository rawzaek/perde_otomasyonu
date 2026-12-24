import { useEffect, useState } from 'react'
import { siparisGetir, type SiparisOzetResponse } from '../api/siparis.ts'
import { ornekAdi } from './kumasGorunumu.ts'

// Sipariş listesi ucu kumaş adlarını göndermez; adlar her siparişin ayrıntısından okunur.
// Gereksiz istek atmamak için okunan adlar burada tutulur ve bir defada yalnız ilk siparişler yüklenir.

// Kumaşı yüklenecek en fazla sipariş sayısı (daha aşağıdaki satırlar sade parçayla çizilir)
const EN_FAZLA_SIPARIS = 40
// Aynı anda atılan en fazla istek sayısı
const AYNI_ANDA = 4

// Siparişteki bir kumaş/model: ekranda yazan adı ve örneğinin çizileceği ad
export type SiparisKumasi = { ad: string; ornek: string }

// Daha önce okunan kumaşlar (sipariş anahtarı → kumaşlar)
const okunanlar = new Map<string, SiparisKumasi[]>()

// Kalem sayısı ya da ücret değişince anahtar da değişir, kumaşlar yeniden okunur
const anahtar = (s: SiparisOzetResponse) => `${s.id}/${s.kalemSayisi}/${s.tahminiUcret ?? '-'}`

/** Verilen siparişlerin kumaş/model adlarını yükler; geldikçe ekran kendiliğinden yenilenir. */
export function useSiparisKumaslari(siparisler: SiparisOzetResponse[] | null) {
  // Yalnız "yeni kumaş geldi, yeniden çiz" demek için; kumaşların kendisi yukarıdaki haritadadır
  const [, yenidenCiz] = useState(0)

  useEffect(() => {
    let birakildi = false
    const sira = (siparisler ?? []).slice(0, EN_FAZLA_SIPARIS).filter((s) => !okunanlar.has(anahtar(s)))

    // Sıradan bir sipariş alır, kumaşlarını okur, sıra bitene kadar sürdürür
    async function isle() {
      for (let s = sira.shift(); s && !birakildi; s = sira.shift()) {
        try {
          const ayrinti = await siparisGetir(s.id)
          // Aynı kumaş birden çok odada kullanılsa da bir kez gösterilir
          const kumaslar = new Map<string, SiparisKumasi>()
          for (const k of ayrinti.kalemler) {
            kumaslar.set(k.katalogKalemiAd, { ad: k.katalogKalemiAd, ornek: ornekAdi(k.katalogKalemiAd, k.urunTuruAd) })
          }
          okunanlar.set(anahtar(s), [...kumaslar.values()])
          if (!birakildi) yenidenCiz((n) => n + 1)
        } catch {
          // Kumaş örneği yalnız süstür: okunamazsa satır sade parçayla çizilir, hata gösterilmez
        }
      }
    }
    for (let i = 0; i < AYNI_ANDA; i++) void isle()

    // Sayfadan çıkılınca ya da liste değişince kalan istekler atılmaz
    return () => { birakildi = true }
  }, [siparisler])

  // Siparişin kumaşları; henüz okunmadıysa undefined
  return (s: SiparisOzetResponse) => okunanlar.get(anahtar(s))
}
