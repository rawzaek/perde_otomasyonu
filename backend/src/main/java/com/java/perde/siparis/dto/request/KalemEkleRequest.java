package com.java.perde.siparis.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * Var olan siparişe kalem ekleme isteği (ör. evde yeni oda ya da ürün çıktı).
 * Kalemler sipariş oluşturmadaki biçimdedir; ölçü verilirse tahmini sayılır.
 */
public record KalemEkleRequest(
        @NotEmpty(message = "En az bir kalem girilmeli")
        List<@Valid SiparisKalemiIstegi> kalemler
) {
}
