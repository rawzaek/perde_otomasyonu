package com.java.perde.katalog.service.impl;

import com.java.perde.katalog.dto.response.KatalogSecimResponse;
import com.java.perde.katalog.dto.response.SecimKalemiResponse;
import com.java.perde.katalog.dto.response.UrunTuruResponse;
import com.java.perde.katalog.repository.KornisGorseliRepository;
import com.java.perde.katalog.repository.KornisModeliRepository;
import com.java.perde.katalog.repository.KumasGorseliRepository;
import com.java.perde.katalog.repository.KumasRepository;
import com.java.perde.katalog.repository.StorJaluziGorseliRepository;
import com.java.perde.katalog.repository.StorJaluziModeliRepository;
import com.java.perde.katalog.repository.UrunTuruRepository;
import com.java.perde.katalog.service.KatalogSecimService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * Sipariş formu için katalog. Aynı modülün repository'lerini kullanır (katalog kendi tablolarını okuyor).
 * Fiyat alanları cevaba hiç konmaz; böylece aynı uç nokta patrona da elemana da güvenle açılabilir.
 */
@Service
@RequiredArgsConstructor
public class KatalogSecimServiceImpl implements KatalogSecimService {

    private final UrunTuruRepository urunTuruRepository;
    private final KumasRepository kumasRepository;
    private final KumasGorseliRepository kumasGorseliRepository;
    private final StorJaluziModeliRepository storJaluziModeliRepository;
    private final StorJaluziGorseliRepository storJaluziGorseliRepository;
    private final KornisModeliRepository kornisModeliRepository;
    private final KornisGorseliRepository kornisGorseliRepository;

    @Override
    @Transactional(readOnly = true) // Modelin ürün türü LAZY: işlem içinde okunur
    public KatalogSecimResponse secimListesi(Long dukkanId) {
        List<UrunTuruResponse> urunTurleri = urunTuruRepository.findByDukkanIdOrderByAd(dukkanId).stream()
                .map(u -> new UrunTuruResponse(u.getId(), u.getAd(), u.getAile()))
                .toList();
        Set<Long> gorselliKumaslar = kumasGorseliRepository.gorseliOlanlar(dukkanId);
        List<SecimKalemiResponse> kumaslar = kumasRepository.findByDukkanIdOrderByKod(dukkanId).stream()
                .map(k -> new SecimKalemiResponse(k.getId(), k.getKod(), k.getAd(), null, gorselliKumaslar.contains(k.getId())))
                .toList();
        Set<Long> gorselliModeller = storJaluziGorseliRepository.gorseliOlanlar(dukkanId);
        List<SecimKalemiResponse> storJaluzi = storJaluziModeliRepository.findByDukkanIdOrderByKod(dukkanId).stream()
                .map(m -> new SecimKalemiResponse(m.getId(), m.getKod(), m.getAd(), m.getUrunTuru().getId(),
                        gorselliModeller.contains(m.getId())))
                .toList();
        Set<Long> gorselliKornisler = kornisGorseliRepository.gorseliOlanlar(dukkanId);
        List<SecimKalemiResponse> kornis = kornisModeliRepository.findByDukkanIdOrderByKod(dukkanId).stream()
                .map(m -> new SecimKalemiResponse(m.getId(), m.getKod(), m.getAd(), null, gorselliKornisler.contains(m.getId())))
                .toList();
        return new KatalogSecimResponse(urunTurleri, kumaslar, storJaluzi, kornis);
    }

}
