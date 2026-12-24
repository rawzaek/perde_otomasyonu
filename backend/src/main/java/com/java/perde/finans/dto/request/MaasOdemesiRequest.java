package com.java.perde.finans.dto.request;

import com.java.perde.finans.enums.MaasOdemeTuru;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/** Maaş ya da avans ödemesi. donem: hangi ayın maaşından düşeceği (ör. "2026-12"). */
public record MaasOdemesiRequest(

        @NotNull(message = "Ödeme türü boş olamaz")
        MaasOdemeTuru tur,

        @NotNull(message = "Tutar boş olamaz")
        @Positive(message = "Tutar 0'dan büyük olmalı")
        @Digits(integer = 10, fraction = 2, message = "Tutarda en fazla 2 ondalık basamak olabilir")
        BigDecimal tutar,

        @NotNull(message = "Dönem boş olamaz")
        YearMonth donem,

        @NotNull(message = "Ödeme tarihi boş olamaz")
        LocalDate odemeTarihi,

        @Size(max = 200, message = "Açıklama en fazla 200 karakter olabilir")
        String aciklama

) {
}
