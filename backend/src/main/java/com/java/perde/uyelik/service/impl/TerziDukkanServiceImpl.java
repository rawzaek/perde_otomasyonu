package com.java.perde.uyelik.service.impl;

import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Terzi;
import com.java.perde.uyelik.entity.TerziDukkan;
import com.java.perde.uyelik.repository.TerziDukkanRepository;
import com.java.perde.uyelik.service.TerziDukkanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Terzi-dükkan bağlantısını okuma işlemleri. */
@Service
@RequiredArgsConstructor
public class TerziDukkanServiceImpl implements TerziDukkanService {

    private final TerziDukkanRepository terziDukkanRepository;

    @Override
    @Transactional(readOnly = true)
    public Dukkan terzininDukkaniniGetir(Long terziId, Long dukkanId) {
        return terziDukkanRepository.findByTerziIdAndDukkanId(terziId, dukkanId)
                .map(TerziDukkan::getDukkan)
                .orElseThrow(() -> new KayitBulunamadiException("Dükkan bulunamadı"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Dukkan> terzininDukkanlari(Long terziId) {
        return terziDukkanRepository.findByTerziIdOrderByDukkanAdAscIdAsc(terziId).stream()
                .map(TerziDukkan::getDukkan)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Terzi> dukkaninTerzileri(Long dukkanId) {
        return terziDukkanRepository.findByDukkanIdOrderByTerziAdAscTerziSoyadAscIdAsc(dukkanId).stream()
                .map(TerziDukkan::getTerzi)
                .toList();
    }

}
