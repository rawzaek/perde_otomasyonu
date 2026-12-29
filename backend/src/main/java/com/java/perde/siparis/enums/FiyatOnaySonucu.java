package com.java.perde.siparis.enums;

/** Müşterinin fiyat cevabı işlenince ne olduğu. */
public enum FiyatOnaySonucu {
    ONAYLANDI,       // Sipariş Hazırlanıyor'a geçti
    REDDEDILDI,      // Sipariş olduğu yerde kaldı, dükkana haber verildi
    FIYAT_DEGISTI,   // Müşteri eski bir fiyata cevap verdi, cevap sayılmadı
    ONAY_BEKLEMIYOR  // Sipariş zaten onaylanmış, ilerlemiş ya da iptal edilmiş
}
