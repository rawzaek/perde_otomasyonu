package com.java.perde.uretim.dto.response;

import com.java.perde.uretim.enums.DikisTalebiDurumKodu;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Dükkanın gördüğü dikiş talebi. ucret sadece patrona, iş kabul edildikten sonra dolu gelir. */
public record DikisTalebiResponse(
        Long id,
        Long siparisId,
        DikisTalebiDurumKodu durum,
        List<String> terziler, // Gönderildiği terzilerin adları
        String kabulEdenAdSoyad,
        BigDecimal kumasMetresi,
        BigDecimal ucret,
        Instant gonderilmeZamani,
        Instant kabulZamani,
        Instant tamamlanmaZamani
) {
}
