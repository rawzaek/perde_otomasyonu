package com.java.perde.bildirim.service.impl;

import com.java.perde.bildirim.dto.response.HareketResponse;
import com.java.perde.bildirim.dto.response.HareketSayfasiResponse;
import com.java.perde.uyelik.entity.Kullanici;
import org.springframework.data.domain.Limit;
import java.util.List;
import com.java.perde.bildirim.entity.SistemHareketi;
import com.java.perde.bildirim.repository.SistemHareketiRepository;
import com.java.perde.bildirim.service.SistemHareketiService;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.service.CalisanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Sistem hareketlerini kaydeder. */
@Service
@RequiredArgsConstructor
public class SistemHareketiServiceImpl implements SistemHareketiService {

    private static final Limit SAYFA = Limit.of(30);

    private final SistemHareketiRepository hareketRepository;
    private final CalisanService calisanService;

    @Override
    @Transactional
    public void kaydet(Dukkan dukkan, Long yapanId, Siparis siparis, String aciklama) {
        SistemHareketi hareket = new SistemHareketi();
        hareket.setDukkan(dukkan);
        hareket.setYapan(yapanId == null ? null : calisanService.calisanGetir(yapanId));
        hareket.setSiparis(siparis);
        hareket.setAciklama(aciklama);
        hareketRepository.save(hareket);
    }

    @Override
    @Transactional(readOnly = true) // Kişi ve sipariş LAZY: işlem içinde okunur
    public HareketSayfasiResponse listele(Long dukkanId, Long oncekiId) {
        List<SistemHareketi> hareketler = hareketRepository.findByDukkanIdAndIdLessThanOrderByIdDesc(
                dukkanId, oncekiId == null ? Long.MAX_VALUE : oncekiId, SAYFA);
        // Sayfa dolduysa daha eskisi olabilir
        return new HareketSayfasiResponse(hareketler.stream().map(this::cevabaCevir).toList(),
                hareketler.size() == SAYFA.max());
    }

    private HareketResponse cevabaCevir(SistemHareketi hareket) {
        Siparis siparis = hareket.getSiparis();
        return new HareketResponse(hareket.getId(), adSoyad(hareket.getYapan()), hareket.getAciklama(),
                siparis == null ? null : siparis.getId(),
                siparis == null ? null : adSoyad(siparis.getMusteri()), hareket.getOlusturulmaZamani());
    }

    private static String adSoyad(Kullanici kisi) {
        return kisi == null ? null : kisi.getAd() + " " + kisi.getSoyad();
    }

}
