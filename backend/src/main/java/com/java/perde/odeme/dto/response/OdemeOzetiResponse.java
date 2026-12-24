package com.java.perde.odeme.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * Siparişin ödeme durumu. toplamBorc = siparisTutari + vadeFarki, kalan = toplamBorc - odenen.
 * Teyit bekleyen IBAN ödemeleri "odenen"e girmez, ayrı gösterilir. Ölçü girilmeden fiyat olmadığı için
 * siparisTutari ve ona bağlı tutarlar boş (null) olabilir. kalan eksi ise müşteri fazla ödemiştir (fiyat düşmüştür).
 */
public record OdemeOzetiResponse(
        Long siparisId,
        BigDecimal siparisTutari,
        BigDecimal vadeFarki,
        BigDecimal toplamBorc,
        BigDecimal odenen,
        BigDecimal teyitBekleyen,
        BigDecimal kalan,
        BigDecimal kaporaOrani,
        BigDecimal onerilenKapora,
        boolean taksitlendirilebilir, // Fiyat kesinleşti mi ve plan yapılmaya uygun mu
        String iban,
        String ibanSahibi,
        List<OdemeResponse> odemeler,
        TaksitPlaniResponse taksitPlani // Plan yoksa null
) {
}
