# Perde Otomasyonu — Frontend

Ravza'nın `perde_otomasyonu` backend'ine (paket `com.java.perde`) birebir uyumlu React ön yüzü.
Telefonda ve bilgisayarda çalışan mobil uyumlu web uygulaması + PWA (ana ekrana eklenebilir).

Teknoloji: React 19, TypeScript, Vite, React Router, vite-plugin-pwa.

## Çalıştırma

1. Backend'i başlat (IntelliJ ya da `mvnw spring-boot:run`). Gereken ortam değişkenleri:
   `DB_USERNAME`, `DB_PASSWORD`, `JWT_ANAHTAR` (en az 32 karakter). Veritabanı: `perdeci_db` (localhost:5432).
   Backend 8080 portunda açılmalı.
2. Bu klasörde:
   ```
   npm install
   npm run dev
   ```
3. Tarayıcıda http://localhost:5173 aç.

Telefondan denemek için: `npm run dev -- --host`, sonra telefondan bilgisayarın IP'si ile `http://<ip>:5173`.

Ön yüz istekleri kendi adresine (`/api/...`) atar, Vite bunları `localhost:8080`'e yönlendirir
(`vite.config.ts` → `server.proxy`). Backend'de artık CORS ayarı da var (`cors.izinli-adresler`), ama proxy
kullanıldığı için gerekmez.

## Ekranlar ve kullandıkları uçlar

