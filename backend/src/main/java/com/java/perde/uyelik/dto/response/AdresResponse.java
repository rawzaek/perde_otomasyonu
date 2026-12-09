package com.java.perde.uyelik.dto.response;

/** Kaydedilen adres. */
public record AdresResponse(
        Long id,
        String baslik,
        String il,
        String ilce,
        String mahalle,
        String acikAdres
) {
}
