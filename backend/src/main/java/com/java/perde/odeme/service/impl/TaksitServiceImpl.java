package com.java.perde.odeme.service.impl;

import com.java.perde.odeme.dto.request.TaksitPlaniRequest;
import com.java.perde.odeme.dto.request.TaksitSecenegiRequest;
import com.java.perde.odeme.dto.response.OdemeOzetiResponse;
import com.java.perde.odeme.dto.response.TaksitSecenegiResponse;
import com.java.perde.odeme.dto.response.TaksitTakipResponse;
import com.java.perde.odeme.entity.Taksit;
import com.java.perde.odeme.entity.TaksitPlani;
import com.java.perde.odeme.entity.TaksitSecenegi;
import com.java.perde.odeme.enums.OdemeDurumu;
import com.java.perde.odeme.enums.TaksitDurumu;
import com.java.perde.odeme.mapper.OdemeMapper;
import com.java.perde.odeme.repository.OdemeRepository;
import com.java.perde.odeme.repository.TaksitPlaniRepository;
import com.java.perde.odeme.repository.TaksitRepository;
import com.java.perde.odeme.repository.TaksitSecenegiRepository;
import com.java.perde.odeme.service.OdemeService;
import com.java.perde.odeme.service.TaksitService;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.ortak.zaman.Tarih;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.uyelik.repository.DukkanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Taksit seçenekleri ve taksit planı iş mantığı. */
@Service
@RequiredArgsConstructor
public class TaksitServiceImpl implements TaksitService {

    private final TaksitSecenegiRepository taksitSecenegiRepository;
    private final TaksitPlaniRepository taksitPlaniRepository;
    private final TaksitRepository taksitRepository;
    private final OdemeRepository odemeRepository;
    private final OdemeMapper odemeMapper;
    private final OdemeService odemeService;
    private final DukkanRepository dukkanRepository;

    // ------------------------------------------------------------------ Taksit seçenekleri

    @Override
    @Transactional(readOnly = true)
    public List<TaksitSecenegiResponse> secenekleriListele(Long dukkanId) {
        return taksitSecenegiRepository.findByDukkanIdOrderByTaksitSayisiAscIdAsc(dukkanId).stream()
                .map(odemeMapper::secenekCevabi)
                .toList();
    }

    @Override
    @Transactional
    public TaksitSecenegiResponse secenekEkle(Long dukkanId, TaksitSecenegiRequest istek) {
        TaksitSecenegi secenek = new TaksitSecenegi();
        secenek.setDukkan(dukkanRepository.getReferenceById(dukkanId)); // Sadece id'den bağlantı kurar
        secenegeYaz(secenek, istek);
        return odemeMapper.secenekCevabi(taksitSecenegiRepository.save(secenek));
    }

    @Override
    @Transactional
    public TaksitSecenegiResponse secenekGuncelle(Long dukkanId, Long secenekId, TaksitSecenegiRequest istek) {
        TaksitSecenegi secenek = secenekBul(dukkanId, secenekId);
        secenegeYaz(secenek, istek);
        return odemeMapper.secenekCevabi(secenek);
    }

    private static void secenegeYaz(TaksitSecenegi secenek, TaksitSecenegiRequest istek) {
        secenek.setAd(istek.ad().trim());
        secenek.setTaksitSayisi(istek.taksitSayisi());
        secenek.setVadeFarkiOrani(istek.vadeFarkiOrani());
        secenek.setAktif(istek.aktif());
    }

