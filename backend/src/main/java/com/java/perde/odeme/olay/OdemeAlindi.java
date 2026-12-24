package com.java.perde.odeme.olay;

import com.java.perde.odeme.enums.OdemeYontemi;

import java.math.BigDecimal;

/**
 * Ödeme kesinleşince yayınlanır: nakit ve kartta hemen, IBAN'da patron teyit edince.
 * Bildirim modülü @TransactionalEventListener ile dinleyebilir; ödeme modülü dinleyeni bilmez ve beklemez.
 */
public record OdemeAlindi(
        Long dukkanId,
        Long siparisId,
        Long odemeId,
        BigDecimal tutar,
        OdemeYontemi yontem
) {
}
