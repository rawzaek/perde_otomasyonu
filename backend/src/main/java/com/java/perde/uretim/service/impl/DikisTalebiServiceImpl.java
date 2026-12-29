package com.java.perde.uretim.service.impl;

import com.java.perde.katalog.enums.UrunAilesi;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.siparis.dto.response.SiparisKalemiResponse;
import com.java.perde.siparis.dto.response.SiparisResponse;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.service.SiparisService;
import com.java.perde.uretim.dto.request.DikisTalebiRequest;
import com.java.perde.uretim.dto.response.DikisIsiResponse;
import com.java.perde.uretim.dto.response.DikisTalebiResponse;
import com.java.perde.uretim.entity.DikisTalebi;
import com.java.perde.uretim.entity.TerziFiyatListesi;
import com.java.perde.uretim.mapper.DikisTalebiMapper;
import com.java.perde.uretim.olay.DikisTalebiGonderildi;
import com.java.perde.uretim.olay.DikisTalebiKabulEdildi;
import com.java.perde.uretim.repository.DikisTalebiRepository;
import com.java.perde.uretim.repository.TerziFiyatListesiRepository;
import com.java.perde.uretim.service.DikisTalebiService;
import com.java.perde.uyelik.entity.Terzi;
import com.java.perde.uyelik.service.TerziDukkanService;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Dikiş talebi iş mantığı. Hangi durumda ne yapılabileceği burada değil, uretim.durum sınıflarındadır (State). */
@Service
@RequiredArgsConstructor
public class DikisTalebiServiceImpl implements DikisTalebiService {

    private final DikisTalebiRepository talepRepository;
    private final TerziFiyatListesiRepository fiyatListesiRepository;
    private final DikisTalebiMapper talepMapper;
    private final ApplicationEventPublisher olayYayinlayici;

    // Diğer modüllerin servisleri
    private final SiparisService siparisService;
    private final TerziDukkanService terziDukkanService;

    // ------------------------------------------------------------------ Dükkan

