package com.java.perde.katalog.service;

import com.java.perde.katalog.dto.request.TedarikciRequest;
import com.java.perde.katalog.dto.response.TedarikciResponse;

import java.util.List;

/** Tedarikçi iş mantığı arayüzü. */
public interface TedarikciService {

    // Dükkana yeni tedarikçi ekler. Aynı ad varsa hata verir.
    TedarikciResponse olustur(Long dukkanId, TedarikciRequest istek);

    // Dükkanın tedarikçilerini ada göre sıralı listeler.
    List<TedarikciResponse> listele(Long dukkanId);

}
