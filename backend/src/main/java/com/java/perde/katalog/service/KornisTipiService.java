package com.java.perde.katalog.service;

import com.java.perde.katalog.dto.request.KornisTipiOlusturRequest;
import com.java.perde.katalog.dto.response.KornisTipiResponse;

import java.util.List;

/** Korniş tipi iş mantığı arayüzü. */
public interface KornisTipiService {

    // Dükkana yeni korniş tipi ekler. Aynı kod hazır tiplerde ya da dükkanda varsa hata verir.
    KornisTipiResponse olustur(Long dukkanId, KornisTipiOlusturRequest istek);

    // Hazır tipleri ve dükkanın kendi tiplerini koda göre sıralı listeler.
    List<KornisTipiResponse> listele(Long dukkanId);

}