    @Override
    @Transactional
    public DikisTalebiResponse gonder(Long dukkanId, Long siparisId, DikisTalebiRequest istek) {
        // Sipariş kilitlenir: aynı anda ikinci bir talep açılamaz, sipariş ilerletilip iptal edilemez
        Siparis siparis = siparisService.dukkaninSiparisiniKilitle(dukkanId, siparisId);
        if (siparis.getDurum() != SiparisDurumKodu.HAZIRLANIYOR) {
            throw new IsKuraliException("Dikiş talebi sadece Hazırlanıyor durumundaki sipariş için gönderilebilir");
        }
        if (talepRepository.gecerliTalep(siparisId).isPresent()) {
            throw new IsKuraliException("Bu siparişin dikişi zaten terziye gönderilmiş");
        }
        BigDecimal metre = siparisService.detay(dukkanId, true, siparisId).kalemler().stream()
                .filter(k -> k.aile() == UrunAilesi.KUMASLI)
                .map(SiparisKalemiResponse::kumasMetresi)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (metre.signum() == 0) {
            throw new IsKuraliException("Siparişte dikilecek kumaşlı ürün yok");
        }
        List<Terzi> secilenler = terziDukkanService.dukkaninTerzileri(dukkanId).stream()
                .filter(t -> istek.terziIdler().contains(t.getId()))
                .toList();
        if (secilenler.size() != istek.terziIdler().size()) {
            throw new KayitBulunamadiException("Seçilen terzi bu dükkana bağlı değil");
        }

        DikisTalebi talep = new DikisTalebi();
        talep.setSiparis(siparis);
        talep.setKumasMetresi(metre);
        talep.setTerziler(new HashSet<>(secilenler));
        talepRepository.save(talep);
        olayYayinlayici.publishEvent(new DikisTalebiGonderildi(
                talep.getId(), siparisId, dukkanId, secilenler.stream().map(Terzi::getId).toList()));
        return talepMapper.dukkanCevabi(talep, true);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DikisTalebiResponse> siparisinTalebi(Long dukkanId, Long siparisId, boolean ucretGorunur) {
        siparisService.dukkaninSiparisiniGetir(dukkanId, siparisId); // Başka dükkanınsa burada 404
        return talepRepository.gecerliTalep(siparisId).map(t -> talepMapper.dukkanCevabi(t, ucretGorunur));
    }

    @Override
    @Transactional
    public void geriCek(Long dukkanId, Long siparisId) {
        siparisService.dukkaninSiparisiniKilitle(dukkanId, siparisId);
        talepRepository.gecerliTalep(siparisId)
                .orElseThrow(() -> new KayitBulunamadiException("Dikiş talebi bulunamadı"))
                .geriCek();
    }

    @Override
    @Transactional
    public void siparisIptalEdildi(Long siparisId) {
        talepRepository.bitmemisTalep(siparisId).ifPresent(DikisTalebi::siparisIptalEdildi);
    }

    // ------------------------------------------------------------------ Terzi

    @Override
    @Transactional(readOnly = true)
    public List<DikisIsiResponse> terzininIsleri(Long terziId) {
        List<TerziFiyatListesi> listeler = fiyatListesiRepository.findByTerziId(terziId);
        return talepRepository.terzininIsleri(terziId).stream()
                .map(t -> terziCevabi(t, dikisFiyati(listeler, t).orElse(null)))
                .toList();
    }

    @Override
    @Transactional
    public DikisIsiResponse kabulEt(Long terziId, Long talepId) {
        DikisTalebi talep = talepRepository.terziyeGonderilen(talepId, terziId).orElseThrow(DikisTalebiServiceImpl::isYok);
        Terzi terzi = talep.getTerziler().stream().filter(t -> t.getId().equals(terziId)).findFirst().orElseThrow();
        if (talep.getKabulEden() != null && !talep.getKabulEden().getId().equals(terziId)) {
            throw baskasiAldi();
        }
        BigDecimal fiyat = dikisFiyati(fiyatListesiRepository.findByTerziId(terziId), talep)
                .orElseThrow(() -> new IsKuraliException("Önce bu dükkan için metre başı \"Dikiş\" fiyatınızı girin"));
        talep.kabulEt(terzi, fiyat);
        try {
            talepRepository.flush(); // Yazma şimdi yapılsın ki aynı anda başkası aldıysa burada anlaşılsın (@Version)
        } catch (OptimisticLockingFailureException e) {
            throw baskasiAldi();
        }
        olayYayinlayici.publishEvent(new DikisTalebiKabulEdildi(
                talepId, talep.getSiparis().getId(), talep.getSiparis().getDukkan().getId(), terziId));
        return terziCevabi(talep, fiyat);
    }

    @Override
    @Transactional
    public DikisIsiResponse tamamla(Long terziId, Long talepId) {
        DikisTalebi talep = talepRepository.terziyeGonderilen(talepId, terziId)
                .filter(t -> t.getKabulEden() == null || t.getKabulEden().getId().equals(terziId))
                .orElseThrow(DikisTalebiServiceImpl::isYok);
        talep.tamamla();
        return terziCevabi(talep, null);
    }

    // ------------------------------------------------------------------ Yardımcılar

    private DikisIsiResponse terziCevabi(DikisTalebi talep, BigDecimal guncelFiyat) {
        Siparis siparis = talep.getSiparis();
        SiparisResponse detay = siparisService.detay(siparis.getDukkan().getId(), true, siparis.getId());
        return talepMapper.terziCevabi(talep, detay, guncelFiyat);
    }

    // Terzinin, talebin dükkanına özel dikiş fiyatı
    private static Optional<BigDecimal> dikisFiyati(List<TerziFiyatListesi> listeler, DikisTalebi talep) {
        Long dukkanId = talep.getSiparis().getDukkan().getId();
        return listeler.stream()
                .filter(l -> l.getDukkan() != null && l.getDukkan().getId().equals(dukkanId))
                .findFirst()
                .flatMap(TerziFiyatListesi::dikisFiyati);
    }

    private static KayitBulunamadiException isYok() {
        return new KayitBulunamadiException("Dikiş işi bulunamadı");
    }

    private static IsKuraliException baskasiAldi() {
        return new IsKuraliException("Bu iş artık açık değil: başka terzi aldı ya da dükkan geri çekti");
    }

}
