package com.java.perde.uyelik.service;

import com.java.perde.uyelik.dto.request.GirisRequest;
import com.java.perde.uyelik.dto.response.GirisResponse;

/** Giriş işleminin iş mantığı arayüzü. */
public interface GirisService {

    // Bilgiler doğruysa token döner; yanlışsa GecersizGirisException fırlatır.
    GirisResponse girisYap(GirisRequest istek);

}