    private TaksitSecenegi secenekBul(Long dukkanId, Long secenekId) {
        return taksitSecenegiRepository.findByIdAndDukkanId(secenekId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Taksit seçeneği bulunamadı"));
    }

    // ------------------------------------------------------------------ Taksit planı

    @Override
    @Transactional
    public OdemeOzetiResponse planOlustur(Long dukkanId, Long siparisId, TaksitPlaniRequest istek) {
        Siparis siparis = siparisiKilitle(dukkanId, siparisId);
        TaksitSecenegi secenek = secenekBul(dukkanId, istek.taksitSecenegiId());
        if (!secenek.isAktif()) {
            throw new IsKuraliException("Bu taksit seçeneği artık kullanılmıyor");
        }
        if (istek.ilkVadeTarihi().isBefore(Tarih.bugun())) {
            throw new IsKuraliException("İlk vade tarihi geçmişte olamaz");
        }
        if (taksitPlaniRepository.findBySiparisId(siparisId).isPresent()) {
            throw new IsKuraliException("Bu siparişin zaten bir taksit planı var");
        }
        // Kalem eklenip çıkarılabiliyorsa fiyat daha değişebilir; plan ölçülerden sonra yapılır
        if (siparis.getTahminiUcret() == null || siparis.kalemDegistirilebilir()) {
            throw new IsKuraliException("Taksit planı, ölçüler tamamlanıp sipariş müşteri onayına geçince yapılabilir");
        }
        if (odemeRepository.toplam(siparisId, OdemeDurumu.TEYIT_BEKLIYOR).signum() > 0) {
            throw new IsKuraliException("Önce teyit bekleyen IBAN ödemesi sonuçlandırılmalı");
        }
        BigDecimal kalan = siparis.getTahminiUcret().subtract(odemeRepository.toplam(siparisId, OdemeDurumu.ONAYLANDI));
        if (kalan.signum() <= 0) {
            throw new IsKuraliException("Bu siparişte taksitlendirilecek borç kalmadı");
        }

        TaksitPlani plan = new TaksitPlani();
        plan.setSiparis(siparis);
        plan.setSecenekAd(secenek.getAd());
        plan.setTaksitSayisi(secenek.getTaksitSayisi());
        plan.setVadeFarkiOrani(secenek.getVadeFarkiOrani());
        plan.setSiparisTutari(siparis.getTahminiUcret());
        plan.setAnapara(kalan);
        plan.setVadeFarki(TaksitHesaplayici.yuzde(kalan, secenek.getVadeFarkiOrani()));
        taksitPlaniRepository.save(plan);

        List<BigDecimal> tutarlar = TaksitHesaplayici.bol(kalan.add(plan.getVadeFarki()), plan.getTaksitSayisi());
        List<Taksit> taksitler = new ArrayList<>();
        for (int i = 0; i < tutarlar.size(); i++) {
            Taksit taksit = new Taksit();
            taksit.setPlan(plan);
            taksit.setTaksitNo(i + 1);
            taksit.setTutar(tutarlar.get(i));
            taksit.setVadeTarihi(istek.ilkVadeTarihi().plusMonths(i));
            taksitler.add(taksit);
        }
        taksitRepository.saveAll(taksitler);
        return odemeService.ozet(dukkanId, siparisId);
    }

    @Override
    @Transactional
    public OdemeOzetiResponse planSil(Long dukkanId, Long siparisId) {
        siparisiKilitle(dukkanId, siparisId);
        TaksitPlani plan = taksitPlaniRepository.findBySiparisId(siparisId)
                .orElseThrow(() -> new KayitBulunamadiException("Taksit planı bulunamadı"));
        List<Taksit> taksitler = taksitRepository.findByPlanIdOrderByTaksitNo(plan.getId());
        if (taksitler.stream().anyMatch(t -> t.getDurum() != TaksitDurumu.BEKLIYOR)) {
            throw new IsKuraliException("Tahsil edilmiş ya da teyit bekleyen taksit var, plan kaldırılamaz");
        }
        odemeRepository.taksitBaglantisiniKaldir(plan.getId());
        taksitRepository.deleteAll(taksitler);
        taksitPlaniRepository.delete(plan);
        return odemeService.ozet(dukkanId, siparisId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaksitTakipResponse> odenmemisTaksitler(Long dukkanId) {
        Map<Long, BigDecimal> kalanBorclar = new HashMap<>(); // siparisId -> kalan (aynı sipariş için bir kez hesaplanır)
        List<TaksitTakipResponse> sonuc = new ArrayList<>();
        for (Taksit taksit : taksitRepository
                .findByPlanSiparisDukkanIdAndDurumNotOrderByVadeTarihiAscIdAsc(dukkanId, TaksitDurumu.ODENDI)) {
            TaksitPlani plan = taksit.getPlan();
            Siparis siparis = plan.getSiparis();
            BigDecimal kalan = kalanBorclar.computeIfAbsent(siparis.getId(), id -> siparis.getTahminiUcret()
                    .add(plan.getVadeFarki())
                    .subtract(odemeRepository.toplam(id, OdemeDurumu.ONAYLANDI)));
            sonuc.add(odemeMapper.takipCevabi(taksit, kalan));
        }
        return sonuc;
    }

    private Siparis siparisiKilitle(Long dukkanId, Long siparisId) {
        return odemeRepository.siparisiKilitle(siparisId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Sipariş bulunamadı"));
    }

}
