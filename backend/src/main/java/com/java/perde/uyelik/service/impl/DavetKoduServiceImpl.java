package com.java.perde.uyelik.service.impl;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.uyelik.dto.request.DavetKoduOlusturRequest;
import com.java.perde.uyelik.dto.response.DavetKoduResponse;
import com.java.perde.uyelik.entity.DavetKodu;
import com.java.perde.uyelik.enums.DavetTuru;
import com.java.perde.uyelik.enums.Yetki;
import com.java.perde.uyelik.mapper.DavetKoduMapper;
import com.java.perde.uyelik.repository.DavetKoduRepository;
import com.java.perde.uyelik.repository.DukkanRepository;
import com.java.perde.uyelik.service.DavetKoduService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Davet kodu üretir. Kod 8 karakterdir; karışabilen karakterler (0, O, 1, I) kullanılmaz.
 * Geçerlilik süresi davet.sure-saat ayarından gelir.
 */
@Service
@RequiredArgsConstructor
public class DavetKoduServiceImpl implements DavetKoduService {

    private static final String KARAKTERLER = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int KOD_UZUNLUGU = 8;

    private final SecureRandom rastgele = new SecureRandom(); // Tahmin edilemeyen rastgelelik için (Random yetmez)
    private final DavetKoduRepository davetKoduRepository;
    private final DukkanRepository dukkanRepository;
    private final DavetKoduMapper davetKoduMapper;

    @Value("${davet.sure-saat}")
    private long sureSaat;

    @Override
    @Transactional
    public DavetKoduResponse olustur(Long dukkanId, DavetKoduOlusturRequest istek) {
        Set<Yetki> yetkiler = istek.yetkiler() == null ? Set.of() : istek.yetkiler();
        if (istek.tur() == DavetTuru.TERZI && !yetkiler.isEmpty()) {
            throw new IsKuraliException("Terzi davet kodunda yetki verilemez");
        }

        DavetKodu davetKodu = new DavetKodu();
        davetKodu.setKod(benzersizKodUret());
        davetKodu.setTur(istek.tur());
        davetKodu.setDukkan(dukkanRepository.getReferenceById(dukkanId)); // Sadece id'den bağlantı kurar, dükkanı sorguyla yüklemez
        davetKodu.setGecerlilikBitisi(Instant.now().plus(sureSaat, ChronoUnit.HOURS));
        davetKodu.setYetkiler(new HashSet<>(yetkiler));
        davetKoduRepository.save(davetKodu);

        return davetKoduMapper.cevabaCevir(davetKodu);
    }

    @Override
    @Transactional(readOnly = true) // Yetkiler LAZY: işlem içinde okunur
    public List<DavetKoduResponse> listele(Long dukkanId) {
        return davetKoduRepository.findByDukkanIdOrderByIdDesc(dukkanId).stream()
                .map(davetKoduMapper::cevabaCevir)
                .toList();
    }

    @Override
    @Transactional
    public DavetKoduResponse iptalEt(Long dukkanId, Long davetId) {
        int degisen = davetKoduRepository.iptalEt(davetId, dukkanId);
        DavetKodu davetKodu = davetKoduRepository.findByIdAndDukkanId(davetId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Davet kodu bulunamadı"));
        if (degisen == 0) {
            throw new IsKuraliException("Kullanılmış ya da iptal edilmiş kod iptal edilemez");
        }
        return davetKoduMapper.cevabaCevir(davetKodu);
    }

    // Aynı kod daha önce üretilmişse yenisini dener.
    private String benzersizKodUret() {
        String kod;
        do {
            StringBuilder sb = new StringBuilder(KOD_UZUNLUGU);
            for (int i = 0; i < KOD_UZUNLUGU; i++) {
                sb.append(KARAKTERLER.charAt(rastgele.nextInt(KARAKTERLER.length())));
            }
            kod = sb.toString();
        } while (davetKoduRepository.existsByKod(kod));
        return kod;
    }

}
