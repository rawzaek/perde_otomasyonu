package com.java.perde.uyelik.service.impl;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.uyelik.dto.request.DukkanOlusturRequest;
import com.java.perde.uyelik.dto.response.PatronResponse;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Patron;
import com.java.perde.uyelik.mapper.PatronMapper;
import com.java.perde.uyelik.repository.CalisanRepository;
import com.java.perde.uyelik.repository.DukkanRepository;
import com.java.perde.uyelik.service.KayitService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Kayıt iş mantığı. */
@Service
@RequiredArgsConstructor // Lombok: final alanlar için constructor üretir; Spring bağımlılıkları buradan verir
public class KayitServiceImpl implements KayitService {

    private final DukkanRepository dukkanRepository;
    private final CalisanRepository calisanRepository;
    private final PatronMapper patronMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional // Metot tek bir veritabanı işlemidir: hata olursa yapılan tüm kayıtlar geri alınır
    public PatronResponse dukkanOlustur(DukkanOlusturRequest istek) {
        if (calisanRepository.existsByEposta(istek.eposta())) {
            throw new IsKuraliException("Bu e-posta adresiyle zaten bir kayıt var");
        }

        Dukkan dukkan = dukkanRepository.save(patronMapper.dukkanOlustur(istek));
        String sifreHash = passwordEncoder.encode(istek.sifre());
        Patron patron = patronMapper.patronOlustur(istek, dukkan, sifreHash);
        calisanRepository.save(patron);

        return patronMapper.cevabaCevir(patron);
    }

}
