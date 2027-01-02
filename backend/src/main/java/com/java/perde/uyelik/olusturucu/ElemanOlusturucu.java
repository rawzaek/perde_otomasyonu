package com.java.perde.uyelik.olusturucu;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.uyelik.dto.request.KatilRequest;
import com.java.perde.uyelik.entity.DavetKodu;
import com.java.perde.uyelik.entity.Eleman;
import com.java.perde.uyelik.enums.DavetTuru;
import com.java.perde.uyelik.repository.CalisanRepository;
import com.java.perde.uyelik.repository.DavetKoduRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashSet;
import java.util.Locale;

/** Eleman oluşturur: davet kodunu kullanır, dükkanı ve yetkileri koddan alır. */
@Component
public class ElemanOlusturucu extends CalisanOlusturucu<KatilRequest, Eleman> {

    // Kodun yanlış, süresi dolmuş, kullanılmış ya da başka türde olması aynı mesajla bildirilir (kod tahminine ipucu verilmez).
    private static final String GECERSIZ_KOD = "Davet kodu geçersiz veya süresi dolmuş";

    private final DavetKoduRepository davetKoduRepository;

    public ElemanOlusturucu(CalisanRepository calisanRepository, PasswordEncoder passwordEncoder,
                            DavetKoduRepository davetKoduRepository) {
        super(calisanRepository, passwordEncoder);
        this.davetKoduRepository = davetKoduRepository;
    }

    @Override
    protected Eleman calisanOlustur(KatilRequest istek) {
        DavetKodu davetKodu = davetKodunuKullan(istek.kod());

        Eleman eleman = new Eleman();
        eleman.setDukkan(davetKodu.getDukkan());
        // Yetkiler davet kodundan kopyalanır; koddaki liste sonradan değişse de eleman etkilenmez.
        eleman.setYetkiler(new HashSet<>(davetKodu.getYetkiler()));
        return eleman;
    }

    private DavetKodu davetKodunuKullan(String girilenKod) {
        String kod = girilenKod.trim().toUpperCase(Locale.ROOT); // Küçük harfle yazılsa da kabul edilir
        DavetKodu davetKodu = davetKoduRepository.findByKod(kod)
                .filter(d -> d.getTur() == DavetTuru.ELEMAN)
                .orElseThrow(() -> new IsKuraliException(GECERSIZ_KOD));

        // Kodu tek hamlede "kullanıldı" yapar; aynı anda iki kişi aynı kodu denerse sadece biri başarılı olur.
        if (davetKoduRepository.kullanildiIsaretle(davetKodu.getId(), Instant.now()) == 0) {
            throw new IsKuraliException(GECERSIZ_KOD);
        }
        return davetKodu;
    }

}
