package com.java.perde.katalog.service.impl;

import com.java.perde.katalog.dto.request.KarKuraliRequest;
import com.java.perde.katalog.dto.response.KarKuraliKayitSonucu;
import com.java.perde.katalog.dto.response.KarKuraliResponse;
import com.java.perde.katalog.entity.KarKurali;
import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.katalog.mapper.KarKuraliMapper;
import com.java.perde.katalog.repository.KarKuraliRepository;
import com.java.perde.katalog.repository.UrunTuruRepository;
import com.java.perde.katalog.service.KarKuraliService;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.uyelik.repository.DukkanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Kâr kuralı iş mantığı. Bir ürün türü için tek kural vardır; ikinci kayıt mevcut kuralı günceller. */
@Service
@RequiredArgsConstructor
public class KarKuraliServiceImpl implements KarKuraliService {

    private final KarKuraliRepository karKuraliRepository;
    private final UrunTuruRepository urunTuruRepository;
    private final DukkanRepository dukkanRepository;
    private final KarKuraliMapper karKuraliMapper;

    @Override
    @Transactional
    public KarKuraliKayitSonucu kaydet(Long dukkanId, Long urunTuruId, KarKuraliRequest istek) {
        UrunTuru urunTuru = urunTuruRepository.findByIdAndDukkanId(urunTuruId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Ürün türü bulunamadı"));

        KarKurali mevcut = karKuraliRepository.findByDukkanIdAndUrunTuruId(dukkanId, urunTuruId).orElse(null);
        boolean yeni = mevcut == null;
        KarKurali kural = yeni
                ? karKuraliMapper.olustur(dukkanRepository.getReferenceById(dukkanId), urunTuru)
                : mevcut;
        karKuraliMapper.guncelle(kural, istek);
        if (yeni) {
            kural = karKuraliRepository.save(kural); // Mevcut kayıt için save gerekmez, Hibernate kendisi günceller
        }
        return new KarKuraliKayitSonucu(karKuraliMapper.cevabaCevir(kural), yeni);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KarKuraliResponse> listele(Long dukkanId) {
        return karKuraliRepository.findByDukkanIdOrderByUrunTuruAd(dukkanId).stream()
                .map(karKuraliMapper::cevabaCevir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<KarKurali> urunTuruKarKuraliBul(Long dukkanId, Long urunTuruId) {
        return karKuraliRepository.findByDukkanIdAndUrunTuruId(dukkanId, urunTuruId);
    }

}
