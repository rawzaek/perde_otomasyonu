package com.java.perde.katalog.service;

import com.java.perde.katalog.dto.request.DahiliFiyatKalemiRequest;
import com.java.perde.katalog.dto.response.DahiliFiyatKalemiResponse;

import java.util.List;
import com.java.perde.katalog.entity.DahiliFiyatKalemi;

/** Dahili fiyat listesi iş mantığı arayüzü. */
public interface DahiliFiyatKalemiService {

    // Listeye yeni kalem ekler. Aynı ad varsa hata verir.
    DahiliFiyatKalemiResponse olustur(Long dukkanId, DahiliFiyatKalemiRequest istek);

    // Dükkanın kalemlerini ada göre sıralı listeler.
    List<DahiliFiyatKalemiResponse> listele(Long dukkanId);

    // Kalemi günceller. Kalem bu dükkanın değilse "bulunamadı" hatası verir.
    DahiliFiyatKalemiResponse guncelle(Long dukkanId, Long id, DahiliFiyatKalemiRequest istek);

    // --- Modüller arası kullanım: başka modüllerin servisleri (ör. sipariş) çağırır, entity döner.
    // Çağıran tarafın @Transactional işlemi içinde kullanılmalıdır (LAZY alanlar ancak orada okunur).
    // Dahili fiyat listesinde adı tam olarak "Dikiş" olan satır; yoksa IsKuraliException (400).
    DahiliFiyatKalemi dikisKalemi(Long dukkanId);

}
