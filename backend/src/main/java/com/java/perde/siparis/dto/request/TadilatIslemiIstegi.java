package com.java.perde.siparis.dto.request;

import com.java.perde.siparis.enums.TadilatIslemTuru;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/** Seçilen bir tadilat işlemi. yeniOlcu (cm) sadece en ve boy kısaltmada girilir. */
public record TadilatIslemiIstegi(
        @NotNull(message = "İşlem seçilmelidir")
        TadilatIslemTuru tur,

        @NotNull(message = "Adet boş olamaz")
        @Min(value = 1, message = "Adet en az 1 olmalı")
        @Max(value = 1000, message = "Adet en fazla 1000 olabilir")
        Integer adet,

        @Positive(message = "Yeni ölçü sıfırdan büyük olmalı")
        @Digits(integer = 6, fraction = 2, message = "Yeni ölçü en fazla 6 basamak ve 2 ondalık içerebilir")
        BigDecimal yeniOlcu
) {
}
