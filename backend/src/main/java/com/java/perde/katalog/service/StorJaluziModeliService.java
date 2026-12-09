package com.java.perde.katalog.service;

import com.java.perde.katalog.dto.request.StorJaluziModeliRequest;
import com.java.perde.katalog.dto.response.StorJaluziModeliResponse;

import java.util.List;

/** Stor/jaluzi modeli iş mantığı arayüzü. */
public interface StorJaluziModeliService {

    // Dükkana yeni model ekler. Aynı kod varsa, tedarikçi ya da ürün türü bu dükkanın değilse ya da tür MEKANIZMALI değilse hata verir.
    StorJaluziModeliResponse olustur(Long dukkanId, StorJaluziModeliRequest istek);

    // Dükkanın modellerini koda göre sıralı listeler.
    List<StorJaluziModeliResponse> listele(Long dukkanId);

    // Dükkanın modelini günceller. Model bu dükkanın değilse "bulunamadı" hatası verir.
    StorJaluziModeliResponse guncelle(Long dukkanId, Long id, StorJaluziModeliRequest istek);

}
