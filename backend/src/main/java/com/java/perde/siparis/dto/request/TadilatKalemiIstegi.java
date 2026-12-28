package com.java.perde.siparis.dto.request;

import com.java.perde.siparis.enums.TadilatPerdeTuru;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Tadilat yapılacak bir perde ve seçilen işlemler. */
public record TadilatKalemiIstegi(
        @NotNull(message = "Perde türü seçilmelidir")
        TadilatPerdeTuru perdeTuru,

        @NotBlank(message = "Oda adı boş olamaz")
        @Size(max = 100, message = "Oda adı en fazla 100 karakter olabilir")
        String odaAdi,

        @Size(max = 200, message = "Açıklama en fazla 200 karakter olabilir")
        String aciklama,

        @NotEmpty(message = "En az bir işlem seçilmelidir")
        List<@NotNull(message = "İşlem boş olamaz") @Valid TadilatIslemiIstegi> islemler
) {
}
