package com.java.perde.odeme.dto.response;

/** IBAN teyit ekranındaki bir satır: hangi müşteriden ne kadar para beklendiği. */
public record TeyitBekleyenResponse(
        OdemeResponse odeme,
        String musteriAdSoyad,
        String musteriTelefon
) {
}
