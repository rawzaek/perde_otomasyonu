package com.java.perde.siparis.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * Bir kalemin evde alınan ölçüleri. Gönderilen liste kalemin bütün ölçüleridir:
 * eskileri silinir, bunlar kesin ölçü olarak kaydedilir (ilk giriş ve düzenleme aynı istekle yapılır).
 */
public record OlcuKaydetRequest(
        @NotEmpty(message = "En az bir ölçü girilmeli")
        List<@Valid OlcuIstegi> olculer
) {
}
