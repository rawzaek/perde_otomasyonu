package com.java.perde.katalog.dto.response;

/** Kaydedilen tedarikçi. */
public record TedarikciResponse(
        Long id,
        String ad,
        String telefon
) {
}
