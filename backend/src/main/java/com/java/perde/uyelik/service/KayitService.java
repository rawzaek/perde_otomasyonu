package com.java.perde.uyelik.service;

import com.java.perde.uyelik.dto.request.DukkanOlusturRequest;
import com.java.perde.uyelik.dto.response.PatronResponse;

/** Kayıt işlemlerinin iş mantığı arayüzü. */
public interface KayitService {

    // Yeni dükkan ve ilk patronunu oluşturur. E-posta kayıtlıysa IsKuraliException fırlatır.
    PatronResponse dukkanOlustur(DukkanOlusturRequest istek);

}
