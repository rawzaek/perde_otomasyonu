package com.java.perde.uyelik.service.impl;

import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.uyelik.dto.request.MusteriKaydiRequest;
import com.java.perde.uyelik.dto.response.MusteriResponse;
import com.java.perde.uyelik.entity.Adres;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Musteri;
import com.java.perde.uyelik.mapper.MusteriMapper;
import com.java.perde.uyelik.repository.AdresRepository;
import com.java.perde.uyelik.repository.DukkanRepository;
import com.java.perde.uyelik.repository.MusteriRepository;
import com.java.perde.uyelik.service.MusteriService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Müşteri iş mantığı. Müşteri ve adresleri tek işlemde kaydedilir: biri başarısız olursa hiçbiri kaydedilmez. */
@Service
@RequiredArgsConstructor
public class MusteriServiceImpl implements MusteriService {

    private final MusteriRepository musteriRepository;
    private final AdresRepository adresRepository;
    private final DukkanRepository dukkanRepository;
    private final MusteriMapper musteriMapper;

    @Override
    @Transactional
    public MusteriResponse olustur(Long dukkanId, MusteriKaydiRequest istek) {
        Dukkan dukkan = dukkanRepository.getReferenceById(dukkanId);
        Musteri musteri = musteriRepository.save(musteriMapper.musteriOlustur(istek, dukkan));

        List<Adres> adresler = istek.adresler().stream()
                .map(a -> musteriMapper.adresOlustur(a, musteri))
                .toList();
        adresRepository.saveAll(adresler);

        return musteriMapper.cevabaCevir(musteri, adresler, dukkanId);
    }

    @Override
    @Transactional(readOnly = true)
    public Musteri dukkaninMusterisiniGetir(Long dukkanId, Long musteriId) {
        return musteriRepository.findByIdAndDukkanId(musteriId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Müşteri bulunamadı"));
    }

    @Override
    @Transactional(readOnly = true)
    public Adres musterininAdresiniGetir(Long musteriId, Long adresId) {
        return adresRepository.findByIdAndMusteriId(adresId, musteriId)
                .orElseThrow(() -> new KayitBulunamadiException("Adres bulunamadı"));
    }

}
