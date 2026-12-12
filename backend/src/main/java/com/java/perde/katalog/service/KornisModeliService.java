package com.java.perde.katalog.service;

import com.java.perde.katalog.dto.request.KornisModeliRequest;
import com.java.perde.katalog.dto.response.KornisModeliResponse;

import java.util.List;
import com.java.perde.katalog.entity.KornisModeli;

/** Korniş modeli iş mantığı arayüzü. */
public interface KornisModeliService {

    // Dükkana yeni korniş modeli ekler. Aynı kod varsa ya da tedarikçi bu dükkanın değilse hata verir.
    KornisModeliResponse olustur(Long dukkanId, KornisModeliRequest istek);

    // Dükkanın korniş modellerini koda göre sıralı listeler.
    List<KornisModeliResponse> listele(Long dukkanId);

    // Dükkanın korniş modelini günceller. Korniş modeli bu dükkanın değilse "bulunamadı" hatası verir.
    KornisModeliResponse guncelle(Long dukkanId, Long id, KornisModeliRequest istek);

    // --- Modüller arası kullanım: başka modüllerin servisleri (ör. sipariş) çağırır, entity döner.
    // Çağıran tarafın @Transactional işlemi içinde kullanılmalıdır (LAZY alanlar ancak orada okunur).
    // Dükkanın KornisModeli kaydı; yoksa ya da başka dükkanınsa "bulunamadı" (404).
    KornisModeli dukkaninKornisModeliniGetir(Long dukkanId, Long id);

}
