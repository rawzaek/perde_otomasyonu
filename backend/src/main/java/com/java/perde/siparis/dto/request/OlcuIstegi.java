package com.java.perde.siparis.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Sipariş oluştururken bir camın tahmini ölçüsü (santimetre).
 * Boy korniş için gerekmez; pile oranı sadece kumaşlı üründe gerekir. Eksikse fiyat hesabı 400 verir.
 * Kanat sayısı, korniş tipi gibi ayrıntılar ölçü girişinde (Sprint 6) alınacak.
 */
public record OlcuIstegi(
        @NotNull(message = "En boş olamaz")
        @Positive(message = "En sıfırdan büyük olmalı")
        @Digits(integer = 6, fraction = 2, message = "En en fazla 6 basamak ve 2 ondalık içerebilir")
        BigDecimal en,

        @Positive(message = "Boy sıfırdan büyük olmalı")
        @Digits(integer = 6, fraction = 2, message = "Boy en fazla 6 basamak ve 2 ondalık içerebilir")
        BigDecimal boy,

        @Positive(message = "Pile oranı sıfırdan büyük olmalı")
        @Digits(integer = 2, fraction = 2, message = "Pile oranı en fazla 2 basamak ve 2 ondalık içerebilir")
        BigDecimal pileOrani,

        @Size(max = 200, message = "Cam açıklaması en fazla 200 karakter olabilir")
        String camAciklamasi
) {
}
