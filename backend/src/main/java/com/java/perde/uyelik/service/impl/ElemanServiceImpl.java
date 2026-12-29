package com.java.perde.uyelik.service.impl;

import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.uyelik.dto.response.ElemanResponse;
import com.java.perde.uyelik.entity.Eleman;
import com.java.perde.uyelik.enums.Yetki;
import com.java.perde.uyelik.mapper.ElemanMapper;
import com.java.perde.uyelik.repository.ElemanRepository;
import com.java.perde.uyelik.service.ElemanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Eleman yönetimi iş mantığı. */
@Service
@RequiredArgsConstructor
public class ElemanServiceImpl implements ElemanService {

    private final ElemanRepository elemanRepository;
    private final ElemanMapper elemanMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ElemanResponse> dukkaninElemanlari(Long dukkanId) {
        return elemanRepository.dukkaninElemanlari(dukkanId).stream().map(elemanMapper::cevabaCevir).toList();
    }

    @Override
    @Transactional
    public ElemanResponse yetkileriDegistir(Long dukkanId, Long elemanId, Set<Yetki> yetkiler) {
        Eleman eleman = elemaniKilitle(dukkanId, elemanId);
        eleman.setYetkiler(new HashSet<>(yetkiler));
        // save çağrılmaz: işlem içinde yüklenen kayıt değişince Hibernate işlem sonunda kendisi günceller
        return elemanMapper.cevabaCevir(eleman);
    }

    @Override
    @Transactional
    public ElemanResponse girisIzniniDegistir(Long dukkanId, Long elemanId, boolean aktif) {
        Eleman eleman = elemaniKilitle(dukkanId, elemanId);
        eleman.setAktif(aktif);
        return elemanMapper.cevabaCevir(eleman);
    }

    private Eleman elemaniKilitle(Long dukkanId, Long elemanId) {
        return elemanRepository.dukkaninElemaniniKilitle(elemanId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Eleman bulunamadı"));
    }

}
