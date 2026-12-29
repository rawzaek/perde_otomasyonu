package com.java.perde.uyelik.enums;

/**
 * Elemana verilebilecek yetkiler (karar notları, bölüm 3). Her yetki tek tek verilir.
 * Veritabanına isim olarak yazılır; yeni yetki eklenebilir, ama mevcut bir yetkinin adı değiştirilmemelidir.
 */
public enum Yetki {
    SIPARIS_OLUSTURMA,              // Tadilat dahil; tahmini ücret ve önerilen fiyatı görme dahil
    SIPARIS_GORUNTULEME,            // Liste ve durumlar; ürün kapsamına göre
    MUSTERI_FIYAT_ONAYI,            // Müşterinin fiyat onayını kaydetme
    TAKSIT_SECENEGI_UYGULAMA,       // Patronun tanımladığı taksit seçeneğini uygulama
    ODEME_ALMA,                     // Kapora vb.
    TAKSIT_TAHSILATI,               // Taksit no, tutar, kalan borç
    OLCU_GIRME_DUZENLEME,           // Evde kapora alma dahil
    RANDEVU_OLUSTURMA,              // Ölçüye ve montaja ne zaman gidileceği
    IS_USTLENME,                    // "Ben gidiyorum"; işine göre ölçü ya da montaj yetkisi de gerekir
    URUN_DURUMU_GUNCELLEME,         // Kargo geldi, atölyede hazırlanıyor/hazır
    TESLIM_VE_MONTAJ,               // Teslim etme / montajı tamamlama
    FABRIKA_SIPARISI,               // Fabrika listesini görme ve fabrikaya sipariş verme
    SIPARIS_IPTAL                   // Gerekçe zorunlu, iade kuralları otomatik
}
