package com.java.perde.ortak.exception;

/**
 * Giriş bilgisi yanlışsa fırlatılır; 401 döner.
 * Mesaj sabittir: e-posta mı şifre mi yanlış olduğu söylenmez.
 */
public class GecersizGirisException extends RuntimeException {

    public GecersizGirisException() {
        super("Hatalı giriş");
    }

}
