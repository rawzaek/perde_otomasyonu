package com.java.perde.katalog.service.impl;

import com.java.perde.katalog.dto.request.KornisTipiOlusturRequest;
import com.java.perde.katalog.dto.response.KornisTipiResponse;
import com.java.perde.katalog.entity.KornisTipi;
import com.java.perde.katalog.mapper.KornisTipiMapper;
import com.java.perde.katalog.repository.KornisTipiRepository;
import com.java.perde.katalog.service.KornisTipiService;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.uyelik.repository.DukkanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Korniş tipi iş mantığı. Hazır tipler herkese açıktır ve değiştirilemez; dükkan sadece kendi tipini ekler. */
@Service
@RequiredArgsConstructor
public class KornisTipiServiceImpl implements KornisTipiService {

    private final KornisTipiRepository kornisTipiRepository;
    private final DukkanRepository dukkanRepository;
    private final KornisTipiMapper kornisTipiMapper;

    @Override
    @Transactional
    public KornisTipiResponse olustur(Long dukkanId, KornisTipiOlusturRequest istek) {
        String kod = istek.kod().trim();
        if (kornisTipiRepository.existsByDukkanIsNullAndKod(kod)
                || kornisTipiRepository.existsByDukkanIdAndKod(dukkanId, kod)) {
            throw new IsKuraliException("Bu kodla bir korniş tipi zaten var");
        }
        KornisTipi tip = kornisTipiMapper.olustur(istek, dukkanRepository.getReferenceById(dukkanId));
        return kornisTipiMapper.cevabaCevir(kornisTipiRepository.save(tip));
    }

    @Override
    @Transactional(readOnly = true)
    public List<KornisTipiResponse> listele(Long dukkanId) {
        return kornisTipiRepository.hazirVeDukkanTipleri(dukkanId).stream()
                .map(kornisTipiMapper::cevabaCevir)
                .toList();
    }

}
