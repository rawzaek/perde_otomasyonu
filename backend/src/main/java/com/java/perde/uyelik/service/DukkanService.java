package com.java.perde.uyelik.service;

import com.java.perde.uyelik.dto.request.DukkanAyarlariRequest;
import com.java.perde.uyelik.dto.response.DukkanAyarlariResponse;

/** Dükkan ayarları iş mantığı arayüzü. */
public interface DukkanService {

    DukkanAyarlariResponse ayarlariGetir(Long dukkanId);

    // Bütün ayarları gönderilenlerle değiştirir. IBAN geçersizse IsKuraliException (400) fırlatır.
    DukkanAyarlariResponse ayarlariGuncelle(Long dukkanId, DukkanAyarlariRequest istek);

}
