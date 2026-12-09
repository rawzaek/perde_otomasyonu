package com.java.perde.katalog.service;

import com.java.perde.katalog.dto.request.UrunTuruOlusturRequest;
import com.java.perde.katalog.dto.response.UrunTuruResponse;

import java.util.List;

/** Ürün türü iş mantığı arayüzü. */
public interface UrunTuruService {

    // Dükkana yeni ürün türü ekler. Aynı ad varsa hata verir.
    UrunTuruResponse olustur(Long dukkanId, UrunTuruOlusturRequest istek);

    // Dükkanın ürün türlerini ada göre sıralı listeler.
    List<UrunTuruResponse> listele(Long dukkanId);

}
