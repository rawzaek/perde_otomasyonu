package com.java.perde.uyelik.service.impl;

import com.java.perde.ortak.exception.GecersizGirisException;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.guvenlik.TokenUretici;
import com.java.perde.uyelik.dto.request.GirisRequest;
import com.java.perde.uyelik.dto.response.GirisResponse;
import com.java.perde.uyelik.entity.Calisan;
import com.java.perde.uyelik.entity.Eleman;
import com.java.perde.uyelik.entity.Patron;
import com.java.perde.uyelik.entity.Terzi;
import com.java.perde.uyelik.enums.Yetki;
import com.java.perde.uyelik.repository.CalisanRepository;
import com.java.perde.uyelik.service.GirisService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Giriş iş mantığı. */
@Service
@RequiredArgsConstructor
public class GirisServiceImpl implements GirisService {

    private final CalisanRepository calisanRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenUretici tokenUretici;

    @Override
    @Transactional(readOnly = true) // Sadece okuma yapılır; dükkan ve yetkiler (LAZY) transaction içinde okunabilir
    public GirisResponse girisYap(GirisRequest istek) {
        // E-posta yoksa da şifre yanlışsa da aynı hata: hangisinin yanlış olduğu söylenmez.
        Calisan calisan = calisanRepository.findByEposta(istek.eposta())
                .filter(c -> passwordEncoder.matches(istek.sifre(), c.getSifreHash()))
                .orElseThrow(GecersizGirisException::new);

        // Rol, çalışanın sınıfından belirlenir.
        String token;
        if (calisan instanceof Patron patron) {
            token = tokenUretici.uret(patron.getId(), "PATRON", patron.getDukkan().getId(), null);
        } else if (calisan instanceof Eleman eleman) {
            // Şifre doğru olduğu için sebebi söylenebilir; yanlış şifreyle deneyen bunu öğrenemez.
            if (!eleman.isAktif()) {
                throw new IsKuraliException("Girişiniz kapatılmış, patronunuzla görüşün");
            }
            List<String> yetkiler = eleman.getYetkiler().stream().map(Yetki::name).sorted().toList();
            token = tokenUretici.uret(eleman.getId(), "ELEMAN", eleman.getDukkan().getId(), yetkiler);
        } else if (calisan instanceof Terzi terzi) {
            // Terzi birden çok dükkanda çalışabilir ve hiç dükkanı olmayabilir; token'a dükkan konmaz.
            token = tokenUretici.uret(terzi.getId(), "TERZI", null, null);
        } else {
            throw new IllegalStateException("Bilinmeyen çalışan türü: " + calisan.getClass().getSimpleName());
        }
        return new GirisResponse(token, tokenUretici.getSureSaniye());
    }

}
