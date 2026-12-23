package com.java.perde.finans.service.impl;

import com.java.perde.finans.dto.request.GiderRequest;
import com.java.perde.finans.dto.request.MaasOdemesiRequest;
import com.java.perde.finans.dto.request.MaasRequest;
import com.java.perde.finans.dto.response.FinansRaporuResponse;
import com.java.perde.finans.dto.response.GiderResponse;
import com.java.perde.finans.dto.response.MaasDurumuResponse;
import com.java.perde.finans.dto.response.MaasOdemesiResponse;
import com.java.perde.finans.entity.Gider;
import com.java.perde.finans.entity.Maas;
import com.java.perde.finans.entity.MaasOdemesi;
import com.java.perde.finans.repository.FinansRaporuRepository;
import com.java.perde.finans.repository.GiderRepository;
import com.java.perde.finans.repository.MaasOdemesiRepository;
import com.java.perde.finans.repository.MaasRepository;
import com.java.perde.finans.service.FinansService;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.ortak.zaman.Tarih;
import com.java.perde.uyelik.entity.Eleman;
import com.java.perde.uyelik.repository.DukkanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Gider, maaş ve finans raporu iş mantığı. */
@Service
@RequiredArgsConstructor
public class FinansServiceImpl implements FinansService {

    private static final int KARSILASTIRMA_AY_SAYISI = 6;

    private final GiderRepository giderRepository;
    private final MaasRepository maasRepository;
    private final MaasOdemesiRepository maasOdemesiRepository;
    private final FinansRaporuRepository finansRaporuRepository;
    private final DukkanRepository dukkanRepository;

    // ------------------------------------------------------------------ Giderler

    @Override
    @Transactional(readOnly = true)
    public List<GiderResponse> giderleriListele(Long dukkanId, YearMonth ay) {
        return giderRepository
                .findByDukkanIdAndTarihBetweenOrderByTarihDescIdDesc(dukkanId, ay.atDay(1), ay.atEndOfMonth()).stream()
                .map(FinansServiceImpl::giderCevabi)
                .toList();
    }

    @Override
    @Transactional
    public GiderResponse giderEkle(Long dukkanId, GiderRequest istek) {
        Gider gider = new Gider();
        gider.setDukkan(dukkanRepository.getReferenceById(dukkanId)); // Sadece id'den bağlantı kurar
        gidereYaz(gider, istek);
        return giderCevabi(giderRepository.save(gider));
    }

    @Override
    @Transactional
    public GiderResponse giderGuncelle(Long dukkanId, Long giderId, GiderRequest istek) {
        Gider gider = giderBul(dukkanId, giderId);
        gidereYaz(gider, istek);
        return giderCevabi(gider);
    }

    @Override
    @Transactional
    public void giderSil(Long dukkanId, Long giderId) {
        giderRepository.delete(giderBul(dukkanId, giderId));
    }

