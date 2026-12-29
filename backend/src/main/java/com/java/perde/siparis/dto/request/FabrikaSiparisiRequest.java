package com.java.perde.siparis.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

/** Fabrikaya sipariş verildi (true) ya da işaret geri alındı (false) denen kalemler. */
public record FabrikaSiparisiRequest(
        @NotEmpty(message = "En az bir ürün seçilmeli")
        Set<@NotNull(message = "Ürün boş olamaz") Long> kalemIdler,

        @NotNull(message = "Sipariş verildi mi belirtilmeli")
        Boolean verildi
) {
}
