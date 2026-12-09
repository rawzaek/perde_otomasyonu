package com.java.perde.katalog.dto.response;

/** Korniş tipi. hazirMi true ise sistemin hazır tipidir (değiştirilemez). */
public record KornisTipiResponse(
        Long id,
        String kod,
        String ad,
        boolean hazirMi
) {
}
