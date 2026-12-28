package com.java.perde.katalog.service.impl;

import com.java.perde.katalog.dto.request.UrunTuruOlusturRequest;
import com.java.perde.katalog.dto.response.UrunTuruResponse;
import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.katalog.enums.UrunAilesi;
import com.java.perde.katalog.mapper.UrunTuruMapper;
import com.java.perde.katalog.repository.UrunTuruRepository;
import com.java.perde.katalog.service.UrunTuruService;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.repository.DukkanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.java.perde.ortak.exception.KayitBulunamadiException;

/** Ürün türü iş mantığı. Her dükkan sadece kendi ürün türlerini görür ve ekler. */
@Service
@RequiredArgsConstructor
public class UrunTuruServiceImpl implements UrunTuruService {

    private final UrunTuruRepository urunTuruRepository;
    private final DukkanRepository dukkanRepository;
    private final UrunTuruMapper urunTuruMapper;

    @Override
    @Transactional
    public UrunTuruResponse olustur(Long dukkanId, UrunTuruOlusturRequest istek) {
        String ad = istek.ad().trim();
        if (urunTuruRepository.existsByDukkanIdAndAd(dukkanId, ad)) {
            throw new IsKuraliException("Bu adla bir ürün türü zaten var");
        }
        UrunTuru urunTuru = urunTuruMapper.olustur(istek, dukkanRepository.getReferenceById(dukkanId));
        return urunTuruMapper.cevabaCevir(urunTuruRepository.save(urunTuru));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UrunTuruResponse> listele(Long dukkanId) {
        return urunTuruRepository.findByDukkanIdOrderByAd(dukkanId).stream()
                .map(urunTuruMapper::cevabaCevir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UrunTuru dukkaninUrunTurunuGetir(Long dukkanId, Long id) {
        return urunTuruRepository.findByIdAndDukkanId(id, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Ürün türü bulunamadı"));
    }

    @Override
    @Transactional
    public UrunTuru tadilatTuru(Long dukkanId) {
        return urunTuruRepository.findFirstByDukkanIdAndAileOrderById(dukkanId, UrunAilesi.TADILAT)
                .orElseGet(() -> tadilatTuruOlustur(dukkanId));
    }

    private UrunTuru tadilatTuruOlustur(Long dukkanId) {
        // Dükkan satırı kilitlenir: ilk iki tadilat aynı anda açılırsa ikincisi bekler ve birincinin eklediğini bulur
        Dukkan dukkan = urunTuruRepository.dukkaniKilitle(dukkanId);
        return urunTuruRepository.findFirstByDukkanIdAndAileOrderById(dukkanId, UrunAilesi.TADILAT).orElseGet(() -> {
            if (urunTuruRepository.existsByDukkanIdAndAd(dukkanId, "Tadilat")) {
                throw new IsKuraliException("Katalogda \"Tadilat\" adlı ürün türü başka ailede; önce Tadilat ailesinde bir tür ekleyin");
            }
            UrunTuru tur = new UrunTuru();
            tur.setDukkan(dukkan);
            tur.setAd("Tadilat");
            tur.setAile(UrunAilesi.TADILAT);
            return urunTuruRepository.save(tur);
        });
    }

}
