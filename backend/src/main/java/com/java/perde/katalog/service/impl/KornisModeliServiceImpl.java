package com.java.perde.katalog.service.impl;

import com.java.perde.katalog.dto.request.KornisModeliRequest;
import com.java.perde.katalog.dto.response.KornisModeliResponse;
import com.java.perde.katalog.entity.KornisModeli;
import com.java.perde.katalog.entity.Tedarikci;
import com.java.perde.katalog.mapper.KornisModeliMapper;
import com.java.perde.katalog.repository.KornisGorseliRepository;
import com.java.perde.katalog.repository.KornisModeliRepository;
import com.java.perde.katalog.repository.TedarikciRepository;
import com.java.perde.katalog.service.KornisModeliService;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.uyelik.repository.DukkanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/** Korniş modeli iş mantığı. Her dükkan sadece kendi korniş modellerini ve tedarikçilerini kullanır. */
@Service
@RequiredArgsConstructor
public class KornisModeliServiceImpl implements KornisModeliService {

    private final KornisModeliRepository kornisModeliRepository;
    private final KornisGorseliRepository kornisGorseliRepository;
    private final TedarikciRepository tedarikciRepository;
    private final DukkanRepository dukkanRepository;
    private final KornisModeliMapper kornisModeliMapper;

    @Override
    @Transactional
    public KornisModeliResponse olustur(Long dukkanId, KornisModeliRequest istek) {
        if (kornisModeliRepository.existsByDukkanIdAndKod(dukkanId, istek.kod().trim())) {
            throw new IsKuraliException("Bu kodla bir korniş modeli zaten var");
        }
        Tedarikci tedarikci = tedarikciGetir(dukkanId, istek.tedarikciId());
        KornisModeli kornisModeli = kornisModeliMapper.olustur(istek, dukkanRepository.getReferenceById(dukkanId), tedarikci);
        return kornisModeliMapper.cevabaCevir(kornisModeliRepository.save(kornisModeli), false); // Fotoğraf sonra ayrı istekle yüklenir
    }

    @Override
    @Transactional(readOnly = true)
    public List<KornisModeliResponse> listele(Long dukkanId) {
        Set<Long> gorseliOlanlar = kornisGorseliRepository.gorseliOlanlar(dukkanId);
        return kornisModeliRepository.findByDukkanIdOrderByKod(dukkanId).stream()
                .map(m -> kornisModeliMapper.cevabaCevir(m, gorseliOlanlar.contains(m.getId())))
                .toList();
    }

    @Override
    @Transactional
    public KornisModeliResponse guncelle(Long dukkanId, Long id, KornisModeliRequest istek) {
        KornisModeli kornisModeli = kornisModeliRepository.findByIdAndDukkanId(id, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Korniş modeli bulunamadı"));
        if (kornisModeliRepository.existsByDukkanIdAndKodAndIdNot(dukkanId, istek.kod().trim(), id)) {
            throw new IsKuraliException("Bu kodla bir korniş modeli zaten var");
        }
        Tedarikci tedarikci = tedarikciGetir(dukkanId, istek.tedarikciId());
        kornisModeliMapper.guncelle(kornisModeli, istek, tedarikci);
        // save çağrılmaz: işlem içinde yüklenen kayıt değişince Hibernate işlem sonunda kendisi günceller
        return kornisModeliMapper.cevabaCevir(kornisModeli, kornisGorseliRepository.gorselVarMi(id));
    }

    // Tedarikçi bu dükkana ait değilse ya da yoksa aynı "bulunamadı" hatası verilir.
    private Tedarikci tedarikciGetir(Long dukkanId, Long tedarikciId) {
        return tedarikciRepository.findByIdAndDukkanId(tedarikciId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Tedarikçi bulunamadı"));
    }

    @Override
    @Transactional(readOnly = true)
    public KornisModeli dukkaninKornisModeliniGetir(Long dukkanId, Long id) {
        return kornisModeliRepository.findByIdAndDukkanId(id, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Korniş modeli bulunamadı"));
    }

}
