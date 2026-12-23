package com.java.perde.odeme.dto.request;

import com.java.perde.odeme.enums.OdemeTuru;
import com.java.perde.odeme.enums.OdemeYontemi;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Ödeme alma isteği. tur: KAPORA ya da ODEME (taksit kendi uç noktasından tahsil edilir). */
public record OdemeAlRequest(

        @NotNull(message = "Tutar boş olamaz")
        @Positive(message = "Tutar 0'dan büyük olmalı")
        @Digits(integer = 10, fraction = 2, message = "Tutarda en fazla 2 ondalık basamak olabilir")
        BigDecimal tutar,

        @NotNull(message = "Ödeme yöntemi boş olamaz")
        OdemeYontemi yontem,

        @NotNull(message = "Ödeme türü boş olamaz")
        OdemeTuru tur,

        @Size(max = 200, message = "Açıklama en fazla 200 karakter olabilir")
        String aciklama

) {
}
