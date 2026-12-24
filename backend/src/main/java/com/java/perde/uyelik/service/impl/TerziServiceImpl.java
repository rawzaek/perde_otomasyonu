package com.java.perde.uyelik.service.impl;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.uyelik.dto.request.DukkanaBaglanRequest;
import com.java.perde.uyelik.dto.response.DukkanaBaglanmaResponse;
import com.java.perde.uyelik.entity.DavetKodu;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.TerziDukkan;
import com.java.perde.uyelik.enums.DavetTuru;
import com.java.perde.uyelik.olay.TerziDukkanaBaglandi;
import com.java.perde.uyelik.repository.DavetKoduRepository;
import com.java.perde.uyelik.repository.TerziDukkanRepository;
import com.java.perde.uyelik.repository.TerziRepository;
import com.java.perde.uyelik.service.TerziService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

/** Terzi iş mantığı: terzi koduyla dükkana bağlanma. */
@Service
@RequiredArgsConstructor
public class TerziServiceImpl implements TerziService {

    // Kodun yanlış, süresi dolmuş, kullanılmış ya da başka türde olması aynı mesajla bildirilir.
    private static final String GECERSIZ_KOD = "Davet kodu geçersiz veya süresi dolmuş";

    private final DavetKoduRepository davetKoduRepository;
    private final TerziRepository terziRepository;
    private final TerziDukkanRepository terziDukkanRepository;
    private final ApplicationEventPublisher olayYayinlayici; // Spring'in olay (event) göndericisi

    @Override
    @Transactional
    public DukkanaBaglanmaResponse dukkanaBaglan(Long terziId, DukkanaBaglanRequest istek) {
        String kod = istek.kod().trim().toUpperCase(Locale.ROOT);
        DavetKodu davetKodu = davetKoduRepository.findByKod(kod)
                .filter(d -> d.getTur() == DavetTuru.TERZI)
                .orElseThrow(() -> new IsKuraliException(GECERSIZ_KOD));
        Dukkan dukkan = davetKodu.getDukkan();

        // Kod harcanmadan önce kontrol edilir: zaten bağlıysa kod yeniden kullanılabilir kalır.
        if (terziDukkanRepository.existsByTerziIdAndDukkanId(terziId, dukkan.getId())) {
            throw new IsKuraliException("Bu dükkana zaten bağlısınız");
        }

        // Kodu tek hamlede "kullanıldı" yapar; aynı anda iki kişi aynı kodu denerse sadece biri başarılı olur.
        if (davetKoduRepository.kullanildiIsaretle(davetKodu.getId(), Instant.now()) == 0) {
            throw new IsKuraliException(GECERSIZ_KOD);
        }

        TerziDukkan baglanti = new TerziDukkan();
        baglanti.setTerzi(terziRepository.getReferenceById(terziId)); // Sadece id'den bağlantı kurar, terziyi sorguyla yüklemez
        baglanti.setDukkan(dukkan);
        terziDukkanRepository.save(baglanti);
        olayYayinlayici.publishEvent(new TerziDukkanaBaglandi(terziId, dukkan.getId())); // Üretim modülü fiyat listesini kopyalar

        return new DukkanaBaglanmaResponse(dukkan.getId(), dukkan.getAd());
    }

}
