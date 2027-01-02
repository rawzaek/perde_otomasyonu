package com.java.perde.siparis.service.impl;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.dto.response.SahaIsiResponse;
import com.java.perde.siparis.entity.SahaIsi;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SahaIsiTuru;
import com.java.perde.siparis.mapper.SiparisMapper;
import com.java.perde.siparis.olay.RandevuVerildi;
import com.java.perde.siparis.olay.SahaIsiVerildi;
import com.java.perde.siparis.repository.SahaIsiRepository;
import com.java.perde.siparis.service.SahaIsiService;
import com.java.perde.siparis.service.SiparisService;
import com.java.perde.uyelik.entity.Calisan;
import com.java.perde.uyelik.entity.Eleman;
import com.java.perde.uyelik.service.CalisanService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/** Ölçü ve montaj işlerinin randevusu ve gideni. Hangi durumda hangi işin olduğunu durum sınıfları söyler (State). */
@Service
@RequiredArgsConstructor
public class SahaIsiServiceImpl implements SahaIsiService {

    private final SahaIsiRepository sahaIsiRepository;
    private final SiparisService siparisService;
    private final CalisanService calisanService;
    private final SiparisMapper siparisMapper;
    private final ApplicationEventPublisher olayYayinlayici;

    @Override
    @Transactional
    public SahaIsiResponse randevuVer(Long dukkanId, Long siparisId, SahaIsiTuru tur, Instant zaman) {
        SahaIsi is = isiKilitle(dukkanId, siparisId, tur);
        Instant onceki = is.getRandevuZamani();
        is.setRandevuZamani(zaman);
        if (zaman != null && !zaman.equals(onceki)) {
            olayYayinlayici.publishEvent(new RandevuVerildi(siparisId, dukkanId, tur, zaman, onceki != null));
        }
        return siparisMapper.sahaIsiCevabi(is);
    }

    @Override
    @Transactional
    public SahaIsiResponse ustlen(Long dukkanId, Long calisanId, Long siparisId, SahaIsiTuru tur) {
        SahaIsi is = isiKilitle(dukkanId, siparisId, tur);
        // Ölçüyü giren belliyse iş zaten onundur: başkası üstlenirse onu kendi ölçüsünden kilitlerdi
        Calisan olcuyuAlan = is.getSiparis().getOlcuyuAlan();
        if (tur == SahaIsiTuru.OLCU && olcuyuAlan != null && !olcuyuAlan.getId().equals(calisanId)) {
            throw new IsKuraliException("Bu siparişin ölçüsünü " + adSoyad(olcuyuAlan) + " aldı");
        }
        is.ustlen(gidebilecekCalisan(dukkanId, calisanId, tur));
        return siparisMapper.sahaIsiCevabi(is);
    }

    @Override
    @Transactional
    public SahaIsiResponse gideniSec(Long dukkanId, Long siparisId, SahaIsiTuru tur, Long calisanId) {
        SahaIsi is = isiKilitle(dukkanId, siparisId, tur);
        Calisan onceki = is.getGiden();
        is.setGiden(gidebilecekCalisan(dukkanId, calisanId, tur));
        if (onceki == null || !onceki.getId().equals(calisanId)) { // Aynı kişi yeniden seçilirse tekrar haber verilmez
            olayYayinlayici.publishEvent(new SahaIsiVerildi(siparisId, dukkanId, tur, calisanId, is.getRandevuZamani()));
        }
        return siparisMapper.sahaIsiCevabi(is);
    }

    @Override
    @Transactional
    public SahaIsiResponse birak(Long dukkanId, Long calisanId, boolean patron, Long siparisId, SahaIsiTuru tur) {
        SahaIsi is = isiKilitle(dukkanId, siparisId, tur);
        if (is.getGiden() == null) {
            throw new IsKuraliException("Bu işi alan kimse yok");
        }
        if (!patron && !is.getGiden().getId().equals(calisanId)) {
            throw new AccessDeniedException("İşi sadece giden kişi ya da patron bırakabilir"); // 403
        }
        is.setGiden(null);
        return siparisMapper.sahaIsiCevabi(is);
    }

    // Siparişi kilitler (aynı anda iki kişi alamaz, sipariş bu sırada ilerletilemez) ve şu anki işini getirir.
    // İşin kaydı yoksa açar.
    private SahaIsi isiKilitle(Long dukkanId, Long siparisId, SahaIsiTuru tur) {
        Siparis siparis = siparisService.dukkaninSiparisiniKilitle(dukkanId, siparisId);
        if (siparis.sahaIsiTuru() != tur) {
            throw new IsKuraliException("Sipariş şu an " + tur.getAd() + " beklemiyor, sayfayı yenileyin");
        }
        return sahaIsiRepository.findBySiparisIdAndTur(siparisId, tur).orElseGet(() -> {
            SahaIsi yeni = new SahaIsi();
            yeni.setSiparis(siparis);
            yeni.setTur(tur);
            return sahaIsiRepository.save(yeni);
        });
    }

    // Patron her işe gidebilir. Elemanın girişi açık olmalı ve o işin yetkisi bulunmalı.
    private Calisan gidebilecekCalisan(Long dukkanId, Long calisanId, SahaIsiTuru tur) {
        Calisan calisan = calisanService.dukkaninCalisaniniGetir(dukkanId, calisanId);
        if (calisan instanceof Eleman eleman
                && !(eleman.isAktif() && eleman.getYetkiler().contains(tur.getGerekenYetki()))) {
            throw new IsKuraliException(adSoyad(eleman) + " gidemez: girişi kapalı ya da " + tur.getAd() + " yetkisi yok");
        }
        return calisan;
    }

    private static String adSoyad(Calisan calisan) {
        return calisan.getAd() + " " + calisan.getSoyad();
    }

}
