package com.java.perde.odeme.dto.response;

import com.java.perde.odeme.enums.OdemeDurumu;
import com.java.perde.odeme.enums.OdemeTuru;
import com.java.perde.odeme.enums.OdemeYontemi;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/** Bir ödeme kaydı. taksitNo sadece taksit tahsilatında doludur. */
public record OdemeResponse(
        Long id,
        Long siparisId,
        BigDecimal tutar,
        OdemeYontemi yontem,
        OdemeTuru tur,
        OdemeDurumu durum,
        Integer taksitNo,
        String alanAdSoyad,
        LocalDate tahsilTarihi,
        String aciklama,
        Instant olusturulmaZamani
) {
}