| Ekran | Kim görür | Uç |
|---|---|---|
| Giriş | herkes | `POST /api/giris` |
| Kayıt: dükkan aç / davet koduyla katıl / terzi | herkes | `POST /api/kayit/dukkan`, `/katil`, `/terzi` (ardından otomatik giriş) |
| Ana sayfa (sipariş kartelası, aşamalar, en uzun bekleyenler, son açılanlar; elemanda sıradaki işi; terzide yeni ve üzerindeki işler, dükkanları ve eksik fiyatları) | giriş yapan | `GET /api/ben`, `GET /api/siparisler`, `GET /api/terzi/fiyat-listeleri`, `GET /api/terzi/dikis-isleri` |
| Siparişler (renkli durum süzgeçleri, müşteri ve sipariş no araması) | patron ve sipariş üzerinde iş yapabilen eleman (`SIPARIS_GOREN_YETKILER`) | `GET /api/siparisler?durum=&musteri=` |
| Yeni sipariş (müşteri + adres + kalemler, isteğe bağlı tahmini ölçü) | patron, `SIPARIS_OLUSTURMA` yetkili eleman | `GET /api/musteri`, `GET /api/katalog/secim`, `POST /api/siparisler` |
| Yeni tadilat (müşterinin perdesine yapılacak işlemler; sipariş onay aşamasından başlar) | patron, `SIPARIS_OLUSTURMA` yetkili eleman | `GET /api/siparisler/tadilat/secenekler`, `POST /api/siparisler/tadilat` |
| Sipariş detayı (evde ölçü, kalem ekle/sil, durum ilerlet, iptal, dikişi terzilere gönderme) | siparişleri gören | `GET /api/siparisler/{id}`, `PUT .../kalemler/{kalemId}/olculer`, `POST`/`DELETE .../kalemler`, `PUT .../durum/ilerlet`, `PUT .../durum/iptal`, `GET`/`POST`/`DELETE .../dikis-talebi` (gönderme ve geri çekme yalnız patron) |
| Sipariş detayında ölçüye ve montaja gidiş (randevu, kim gidiyor; listede de yazar) | gören: siparişleri gören; randevu patron ve `RANDEVU_OLUSTURMA`; "Ben gidiyorum" `IS_USTLENME` ve o işin yetkisi; kişi seçme patron | `PUT`/`DELETE /api/siparisler/{id}/saha-isleri/{OLCU\|MONTAJ}/randevu`, `PUT .../ustlen`, `PUT`/`DELETE .../giden` |
| İşlerim (elemana verilen ölçü ve montajlar, randevu sırasıyla; boşta olan işler yalnız `IS_USTLENME` yetkisiyle) | `OLCU_GIRME_DUZENLEME` ya da `TESLIM_VE_MONTAJ` yetkili eleman | `GET /api/siparisler` |
| Fabrika listesi (hazırlanan siparişlerin ürünleri tedarikçiye göre; sipariş verildi, geri al; iptal edilen siparişi fabrikaya bildirme) | patron, `FABRIKA_SIPARISI` yetkili eleman | `GET /api/fabrika-listesi?verilenler=`, `PUT /api/fabrika-listesi`, `GET`/`PUT /api/fabrika-listesi/iptaller` |
| Kumaş, stor/jaluzi ve korniş fotoğrafı (katalogda ekleme/silme, sipariş formunda görme) | ekleme ve silme patron; görme ayrıca `SIPARIS_OLUSTURMA` ya da `OLCU_GIRME_DUZENLEME` yetkili eleman | `PUT`/`DELETE`/`GET /api/katalog/{kumaslar\|stor-jaluzi-modelleri\|kornis-modelleri}/{id}/gorsel` |
| Katalog (8 sekme) | patron | `/api/katalog/tedarikciler`, `urun-turleri`, `kumaslar`, `kornis-modelleri`, `stor-jaluzi-modelleri`, `kornis-tipleri`, `dahili-fiyatlar`, `kar-kurallari/{urunTuruId}` |
| Davet kodu | patron | `POST /api/davet` |
| Müşteriler (çok adresli kayıt + liste/arama, "Sipariş aç") | patron, `SIPARIS_OLUSTURMA` yetkili eleman | `POST /api/musteri`, `GET /api/musteri?ad=` |
| Bildirim zili ve bildirimler (yalnız kendi bildirimleri, günlere ayrılmış; okundu yapma) | giriş yapan | `GET /api/bildirimler?oncekiId=`, `GET .../okunmamis-sayisi`, `PUT .../{id}/okundu`, `PUT .../okundu` |
| Sistem hareketleri (dükkanda kim ne yaptı) | patron | `GET /api/sistem-hareketleri?oncekiId=` |
| Telegram bağlama (müşteriye tek kullanımlık bağlantı; bot açılmadıysa yalnız bilgi gösterir) | patron, `SIPARIS_OLUSTURMA` yetkili eleman | `GET`/`POST`/`DELETE /api/musteri/{id}/telegram` |
| Çalışanlar (elemanların yetkilerini değiştirme, girişini kapatma/açma) | patron | `GET /api/dukkan/elemanlar`, `PUT .../{id}/yetkiler`, `PUT .../{id}/giris-izni` |
| Terziler (bağlı terziler ve bu dükkana verdikleri fiyatlar, yalnız görme) | patron | `GET /api/dukkan/terziler` |
| İşlerim (yeni dikiş ve tadilat işleri, dikilenler, bitenler; kabul et, dikiş bitti) | terzi | `GET /api/terzi/dikis-isleri`, `PUT .../{id}/kabul`, `PUT .../{id}/tamamla` |
| Fiyat listem (ana liste ve dükkanlara özel listeler; iş ekle/düzenle/sil, ana listeden kopyala) | terzi | `GET /api/terzi/fiyat-listeleri`, `POST`/`PUT`/`DELETE /api/terzi/fiyat-kalemleri`, `POST /api/terzi/dukkanlar/{id}/fiyat-listesi/kopyala` |
| Dükkan ekle | terzi | `POST /api/terzi/dukkan-ekle` |

Menü ve sayfa erişimi backend'deki `@PreAuthorize` kurallarıyla aynıdır; asıl kontrolü yine backend yapar.

## Backend'e göre verilen kararlar

- **Rol ve yetkiler token'dan, ad ve dükkan adı `/api/ben`'den.** Ön yüz JWT'nin içindeki
  `sub`, `rol`, `dukkanId`, `yetkiler`, `exp` alanlarını çözer (imza doğrulamaz, yalnız ekran için);
  backend de yetkiyi token'dan kontrol ettiği için menü aynı listeye bakar. Ad, e-posta ve dükkan adı
  girişte ve sayfa açılışında `GET /api/ben`'den alınır.
