package com.java.perde.katalog.service;

import com.java.perde.katalog.dto.request.KornisModeliRequest;
import com.java.perde.katalog.dto.response.KornisModeliResponse;

import java.util.List;

/** Korniş modeli iş mantığı arayüzü. */
public interface KornisModeliService {

    // Dükkana yeni korniş modeli ekler. Aynı kod varsa ya da tedarikçi bu dükkanın değilse hata verir.
    KornisModeliResponse olustur(Long dukkanId, KornisModeliRequest istek);

    // Dükkanın korniş modellerini koda göre sıralı listeler.
    List<KornisModeliResponse> listele(Long dukkanId);

    // Dükkanın korniş modelini günceller. Korniş modeli bu dükkanın değilse "bulunamadı" hatası verir.
    KornisModeliResponse guncelle(Long dukkanId, Long id, KornisModeliRequest istek);

}
