package com.java.perde.katalog.service.impl;

import com.java.perde.katalog.dto.request.TedarikciRequest;
import com.java.perde.katalog.dto.response.TedarikciResponse;
import com.java.perde.katalog.entity.Tedarikci;
import com.java.perde.katalog.mapper.TedarikciMapper;
import com.java.perde.katalog.repository.TedarikciRepository;
import com.java.perde.katalog.service.TedarikciService;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.uyelik.repository.DukkanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Tedarikçi iş mantığı. Her dükkan sadece kendi tedarikçilerini görür ve ekler. */
@Service
@RequiredArgsConstructor
public class TedarikciServiceImpl implements TedarikciService {

    private final TedarikciRepository tedarikciRepository;
    private final DukkanRepository dukkanRepository;
    private final TedarikciMapper tedarikciMapper;

    @Override
    @Transactional
    public TedarikciResponse olustur(Long dukkanId, TedarikciRequest istek) {
        if (tedarikciRepository.existsByDukkanIdAndAd(dukkanId, istek.ad().trim())) {
            throw new IsKuraliException("Bu adla bir tedarikçi zaten var");
        }
        Tedarikci tedarikci = tedarikciMapper.olustur(istek, dukkanRepository.getReferenceById(dukkanId));
        return tedarikciMapper.cevabaCevir(tedarikciRepository.save(tedarikci));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TedarikciResponse> listele(Long dukkanId) {
        return tedarikciRepository.findByDukkanIdOrderByAd(dukkanId).stream()
                .map(tedarikciMapper::cevabaCevir)
                .toList();
    }

}