- **Sipariş kuralları backend'deki State sınıflarıyla aynı:** kalem yalnız Talep alındı / Ölçü bekliyor
  durumunda eklenip silinir, son kalem silinemez, müşteri fiyatı onaylayınca ölçü kilitlenir. İlk kesin ölçüyü
  giren "işi alan" olur; sonra ölçü ve kalemi yalnız o ve patron değiştirir. Ölçüye kimin gideceği belliyse
  ölçüyü yalnız o kişi ve patron girer. "Ölçüye gönder" için
  `SIPARIS_OLUSTURMA`, "Müşteri onayına gönder" için `OLCU_GIRME_DUZENLEME` (bütün kalemlerin ölçüsü girilmiş
  olmalı), "Müşteri fiyatı onayladı" için `MUSTERI_FIYAT_ONAYI`, "Hazır" için `URUN_DURUMU_GUNCELLEME` (burada
  montaj ya da dükkandan teslim seçilir), teslim için `TESLIM_VE_MONTAJ`, iptal için `SIPARIS_IPTAL` ve bir gerekçe
  gerekir. Elemana teslim ya da iptal edilmiş siparişler görünmez.
- **Fiyat:** alış, işçilik ve kâr yalnız patrona gelir ve yalnız ona gösterilir. Kumaşlı kalemin fiyatı için
  dahili fiyatlarda adı tam "Dikiş" olan bir satır gerekir; kâr kuralı yoksa fiyat maliyetten hesaplanır
  (patron uyarı görür). Stor/jaluzi aynı ürün ailesinde: "Mekanizma" seçimi Jaluzi ise stor türü gönderilmez.
- **Kumaş örnekleri:** sipariş listesi ucu kumaş adlarını göndermediği için adlar her siparişin ayrıntısından
  okunur (`useSiparisKumaslari`: en çok 40 sipariş, aynı anda 4 istek, okunan tekrar istenmez).
- **Kayıt token döndürmez**, bu yüzden kayıttan hemen sonra aynı e-posta/şifreyle giriş yapılır.
- **Hata biçimi** `{ zaman, durum, mesaj, alanHatalari }`. Alan hataları ilgili kutunun altında,
  müşteri adreslerinde `adresler[0].il` gibi adlarla gösterilir. 401 gelince oturum kapanır.
- **Yetki değişikliği:** yetkiler giriş anında token'a yazılır. Patron bir elemanın yetkisini
  değiştirirse eleman çıkış yapıp yeniden girene kadar (en fazla 24 saat) eski yetkilerle görünür.
- **Patron tek dükkana bağlı:** token'da tek `dukkanId` olduğu için dükkan seçici yok.

## Backend'de olmayan, bu yüzden ekranı da olmayanlar

- Davet kodlarını listeleme/iptal (yalnız bu oturumda üretilenler gösterilir)
- Terzinin bağlı olduğu dükkanların listesi
- Tedarikçi, ürün türü ve korniş tipi güncelleme; hiçbir kayıtta silme
- Sipariş iptali, üretim aşamaları, ödeme, finans modülleri

Bu uçlar backend'e eklendikçe `src/api/` altındaki dosyalara bir satır, `src/sayfalar/` altına bir ekran eklemek yeterli.

## Klasör düzeni

```
src/api/          istemci.ts (fetch + token + hata), uyelik.ts, katalog.ts, siparis.ts — DTO tipleri ve uç çağrıları
src/oturum/       JWT çözme, oturum bağlamı
src/bilesenler/   Yerlesim (menü sütunu + içerik), KorumaliAlan (rol/yetki), KayitYoneticisi (liste + form),
                  SiparisFormlari + siparisTaslak (kalem ve ölçü formları),
                  KumasOrnegi + kumasGorunumu (kumaş örneği, kumaşın adından çizilir),
                  SiparisDurumu (durum etiketi, adım çizgisi, bekleme süresi)
src/tema/         renk temaları ve tema seçici (renkler index.css'te)
src/sayfalar/     ekranlar
```