    private Gider giderBul(Long dukkanId, Long giderId) {
        return giderRepository.findByIdAndDukkanId(giderId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Gider bulunamadı"));
    }

    private static void gidereYaz(Gider gider, GiderRequest istek) {
        gelecekteOlamaz(istek.tarih());
        gider.setKategori(istek.kategori());
        gider.setTutar(istek.tutar());
        gider.setTarih(istek.tarih());
        gider.setAciklama(bosuNullYap(istek.aciklama()));
    }

    private static GiderResponse giderCevabi(Gider gider) {
        return new GiderResponse(gider.getId(), gider.getKategori(), gider.getTutar(), gider.getTarih(), gider.getAciklama());
    }

    // ------------------------------------------------------------------ Maaşlar

    @Override
    @Transactional(readOnly = true)
    public List<MaasDurumuResponse> maaslariListele(Long dukkanId, YearMonth ay) {
        LocalDate donem = ay.atDay(1);
        // Liste eskiden yeniye sıralı: aynı elemanın sonraki satırı öncekinin üstüne yazılır, geriye geçerli maaş kalır
        Map<Long, BigDecimal> maaslar = new HashMap<>();
        for (Maas maas : maasRepository
                .findByElemanDukkanIdAndBaslangicAyiLessThanEqualOrderByBaslangicAyi(dukkanId, donem)) {
            maaslar.put(maas.getEleman().getId(), maas.getTutar());
        }
        Map<Long, List<MaasOdemesi>> odemeler = new HashMap<>();
        for (MaasOdemesi odeme : maasOdemesiRepository
                .findByElemanDukkanIdAndDonemOrderByOdemeTarihiAscIdAsc(dukkanId, donem)) {
            odemeler.computeIfAbsent(odeme.getEleman().getId(), k -> new ArrayList<>()).add(odeme);
        }

        List<MaasDurumuResponse> sonuc = new ArrayList<>();
        for (Eleman eleman : maasRepository.dukkaninElemanlari(dukkanId)) {
            BigDecimal maas = maaslar.get(eleman.getId());
            List<MaasOdemesi> elemanOdemeleri = odemeler.getOrDefault(eleman.getId(), List.of());
            BigDecimal odenen = elemanOdemeleri.stream().map(MaasOdemesi::getTutar).reduce(BigDecimal.ZERO, BigDecimal::add);
            sonuc.add(new MaasDurumuResponse(
                    eleman.getId(),
                    eleman.getAd() + " " + eleman.getSoyad(),
                    maas,
                    odenen,
                    maas == null ? null : maas.subtract(odenen),
                    elemanOdemeleri.stream()
                            .map(o -> new MaasOdemesiResponse(o.getId(), o.getTur(), o.getTutar(), o.getOdemeTarihi(), o.getAciklama()))
                            .toList()));
        }
        return sonuc;
    }

    @Override
    @Transactional
    public void maasBelirle(Long dukkanId, Long elemanId, MaasRequest istek) {
        Eleman eleman = elemaniKilitle(dukkanId, elemanId);
        LocalDate baslangic = istek.baslangicAyi().atDay(1);
        Maas maas = maasRepository.findByElemanIdAndBaslangicAyi(elemanId, baslangic).orElseGet(Maas::new);
        maas.setEleman(eleman);
        maas.setBaslangicAyi(baslangic);
        maas.setTutar(istek.tutar());
        maasRepository.save(maas);
    }

    @Override
    @Transactional
    public void maasOde(Long dukkanId, Long elemanId, MaasOdemesiRequest istek) {
        Eleman eleman = elemaniKilitle(dukkanId, elemanId);
        gelecekteOlamaz(istek.odemeTarihi());
        LocalDate donem = istek.donem().atDay(1);
        BigDecimal maas = maasRepository
                .findFirstByElemanIdAndBaslangicAyiLessThanEqualOrderByBaslangicAyiDesc(elemanId, donem)
                .map(Maas::getTutar)
                .orElseThrow(() -> new IsKuraliException("Bu ay için elemanın maaşı tanımlı değil"));
        BigDecimal kalan = maas.subtract(maasOdemesiRepository.donemToplami(elemanId, donem));
        if (istek.tutar().compareTo(kalan) > 0) {
            throw new IsKuraliException("Tutar bu ayın kalan maaşından fazla olamaz. Kalan: " + kalan + " TL");
        }

        MaasOdemesi odeme = new MaasOdemesi();
        odeme.setEleman(eleman);
        odeme.setTur(istek.tur());
        odeme.setTutar(istek.tutar());
        odeme.setDonem(donem);
        odeme.setOdemeTarihi(istek.odemeTarihi());
        odeme.setAciklama(bosuNullYap(istek.aciklama()));
        maasOdemesiRepository.save(odeme);
    }

    @Override
    @Transactional
    public void maasOdemesiSil(Long dukkanId, Long odemeId) {
        maasOdemesiRepository.delete(maasOdemesiRepository.findByIdAndElemanDukkanId(odemeId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Maaş ödemesi bulunamadı")));
    }

    private Eleman elemaniKilitle(Long dukkanId, Long elemanId) {
        return maasRepository.elemaniKilitle(elemanId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Eleman bulunamadı"));
    }

    // ------------------------------------------------------------------ Finans raporu

    @Override
    @Transactional(readOnly = true)
    public FinansRaporuResponse aylikRapor(Long dukkanId, YearMonth ay) {
        LocalDate ilkGun = ay.atDay(1);
        LocalDate sonGun = ay.atEndOfMonth();
        List<FinansRaporuResponse.AyOzeti> aylar = finansRaporuRepository
                .aylikToplamlar(dukkanId, ilkGun.minusMonths(KARSILASTIRMA_AY_SAYISI - 1), ilkGun).stream()
                .map(a -> new FinansRaporuResponse.AyOzeti(a.getAy(), a.getTahsilat(), a.getGider(), a.getMaas(),
                        a.getTahsilat().subtract(a.getGider()).subtract(a.getMaas())))
                .toList();
        return new FinansRaporuResponse(
                aylar.get(aylar.size() - 1), // Son satır seçilen aydır
                dokum(finansRaporuRepository.yontemeGoreTahsilat(dukkanId, ilkGun, sonGun)),
                dokum(finansRaporuRepository.kategoriyeGoreGider(dukkanId, ilkGun, sonGun)),
                aylar);
    }

    private static List<FinansRaporuResponse.Dokum> dokum(List<FinansRaporuRepository.GrupToplami> satirlar) {
        return satirlar.stream().map(s -> new FinansRaporuResponse.Dokum(s.getGrup(), s.getToplam())).toList();
    }

    // ------------------------------------------------------------------ Yardımcılar

    private static void gelecekteOlamaz(LocalDate tarih) {
        if (tarih.isAfter(Tarih.bugun())) {
            throw new IsKuraliException("Tarih gelecekte olamaz");
        }
    }

    private static String bosuNullYap(String deger) {
        return deger == null || deger.isBlank() ? null : deger.trim();
    }

}
