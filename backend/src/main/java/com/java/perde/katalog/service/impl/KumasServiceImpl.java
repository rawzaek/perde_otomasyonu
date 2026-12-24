package com.java.perde.katalog.service.impl;

import com.java.perde.katalog.dto.request.KumasRequest;
import com.java.perde.katalog.dto.response.KumasResponse;
import com.java.perde.katalog.entity.Kumas;
import com.java.perde.katalog.entity.Tedarikci;
import com.java.perde.katalog.mapper.KumasMapper;
import com.java.perde.katalog.repository.KumasGorseliRepository;
import com.java.perde.katalog.repository.KumasRepository;
import com.java.perde.katalog.repository.TedarikciRepository;
import com.java.perde.katalog.service.KumasService;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.uyelik.repository.DukkanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/** Kumaş iş mantığı. Her dükkan sadece kendi kumaşlarını ve tedarikçilerini kullanır. */
@Service
@RequiredArgsConstructor
public class KumasServiceImpl implements KumasService {

    private final KumasRepository kumasRepository;
    private final KumasGorseliRepository kumasGorseliRepository;
    private final TedarikciRepository tedarikciRepository;
    private final DukkanRepository dukkanRepository;
    private final KumasMapper kumasMapper;

    @Override
    @Transactional
    public KumasResponse olustur(Long dukkanId, KumasRequest istek) {
        if (kumasRepository.existsByDukkanIdAndKod(dukkanId, istek.kod().trim())) {
            throw new IsKuraliException("Bu kodla bir kumaş zaten var");
        }
        Tedarikci tedarikci = tedarikciGetir(dukkanId, istek.tedarikciId());
        Kumas kumas = kumasMapper.olustur(istek, dukkanRepository.getReferenceById(dukkanId), tedarikci);
        return kumasMapper.cevabaCevir(kumasRepository.save(kumas), false); // Fotoğraf sonra ayrı istekle yüklenir
    }

    @Override
    @Transactional(readOnly = true)
    public List<KumasResponse> listele(Long dukkanId) {
        Set<Long> gorseliOlanlar = kumasGorseliRepository.gorseliOlanlar(dukkanId);
        return kumasRepository.findByDukkanIdOrderByKod(dukkanId).stream()
                .map(k -> kumasMapper.cevabaCevir(k, gorseliOlanlar.contains(k.getId())))
                .toList();
    }

    @Override
    @Transactional
    public KumasResponse guncelle(Long dukkanId, Long id, KumasRequest istek) {
        Kumas kumas = kumasRepository.findByIdAndDukkanId(id, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Kumaş bulunamadı"));
        if (kumasRepository.existsByDukkanIdAndKodAndIdNot(dukkanId, istek.kod().trim(), id)) {
            throw new IsKuraliException("Bu kodla bir kumaş zaten var");
        }
        Tedarikci tedarikci = tedarikciGetir(dukkanId, istek.tedarikciId());
        kumasMapper.guncelle(kumas, istek, tedarikci);
        // save çağrılmaz: işlem içinde yüklenen kayıt değişince Hibernate işlem sonunda kendisi günceller
        return kumasMapper.cevabaCevir(kumas, kumasGorseliRepository.gorselVarMi(id));
    }

    // Tedarikçi bu dükkana ait değilse ya da yoksa aynı "bulunamadı" hatası verilir.
    private Tedarikci tedarikciGetir(Long dukkanId, Long tedarikciId) {
        return tedarikciRepository.findByIdAndDukkanId(tedarikciId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Tedarikçi bulunamadı"));
    }

    @Override
    @Transactional(readOnly = true)
    public Kumas dukkaninKumasiniGetir(Long dukkanId, Long id) {
        return kumasRepository.findByIdAndDukkanId(id, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Kumaş bulunamadı"));
    }

}
