package com.java.perde.katalog.config;

import com.java.perde.katalog.entity.KornisTipi;
import com.java.perde.katalog.repository.KornisTipiRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Uygulama açılırken hazır korniş tiplerini ekler. Aynı kodlu hazır tip varsa tekrar eklemez.
 */
@Component
@RequiredArgsConstructor
public class KornisTipiBaslangicVerisi implements ApplicationRunner { // Açılışta bir kez çalışır

    private record HazirTip(String kod, String ad) { }

    private static final List<HazirTip> HAZIR_TIPLER = List.of(
            new HazirTip("RUSTIK", "Rustik"),
            new HazirTip("RAYLI-2", "Raylı 2'li"),
            new HazirTip("RAYLI-3", "Raylı 3'lü"),
            new HazirTip("RAYLI-5", "Raylı 5'li"),
            new HazirTip("ESNEK-KAVISLI", "Esnek Kavisli"));

    private final KornisTipiRepository kornisTipiRepository;

    @Override
    public void run(ApplicationArguments args) {
        for (HazirTip hazir : HAZIR_TIPLER) {
            if (!kornisTipiRepository.existsByDukkanIsNullAndKod(hazir.kod())) {
                KornisTipi tip = new KornisTipi();
                tip.setKod(hazir.kod());
                tip.setAd(hazir.ad());
                kornisTipiRepository.save(tip);
            }
        }
    }

}
