package com.java.perde.uretim.dto.response;

import com.java.perde.uretim.enums.DikisTalebiDurumKodu;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Terzinin gördüğü dikiş işi. Müşterinin sadece adı vardır; soyadı, telefonu ve adresi bilerek yoktur.
 * ucret: iş alındıysa sabitlenen, alınmadıysa terzinin şu anki fiyatıyla hesaplanan tutar.
 * Terzi bu dükkana metre başı "Dikiş" fiyatı girmemişse birimFiyat ve ucret boştur (null), iş kabul edilemez.
 */
public record DikisIsiResponse(
        Long id,
        DikisTalebiDurumKodu durum,
        Long dukkanId,
        String dukkanAd,
        String musteriAd,
        BigDecimal kumasMetresi,
        BigDecimal birimFiyat,
        BigDecimal ucret,
        Instant gonderilmeZamani,
        Instant kabulZamani,
        Instant tamamlanmaZamani,
        List<DikilecekUrun> urunler
) {

    /** Dikilecek bir perde: hangi oda, hangi kumaş, camların ölçüleri. */
    public record DikilecekUrun(
            Long id,
            String odaAdi,
            String urunTuruAd,
            String kumasAd,
            BigDecimal kumasMetresi,
            List<DikisOlcusu> olculer
    ) {
    }

    public record DikisOlcusu(Long id, BigDecimal en, BigDecimal boy, BigDecimal pileOrani, String camAciklamasi) {
    }

}
