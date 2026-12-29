package com.java.perde.uretim.dto.response;

import com.java.perde.uretim.enums.DikisTalebiDurumKodu;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Terzinin gördüğü dikiş işi. Müşterinin sadece adı vardır; soyadı, telefonu ve adresi bilerek yoktur.
 * ucret: iş alındıysa sabitlenen, alınmadıysa terzinin şu anki fiyatıyla hesaplanan tutar.
 * tadilat true ise yeni dikiş değil, müşterinin perdesinde değişikliktir; ürünlerin islemler alanı doludur.
 * eksikFiyatlar: terzinin bu dükkana fiyat girmediği işler (ör. "Dikiş"). Boş değilse ucret boştur, iş kabul edilemez.
 */
public record DikisIsiResponse(
        Long id,
        DikisTalebiDurumKodu durum,
        boolean tadilat,
        Long dukkanId,
        String dukkanAd,
        String musteriAd,
        BigDecimal kumasMetresi,
        BigDecimal birimFiyat, // Metre başı dikiş; tadilatta boş
        BigDecimal ucret,
        List<String> eksikFiyatlar,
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
            String kumasAd, // Tadilatta perdenin türü
            BigDecimal kumasMetresi,
            List<DikisOlcusu> olculer,
            String aciklama,
            List<TadilatIsi> islemler // Sadece tadilatta dolu
    ) {
    }

    /** Kısaltmada yeniOlcu (cm) dolu; adet: parça ya da düğme sayısı. */
    public record TadilatIsi(Long id, String ad, int adet, BigDecimal yeniOlcu) {
    }

    public record DikisOlcusu(Long id, BigDecimal en, BigDecimal boy, BigDecimal pileOrani, String camAciklamasi) {
    }

}
