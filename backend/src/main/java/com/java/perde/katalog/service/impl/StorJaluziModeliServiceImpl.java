package com.java.perde.katalog.service.impl;

import com.java.perde.katalog.dto.request.StorJaluziModeliRequest;
import com.java.perde.katalog.dto.response.StorJaluziModeliResponse;
import com.java.perde.katalog.entity.StorJaluziModeli;
import com.java.perde.katalog.entity.Tedarikci;
import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.katalog.enums.UrunAilesi;
import com.java.perde.katalog.mapper.StorJaluziModeliMapper;
import com.java.perde.katalog.repository.StorJaluziGorseliRepository;
import com.java.perde.katalog.repository.StorJaluziModeliRepository;
import com.java.perde.katalog.repository.TedarikciRepository;
import com.java.perde.katalog.repository.UrunTuruRepository;
import com.java.perde.katalog.service.StorJaluziModeliService;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.uyelik.repository.DukkanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/** Stor/jaluzi modeli iş mantığı. Her dükkan sadece kendi modellerini, tedarikçilerini ve ürün türlerini kullanır. */
@Service
@RequiredArgsConstructor
public class StorJaluziModeliServiceImpl implements StorJaluziModeliService {

    private final StorJaluziModeliRepository modelRepository;
    private final StorJaluziGorseliRepository storJaluziGorseliRepository;
    private final TedarikciRepository tedarikciRepository;
    private final UrunTuruRepository urunTuruRepository;
    private final DukkanRepository dukkanRepository;
    private final StorJaluziModeliMapper modelMapper;

    @Override
    @Transactional
    public StorJaluziModeliResponse olustur(Long dukkanId, StorJaluziModeliRequest istek) {
        if (modelRepository.existsByDukkanIdAndKod(dukkanId, istek.kod().trim())) {
            throw new IsKuraliException("Bu kodla bir stor/jaluzi modeli zaten var");
        }
        Tedarikci tedarikci = tedarikciGetir(dukkanId, istek.tedarikciId());
        UrunTuru urunTuru = urunTuruGetir(dukkanId, istek.urunTuruId());
        StorJaluziModeli model = modelMapper.olustur(istek, dukkanRepository.getReferenceById(dukkanId), tedarikci, urunTuru);
        return modelMapper.cevabaCevir(modelRepository.save(model), false); // Fotoğraf sonra ayrı istekle yüklenir
    }

    @Override
    @Transactional(readOnly = true)
    public List<StorJaluziModeliResponse> listele(Long dukkanId) {
        Set<Long> gorseliOlanlar = storJaluziGorseliRepository.gorseliOlanlar(dukkanId);
        return modelRepository.findByDukkanIdOrderByKod(dukkanId).stream()
                .map(m -> modelMapper.cevabaCevir(m, gorseliOlanlar.contains(m.getId())))
                .toList();
    }

    @Override
    @Transactional
    public StorJaluziModeliResponse guncelle(Long dukkanId, Long id, StorJaluziModeliRequest istek) {
        StorJaluziModeli model = modelRepository.findByIdAndDukkanId(id, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Stor/jaluzi modeli bulunamadı"));
        if (modelRepository.existsByDukkanIdAndKodAndIdNot(dukkanId, istek.kod().trim(), id)) {
            throw new IsKuraliException("Bu kodla bir stor/jaluzi modeli zaten var");
        }
        Tedarikci tedarikci = tedarikciGetir(dukkanId, istek.tedarikciId());
        UrunTuru urunTuru = urunTuruGetir(dukkanId, istek.urunTuruId());
        modelMapper.guncelle(model, istek, tedarikci, urunTuru);
        // save çağrılmaz: işlem içinde yüklenen kayıt değişince Hibernate işlem sonunda kendisi günceller
        return modelMapper.cevabaCevir(model, storJaluziGorseliRepository.gorselVarMi(id));
    }

    // Tedarikçi bu dükkana ait değilse ya da yoksa "bulunamadı" hatası verilir.
    private Tedarikci tedarikciGetir(Long dukkanId, Long tedarikciId) {
        return tedarikciRepository.findByIdAndDukkanId(tedarikciId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Tedarikçi bulunamadı"));
    }

    // Ürün türü bu dükkana ait değilse ya da yoksa "bulunamadı"; ailesi MEKANIZMALI değilse 400 hatası verilir.
    private UrunTuru urunTuruGetir(Long dukkanId, Long urunTuruId) {
        UrunTuru urunTuru = urunTuruRepository.findByIdAndDukkanId(urunTuruId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Ürün türü bulunamadı"));
        if (urunTuru.getAile() != UrunAilesi.MEKANIZMALI) {
            throw new IsKuraliException("Stor/jaluzi modeli için ürün türünün ailesi MEKANIZMALI olmalıdır");
        }
        return urunTuru;
    }

    @Override
    @Transactional(readOnly = true)
    public StorJaluziModeli dukkaninStorJaluziModeliniGetir(Long dukkanId, Long id) {
        return modelRepository.findByIdAndDukkanId(id, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Stor/jaluzi modeli bulunamadı"));
    }

}
