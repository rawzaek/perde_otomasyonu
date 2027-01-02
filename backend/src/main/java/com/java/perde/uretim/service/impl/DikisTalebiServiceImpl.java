package com.java.perde.uretim.service.impl;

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
import com.java.perde.uretim.olay.DikisTalebiGeriCekildi;
import com.java.perde.uretim.olay.DikisTalebiGonderildi;
import com.java.perde.uretim.olay.DikisTalebiKabulEdildi;
import com.java.perde.uretim.olay.DikisTalebiTamamlandi;
import com.java.perde.uretim.repository.DikisTalebiRepository;
import com.java.perde.uretim.repository.TerziFiyatListesiRepository;
import com.java.perde.uretim.service.DikisTalebiService;
import com.java.perde.uretim.ucret.TerziUcretHesabi;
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
        List<SiparisKalemiResponse> dikilecekler = siparisService.detay(dukkanId, true, siparisId).kalemler().stream()
                .filter(SiparisKalemiResponse::terziyeGider)
                .toList();
        if (dikilecekler.isEmpty()) {
            throw new IsKuraliException("Siparişte terziye gidecek kumaşlı ürün yok");
        }
        BigDecimal metre = dikilecekler.stream()
                .map(SiparisKalemiResponse::kumasMetresi)
                .filter(Objects::nonNull) // Tadilatta kumaş metresi yoktur
                .reduce(BigDecimal.ZERO, BigDecimal::add);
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
                talep.getId(), siparisId, dukkanId, secilenler.stream().map(Terzi::getId).toList(), siparis.isTadilat()));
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
        DikisTalebi talep = talepRepository.gecerliTalep(siparisId)
                .orElseThrow(() -> new KayitBulunamadiException("Dikiş talebi bulunamadı"));
        talep.geriCek(); // Terzi işi aldıysa burada 400 fırlar, olay yayınlanmaz
        olayYayinlayici.publishEvent(new DikisTalebiGeriCekildi(talep.getId(), siparisId, dukkanId,
                talep.getTerziler().stream().map(Terzi::getId).toList(), talep.getSiparis().isTadilat()));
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
                .map(t -> terziCevabi(t, listeler))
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
        List<TerziFiyatListesi> listeler = fiyatListesiRepository.findByTerziId(terziId);
        TerziUcretHesabi hesap = ucretHesabi(talep, siparisDetayi(talep), listeler);
        if (!hesap.eksikFiyatlar().isEmpty()) {
            throw new IsKuraliException("Önce bu dükkan için fiyatınızı girin: " + String.join(", ", hesap.eksikFiyatlar()));
        }
        talep.kabulEt(terzi, hesap.birimFiyat(), hesap.ucret());
        try {
            talepRepository.flush(); // Yazma şimdi yapılsın ki aynı anda başkası aldıysa burada anlaşılsın (@Version)
        } catch (OptimisticLockingFailureException e) {
            throw baskasiAldi();
        }
        olayYayinlayici.publishEvent(new DikisTalebiKabulEdildi(
                talepId, talep.getSiparis().getId(), talep.getSiparis().getDukkan().getId(), terziId));
        return terziCevabi(talep, listeler);
    }

    @Override
    @Transactional
    public DikisIsiResponse tamamla(Long terziId, Long talepId) {
        DikisTalebi talep = talepRepository.terziyeGonderilen(talepId, terziId)
                .filter(t -> t.getKabulEden() == null || t.getKabulEden().getId().equals(terziId))
                .orElseThrow(DikisTalebiServiceImpl::isYok);
        talep.tamamla();
        olayYayinlayici.publishEvent(new DikisTalebiTamamlandi(
                talepId, talep.getSiparis().getId(), talep.getSiparis().getDukkan().getId(), terziId));
        return terziCevabi(talep, List.of()); // Ücret kabulde sabitlendi, listeye bakılmaz
    }

    // ------------------------------------------------------------------ Yardımcılar

    private DikisIsiResponse terziCevabi(DikisTalebi talep, List<TerziFiyatListesi> listeler) {
        SiparisResponse siparis = siparisDetayi(talep);
        return talepMapper.terziCevabi(talep, siparis, ucretHesabi(talep, siparis, listeler));
    }

    private SiparisResponse siparisDetayi(DikisTalebi talep) {
        return siparisService.detay(talep.getSiparis().getDukkan().getId(), true, talep.getSiparis().getId());
    }

    // İş alındıysa sabitlenen ücret; alınmadıysa terzinin, talebin dükkanına özel listesindeki fiyatlarla
    private static TerziUcretHesabi ucretHesabi(DikisTalebi talep, SiparisResponse siparis, List<TerziFiyatListesi> listeler) {
        if (talep.getKabulEden() != null) {
            return new TerziUcretHesabi(talep.getBirimFiyat(), talep.getUcret(), List.of());
        }
        Long dukkanId = talep.getSiparis().getDukkan().getId();
        Optional<TerziFiyatListesi> liste = listeler.stream()
                .filter(l -> l.getDukkan() != null && l.getDukkan().getId().equals(dukkanId))
                .findFirst();
        return TerziUcretHesabi.hesapla(liste, siparis, talep.getKumasMetresi());
    }

    private static KayitBulunamadiException isYok() {
        return new KayitBulunamadiException("Dikiş işi bulunamadı");
    }

    private static IsKuraliException baskasiAldi() {
        return new IsKuraliException("Bu iş artık açık değil: başka terzi aldı ya da dükkan geri çekti");
    }

}
