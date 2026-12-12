package com.java.perde.katalog.service.impl;

import com.java.perde.katalog.dto.request.DahiliFiyatKalemiRequest;
import com.java.perde.katalog.dto.response.DahiliFiyatKalemiResponse;
import com.java.perde.katalog.entity.DahiliFiyatKalemi;
import com.java.perde.katalog.mapper.DahiliFiyatKalemiMapper;
import com.java.perde.katalog.repository.DahiliFiyatKalemiRepository;
import com.java.perde.katalog.service.DahiliFiyatKalemiService;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.uyelik.repository.DukkanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Dahili fiyat listesi iş mantığı. Her dükkan sadece kendi kalemlerini görür ve değiştirir. */
@Service
@RequiredArgsConstructor
public class DahiliFiyatKalemiServiceImpl implements DahiliFiyatKalemiService {

    private final DahiliFiyatKalemiRepository kalemRepository;
    private final DukkanRepository dukkanRepository;
    private final DahiliFiyatKalemiMapper kalemMapper;

    @Override
    @Transactional
    public DahiliFiyatKalemiResponse olustur(Long dukkanId, DahiliFiyatKalemiRequest istek) {
        if (kalemRepository.existsByDukkanIdAndAd(dukkanId, istek.ad().trim())) {
            throw new IsKuraliException("Bu adla bir dahili fiyat kalemi zaten var");
        }
        DahiliFiyatKalemi kalem = kalemMapper.olustur(istek, dukkanRepository.getReferenceById(dukkanId));
        return kalemMapper.cevabaCevir(kalemRepository.save(kalem));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DahiliFiyatKalemiResponse> listele(Long dukkanId) {
        return kalemRepository.findByDukkanIdOrderByAd(dukkanId).stream()
                .map(kalemMapper::cevabaCevir)
                .toList();
    }

    @Override
    @Transactional
    public DahiliFiyatKalemiResponse guncelle(Long dukkanId, Long id, DahiliFiyatKalemiRequest istek) {
        DahiliFiyatKalemi kalem = kalemRepository.findByIdAndDukkanId(id, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Dahili fiyat kalemi bulunamadı"));
        if (kalemRepository.existsByDukkanIdAndAdAndIdNot(dukkanId, istek.ad().trim(), id)) {
            throw new IsKuraliException("Bu adla bir dahili fiyat kalemi zaten var");
        }
        kalemMapper.guncelle(kalem, istek);
        // save çağrılmaz: işlem içinde yüklenen kayıt değişince Hibernate işlem sonunda kendisi günceller
        return kalemMapper.cevabaCevir(kalem);
    }

    // Kural (karar, 12 Aralık): dikiş fiyatı, dahili listede adı tam olarak bu olan satırdan okunur.
    public static final String DIKIS_KALEMI_ADI = "Dikiş";

    @Override
    @Transactional(readOnly = true)
    public DahiliFiyatKalemi dikisKalemi(Long dukkanId) {
        return kalemRepository.findByDukkanIdAndAd(dukkanId, DIKIS_KALEMI_ADI)
                .orElseThrow(() -> new IsKuraliException(
                        "Dahili fiyat listesinde '" + DIKIS_KALEMI_ADI + "' satırı yok"));
    }

}
