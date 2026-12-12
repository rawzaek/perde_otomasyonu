package com.java.perde.katalog.service;

import com.java.perde.katalog.dto.request.KarKuraliRequest;
import com.java.perde.katalog.dto.response.KarKuraliKayitSonucu;
import com.java.perde.katalog.dto.response.KarKuraliResponse;

import java.util.List;
import java.util.Optional;
import com.java.perde.katalog.entity.KarKurali;

/** Kâr kuralı iş mantığı arayüzü. */
public interface KarKuraliService {

    // Ürün türü için kuralı oluşturur, varsa günceller. Ürün türü bu dükkanın değilse "bulunamadı" hatası verir.
    KarKuraliKayitSonucu kaydet(Long dukkanId, Long urunTuruId, KarKuraliRequest istek);

    // Dükkanın kâr kurallarını ürün türü adına göre sıralı listeler.
    List<KarKuraliResponse> listele(Long dukkanId);

    // --- Modüller arası kullanım: başka modüllerin servisleri (ör. sipariş) çağırır, entity döner.
    // Çağıran tarafın @Transactional işlemi içinde kullanılmalıdır (LAZY alanlar ancak orada okunur).
    // Ürün türünün kâr kuralı. Tanımlı değilse boş döner (sipariş kârı 0 sayar ve patrona uyarı verir).
    Optional<KarKurali> urunTuruKarKuraliBul(Long dukkanId, Long urunTuruId);

}
