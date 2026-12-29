package com.java.perde.uyelik.dto.response;

import java.util.List;

/**
 * Kaydedilen müşteri. gorunenAd listelerde ve siparişte gösterilmek içindir (örn. "Doktor Ayşe");
 * ad, soyad ve meslek ayrıca verilir. gorunenAd veritabanında tutulmaz, her cevapta üretilir.
 */
public record MusteriResponse(
        Long id,
        String ad,
        String soyad,
        String telefon,
        String meslek,
        String gorunenAd,
        Long dukkanId,
        List<AdresResponse> adresler,
        boolean telegramBagli // Müşteri Telegram'ını bağladı mı (sohbet kimliğinin kendisi dışarı verilmez)
) {
}
