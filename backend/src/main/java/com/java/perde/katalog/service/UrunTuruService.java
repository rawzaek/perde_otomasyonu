package com.java.perde.katalog.service;

import com.java.perde.katalog.dto.request.UrunTuruOlusturRequest;
import com.java.perde.katalog.dto.response.UrunTuruResponse;

import java.util.List;
import com.java.perde.katalog.entity.UrunTuru;

/** Ürün türü iş mantığı arayüzü. */
public interface UrunTuruService {

    // Dükkana yeni ürün türü ekler. Aynı ad varsa hata verir.
    UrunTuruResponse olustur(Long dukkanId, UrunTuruOlusturRequest istek);

    // Dükkanın ürün türlerini ada göre sıralı listeler.
    List<UrunTuruResponse> listele(Long dukkanId);

    // --- Modüller arası kullanım: başka modüllerin servisleri (ör. sipariş) çağırır, entity döner.
    // Çağıran tarafın @Transactional işlemi içinde kullanılmalıdır (LAZY alanlar ancak orada okunur).
    // Dükkanın UrunTuru kaydı; yoksa ya da başka dükkanınsa "bulunamadı" (404).
    UrunTuru dukkaninUrunTurunuGetir(Long dukkanId, Long id);

    // Dükkanın TADILAT ailesindeki ürün türü; hiç yoksa "Tadilat" adıyla oluşturulur (patron elle eklemek zorunda kalmasın).
    UrunTuru tadilatTuru(Long dukkanId);

}
