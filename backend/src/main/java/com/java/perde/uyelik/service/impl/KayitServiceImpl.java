package com.java.perde.uyelik.service.impl;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.uyelik.dto.request.DukkanOlusturRequest;
import com.java.perde.uyelik.dto.request.KatilRequest;
import com.java.perde.uyelik.dto.request.TerziKayitRequest;
import com.java.perde.uyelik.dto.response.ElemanResponse;
import com.java.perde.uyelik.dto.response.PatronResponse;
import com.java.perde.uyelik.dto.response.TerziResponse;
import com.java.perde.uyelik.entity.DavetKodu;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Eleman;
import com.java.perde.uyelik.entity.Patron;
import com.java.perde.uyelik.entity.Terzi;
import com.java.perde.uyelik.enums.DavetTuru;
import com.java.perde.uyelik.mapper.ElemanMapper;
import com.java.perde.uyelik.mapper.PatronMapper;
import com.java.perde.uyelik.mapper.TerziMapper;
import com.java.perde.uyelik.repository.CalisanRepository;
import com.java.perde.uyelik.repository.DavetKoduRepository;
import com.java.perde.uyelik.repository.DukkanRepository;
import com.java.perde.uyelik.service.KayitService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

/** Kayıt iş mantığı: dükkan oluşturma, davet koduyla katılma, terzi kaydı. */
@Service
@RequiredArgsConstructor // Lombok: final alanlar için constructor üretir; Spring bağımlılıkları buradan verir
public class KayitServiceImpl implements KayitService {

    // Kodun yanlış, süresi dolmuş, kullanılmış ya da başka türde olması aynı mesajla bildirilir (kod tahminine ipucu verilmez).
    private static final String GECERSIZ_KOD = "Davet kodu geçersiz veya süresi dolmuş";

    private final DukkanRepository dukkanRepository;
    private final CalisanRepository calisanRepository;
    private final DavetKoduRepository davetKoduRepository;
    private final PatronMapper patronMapper;
    private final ElemanMapper elemanMapper;
    private final TerziMapper terziMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional // Metot tek bir veritabanı işlemidir: hata olursa yapılan tüm kayıtlar geri alınır
    public PatronResponse dukkanOlustur(DukkanOlusturRequest istek) {
        epostaKontrolEt(istek.eposta());

        Dukkan dukkan = dukkanRepository.save(patronMapper.dukkanOlustur(istek));
        String sifreHash = passwordEncoder.encode(istek.sifre());
        Patron patron = patronMapper.patronOlustur(istek, dukkan, sifreHash);
        calisanRepository.save(patron);

        return patronMapper.cevabaCevir(patron);
    }

    @Override
    @Transactional
    public ElemanResponse elemanKatil(KatilRequest istek) {
        epostaKontrolEt(istek.eposta());

        String kod = istek.kod().trim().toUpperCase(Locale.ROOT); // Küçük harfle yazılsa da kabul edilir
        DavetKodu davetKodu = davetKoduRepository.findByKod(kod)
                .filter(d -> d.getTur() == DavetTuru.ELEMAN)
                .orElseThrow(() -> new IsKuraliException(GECERSIZ_KOD));

        // Kodu tek hamlede "kullanıldı" yapar; aynı anda iki kişi aynı kodu denerse sadece biri başarılı olur.
        if (davetKoduRepository.kullanildiIsaretle(davetKodu.getId(), Instant.now()) == 0) {
            throw new IsKuraliException(GECERSIZ_KOD);
        }

        String sifreHash = passwordEncoder.encode(istek.sifre());
        Eleman eleman = elemanMapper.elemanOlustur(istek, davetKodu.getDukkan(), sifreHash, davetKodu.getYetkiler());
        calisanRepository.save(eleman);

        return elemanMapper.cevabaCevir(eleman);
    }

    @Override
    @Transactional
    public TerziResponse terziKayit(TerziKayitRequest istek) {
        epostaKontrolEt(istek.eposta());

        String sifreHash = passwordEncoder.encode(istek.sifre());
        Terzi terzi = terziMapper.terziOlustur(istek, sifreHash);
        calisanRepository.save(terzi);

        return terziMapper.cevabaCevir(terzi);
    }

    // Patron, eleman ve terzi aynı tabloda (calisan) e-postayla ayrılır; e-posta tüm rollerde benzersizdir.
    private void epostaKontrolEt(String eposta) {
        if (calisanRepository.existsByEposta(eposta)) {
            throw new IsKuraliException("Bu e-posta adresiyle zaten bir kayıt var");
        }
    }

}
