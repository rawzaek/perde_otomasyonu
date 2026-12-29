package com.java.perde.siparis.service.impl;

import com.java.perde.katalog.entity.KatalogKalemi;
import com.java.perde.katalog.entity.Tedarikci;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.siparis.dto.response.FabrikaListesiResponse;
import com.java.perde.siparis.entity.KumasliKalem;
import com.java.perde.siparis.entity.Olcu;
import com.java.perde.siparis.entity.SiparisKalemi;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.mapper.SiparisMapper;
import com.java.perde.siparis.olay.FabrikaIptaliBildirildi;
import com.java.perde.siparis.repository.OlcuRepository;
import com.java.perde.siparis.repository.SiparisKalemiRepository;
import com.java.perde.siparis.repository.SiparisRepository;
import com.java.perde.siparis.service.FabrikaListesiService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.Collator;
import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static java.util.stream.Collectors.groupingBy;

/** Fabrika listesi iş mantığı. */
@Service
@RequiredArgsConstructor
public class FabrikaListesiServiceImpl implements FabrikaListesiService {

    // Türkçe alfabe sırası: Ç, C'den hemen sonra gelir (düz karşılaştırmada Z'den sonraya düşerdi)
    private static final Collator TURKCE_SIRA = Collator.getInstance(Locale.forLanguageTag("tr"));

    private final SiparisRepository siparisRepository;
    private final SiparisKalemiRepository kalemRepository;
    private final OlcuRepository olcuRepository;
    private final SiparisMapper siparisMapper;
    private final ApplicationEventPublisher olayYayinlayici; // Spring'in olay (event) göndericisi

    @Override
    @Transactional(readOnly = true)
    public List<FabrikaListesiResponse> listele(Long dukkanId, boolean verilenler) {
        List<SiparisKalemi> kalemler = kalemRepository.urunKalemleri(dukkanId, SiparisDurumKodu.HAZIRLANIYOR).stream()
                .filter(k -> (k.getFabrikaSiparisZamani() != null) == verilenler)
                .toList();
        return tedarikciyeGoreGrupla(kalemler);
    }

    private List<FabrikaListesiResponse> tedarikciyeGoreGrupla(List<SiparisKalemi> kalemler) {
        Map<Long, List<Olcu>> olculer = olcuRepository
                .findByKalemIdInOrderById(kalemler.stream().map(SiparisKalemi::getId).toList()).stream()
                .collect(groupingBy(o -> o.getKalem().getId()));

        // Önce tedarikçiye, sonra ürüne göre gruplanır
        return kalemler.stream()
                .collect(groupingBy(k -> k.katalogKalemi().getTedarikci().getId()))
                .values().stream()
                .map(tedarikcininKalemleri -> tedarikciCevabi(tedarikcininKalemleri, olculer))
                .sorted(Comparator.comparing(FabrikaListesiResponse::tedarikciAd, TURKCE_SIRA))
                .toList();
    }

