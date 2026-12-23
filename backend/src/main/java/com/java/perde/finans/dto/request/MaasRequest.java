package com.java.perde.finans.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.YearMonth;

/** Elemanın maaşını belirleme isteği. baslangicAyi: maaşın geçerli olacağı ilk ay (ör. "2026-12"). */
public record MaasRequest(

        @NotNull(message = "Maaş boş olamaz")
        @Positive(message = "Maaş 0'dan büyük olmalı")
        @Digits(integer = 10, fraction = 2, message = "Maaşta en fazla 2 ondalık basamak olabilir")
        BigDecimal tutar,

        @NotNull(message = "Başlangıç ayı boş olamaz")
        YearMonth baslangicAyi

) {
}
