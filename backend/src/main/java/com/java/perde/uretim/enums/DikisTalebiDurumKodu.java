package com.java.perde.uretim.enums;

/** Dikiş talebinin veritabanına yazılan durumu. Her birinin kuralları uretim.durum paketindeki sınıfındadır. */
public enum DikisTalebiDurumKodu {
    BEKLIYOR,      // Terzilere gönderildi, henüz kabul eden yok
    KABUL_EDILDI,  // Bir terzi aldı, dikiyor
    TAMAMLANDI,    // Terzide hazır
    IPTAL_EDILDI   // Patron geri çekti ya da sipariş iptal edildi
}