    @Override
    @Transactional
    public void isaretle(Long dukkanId, Set<Long> kalemIdler, boolean verildi) {
        List<SiparisKalemi> kalemler = kalemleriKilitle(dukkanId, kalemIdler);
        Instant simdi = Instant.now();
        for (SiparisKalemi kalem : kalemler) {
            String ad = kalem.getOdaAdi() + " / " + kalem.getUrunTuru().getAd();
            // Tadilat kaleminin katalog kaydı yoktur: fabrikadan bir şey istenmez
            if (kalem.getSiparis().getDurum() != SiparisDurumKodu.HAZIRLANIYOR || kalem.katalogKalemi() == null) {
                throw new IsKuraliException("Bu ürün artık fabrika listesinde değil: " + ad + ". Listeyi yenileyin");
            }
            if (verildi && kalem.getFabrikaSiparisZamani() != null) {
                throw new IsKuraliException("Siparişi zaten verilmiş: " + ad + ". Listeyi yenileyin");
            }
            kalem.setFabrikaSiparisZamani(verildi ? simdi : null);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<FabrikaListesiResponse> iptaller(Long dukkanId) {
        return tedarikciyeGoreGrupla(kalemRepository.iptaliBildirilecekKalemler(dukkanId));
    }

    @Override
    @Transactional
    public void iptaliBildirildi(Long dukkanId, Set<Long> kalemIdler) {
        // Set: aynı siparişin aynı tedarikçideki ürünleri için tek duyuru yapılır
        Set<FabrikaIptaliBildirildi> olaylar = new LinkedHashSet<>();
        for (SiparisKalemi kalem : kalemleriKilitle(dukkanId, kalemIdler)) {
            if (!kalem.isFabrikaIptaliBekliyor()) {
                throw new IsKuraliException("Bu ürünün bildirilecek iptali yok: " + kalem.getOdaAdi() + " / "
                        + kalem.getUrunTuru().getAd() + ". Listeyi yenileyin");
            }
            kalem.setFabrikaIptaliBekliyor(false);
            olaylar.add(new FabrikaIptaliBildirildi(kalem.getSiparis().getId(), dukkanId,
                    kalem.katalogKalemi().getTedarikci().getAd()));
        }
        olaylar.forEach(olayYayinlayici::publishEvent);
    }

    // Siparişler kilitlenir: aynı anda iki kişi aynı ürünü isteyemez, sipariş bu sırada ilerletilip iptal edilemez
    private List<SiparisKalemi> kalemleriKilitle(Long dukkanId, Set<Long> kalemIdler) {
        siparisRepository.kalemlerinSiparisleriniKilitle(dukkanId, kalemIdler);
        List<SiparisKalemi> kalemler = kalemRepository.findByIdInAndSiparisDukkanId(kalemIdler, dukkanId);
        if (kalemler.size() != kalemIdler.size()) {
            throw new KayitBulunamadiException("Ürün bulunamadı");
        }
        return kalemler;
    }

    // Aynı tedarikçinin kalemlerinden cevap; kumaş ve modeller ada göre sıralanır
    private FabrikaListesiResponse tedarikciCevabi(List<SiparisKalemi> kalemler, Map<Long, List<Olcu>> olculer) {
        Tedarikci tedarikci = kalemler.get(0).katalogKalemi().getTedarikci();
        // Kumaş, model ve kornişin numaraları ayrı tablolardan geldiği için aynı olabilir; ürün ailesi de anahtara girer
        List<FabrikaListesiResponse.Urun> urunler = kalemler.stream()
                .collect(groupingBy(k -> k.getUrunTuru().getAile() + "-" + k.katalogKalemi().getId()))
                .values().stream()
                .map(urununKalemleri -> urunCevabi(urununKalemleri, olculer))
                .sorted(Comparator.comparing(FabrikaListesiResponse.Urun::ad, TURKCE_SIRA))
                .toList();
        return new FabrikaListesiResponse(tedarikci.getId(), tedarikci.getAd(), tedarikci.getTelefon(), urunler);
    }

    private FabrikaListesiResponse.Urun urunCevabi(List<SiparisKalemi> kalemler, Map<Long, List<Olcu>> olculer) {
        KatalogKalemi urun = kalemler.get(0).katalogKalemi();
        List<FabrikaListesiResponse.Kalem> cevaplar = kalemler.stream()
                .map(k -> siparisMapper.fabrikaKalemiCevabi(k, olculer.getOrDefault(k.getId(), List.of())))
                .toList();
        boolean kumas = kalemler.get(0) instanceof KumasliKalem;
        BigDecimal toplamMetre = cevaplar.stream()
                .map(FabrikaListesiResponse.Kalem::kumasMetresi)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int adet = cevaplar.stream().mapToInt(k -> k.olculer().size()).sum();
        return new FabrikaListesiResponse.Urun(urun.getKod(), urun.getAd(),
                kumas ? toplamMetre : null, kumas ? null : adet, cevaplar);
    }

}
