package com.java.perde.finans.dto.request;

import com.java.perde.finans.enums.GiderKategorisi;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Gider ekleme ve güncelleme isteği. */
public record GiderRequest(

        @NotNull(message = "Kategori boş olamaz")
        GiderKategorisi kategori,

        @NotNull(message = "Tutar boş olamaz")
        @Positive(message = "Tutar 0'dan büyük olmalı")
        @Digits(integer = 10, fraction = 2, message = "Tutarda en fazla 2 ondalık basamak olabilir")
        BigDecimal tutar,

        @NotNull(message = "Tarih boş olamaz")
        LocalDate tarih,

        @Size(max = 200, message = "Açıklama en fazla 200 karakter olabilir")
        String aciklama

) {
}
