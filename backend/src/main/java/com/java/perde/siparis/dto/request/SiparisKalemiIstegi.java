package com.java.perde.siparis.dto.request;

import com.java.perde.katalog.enums.StorTuru;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Siparişte seçilen bir ürün ve hangi odalara gideceği.
 * odalar: siparişi alan kişinin yazdığı oda adları. Aynı ürün birden fazla odaya seçilebilir;
 * sunucu her oda için ayrı bir kalem açar (her odanın ölçüsü evde kendi kalemine girilir).
 * katalogKalemiId, ürün türünün ailesine göre okunur: KUMASLI -> kumaş, MEKANIZMALI -> stor/jaluzi modeli,
 * METRELIK -> korniş modeli. storTuru sadece storda doldurulur (NORMAL ya da ZEBRA); jaluzide boş bırakılır.
 * olculer isteğe bağlıdır (dükkanda ölçü olmayabilir). Sadece tek oda seçildiğinde girilebilir.
 */
public record SiparisKalemiIstegi(
        @NotNull(message = "Ürün türü seçilmelidir")
        Long urunTuruId,

        @NotNull(message = "Katalog kalemi (kumaş/model) seçilmelidir")
        Long katalogKalemiId,

        @NotEmpty(message = "En az bir oda seçilmelidir")
        List<@NotBlank(message = "Oda adı boş olamaz")
             @Size(max = 100, message = "Oda adı en fazla 100 karakter olabilir") String> odalar,

        StorTuru storTuru,

        List<@Valid OlcuIstegi> olculer // Boş olabilir; @Valid: listedeki her ölçünün kuralları da kontrol edilir
) {
}
