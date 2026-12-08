package com.java.perde.uyelik.service.impl;

import com.java.perde.ortak.exception.GecersizGirisException;
import com.java.perde.ortak.guvenlik.TokenUretici;
import com.java.perde.uyelik.dto.request.GirisRequest;
import com.java.perde.uyelik.dto.response.GirisResponse;
import com.java.perde.uyelik.entity.Calisan;
import com.java.perde.uyelik.entity.Patron;
import com.java.perde.uyelik.repository.CalisanRepository;
import com.java.perde.uyelik.service.GirisService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Giriş iş mantığı. */
@Service
@RequiredArgsConstructor
public class GirisServiceImpl implements GirisService {

    private final CalisanRepository calisanRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenUretici tokenUretici;

    @Override
    @Transactional(readOnly = true) // Sadece okuma yapılır; dükkan bilgisi (LAZY) transaction içinde okunabilir
    public GirisResponse girisYap(GirisRequest istek) {
        // E-posta yoksa da şifre yanlışsa da aynı hata: hangisinin yanlış olduğu söylenmez.
        Calisan calisan = calisanRepository.findByEposta(istek.eposta())
                .filter(c -> passwordEncoder.matches(istek.sifre(), c.getSifreHash()))
                .orElseThrow(GecersizGirisException::new);

        // Rol, çalışanın sınıfından belirlenir. Eleman ve Terzi eklenince buraya yeni dallar gelir.
        if (calisan instanceof Patron patron) {
            String token = tokenUretici.uret(patron.getId(), "PATRON", patron.getDukkan().getId());
            return new GirisResponse(token, tokenUretici.getSureSaniye());
        }
        throw new IllegalStateException("Bilinmeyen çalışan türü: " + calisan.getClass().getSimpleName());
    }

}
