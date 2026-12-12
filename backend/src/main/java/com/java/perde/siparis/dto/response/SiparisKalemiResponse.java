package com.java.perde.siparis.dto.response;

import com.java.perde.katalog.enums.StorTuru;
import com.java.perde.katalog.enums.UrunAilesi;

import java.math.BigDecimal;
import java.util.List;

/**
 * Siparişin bir kalemi. alisFiyati, iscilikUcreti ve karTutari sadece patrona gösterilir;
 * eleman için boş (null) döner (karar notları: eleman alış fiyatını ve kârı göremez).
 */
public record SiparisKalemiResponse(
        Long id,
        Long urunTuruId,
        String urunTuruAd,
        UrunAilesi aile,
        Long katalogKalemiId,
        String katalogKalemiAd,
        String odaAdi,
        StorTuru storTuru,
        BigDecimal kumasMetresi,
        BigDecimal alisFiyati,
        BigDecimal iscilikUcreti,
        BigDecimal karTutari,
        BigDecimal satisFiyati,
        List<OlcuResponse> olculer // Ölçü girilmediyse boş liste
) {
}
