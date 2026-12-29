package com.java.perde.siparis.service.impl;

import com.java.perde.katalog.dto.response.DahiliFiyatKalemiResponse;
import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.katalog.enums.HesapBirimi;
import com.java.perde.katalog.service.DahiliFiyatKalemiService;
import com.java.perde.katalog.service.UrunTuruService;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.dto.request.TadilatIslemiIstegi;
import com.java.perde.siparis.dto.request.TadilatKalemiIstegi;
import com.java.perde.siparis.dto.request.TadilatOlusturRequest;
import com.java.perde.siparis.dto.response.SiparisResponse;
import com.java.perde.siparis.dto.response.TadilatSecenegiResponse;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.entity.TadilatKalemi;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.enums.TadilatIslemTuru;
import com.java.perde.siparis.enums.TadilatPerdeTuru;
import com.java.perde.siparis.olay.SiparisOlusturuldu;
import com.java.perde.siparis.repository.SiparisKalemiRepository;
import com.java.perde.siparis.repository.SiparisRepository;
import com.java.perde.siparis.service.SiparisService;
import com.java.perde.siparis.service.TadilatService;
import com.java.perde.siparis.tadilat.TadilatKalemiBuilder;
import com.java.perde.uyelik.entity.Musteri;
import com.java.perde.uyelik.service.MusteriService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** Tadilat siparişi. Hangi işlemin yapılabileceği burada değil, TadilatKalemiBuilder'dadır. */
@Service
@RequiredArgsConstructor
public class TadilatServiceImpl implements TadilatService {

    private final SiparisRepository siparisRepository;
    private final SiparisKalemiRepository siparisKalemiRepository;
    private final SiparisService siparisService;
    private final ApplicationEventPublisher olayYayinlayici; // Spring'in olay (event) göndericisi

    // Diğer modüllerin servisleri
    private final MusteriService musteriService;
    private final UrunTuruService urunTuruService;
    private final DahiliFiyatKalemiService dahiliFiyatKalemiService;

    @Override
    @Transactional(readOnly = true)
    public List<TadilatSecenegiResponse> secenekler(Long dukkanId) {
        List<DahiliFiyatKalemiResponse> fiyatlar = dahiliFiyatKalemiService.listele(dukkanId);
        return Arrays.stream(TadilatPerdeTuru.values())
                .map(perde -> new TadilatSecenegiResponse(perde, perde.getAd(), perde.getIslemler().stream()
                        .map(tur -> new TadilatSecenegiResponse.Islem(tur, tur.getAd(), tur.isOlcuGerekir(),
                                tur.birlikteSecilemeyen(), fiyat(fiyatlar, tur).orElse(null)))
                        .toList()))
                .toList();
    }

    @Override
    @Transactional
    public SiparisResponse olustur(Long dukkanId, TadilatOlusturRequest istek, boolean maliyetGorunur) {
        Musteri musteri = musteriService.dukkaninMusterisiniGetir(dukkanId, istek.musteriId());
        Siparis siparis = new Siparis();
        siparis.setDukkan(musteri.getDukkan());
        siparis.setMusteri(musteri);
        siparis.setAdres(musteriService.musterininAdresiniGetir(musteri.getId(), istek.adresId()));
        siparis.setTadilat(true);
        siparis.setDurum(SiparisDurumKodu.ONAY_BEKLIYOR); // Ölçü ve fiyat baştan belli: talep ve ölçü adımları atlanır

        // Önce bütün kalemler bellekte kurulur; birinde hata çıkarsa hiçbir şey kaydedilmez
        UrunTuru tadilatTuru = urunTuruService.tadilatTuru(dukkanId);
        List<DahiliFiyatKalemiResponse> fiyatlar = dahiliFiyatKalemiService.listele(dukkanId);
        List<TadilatKalemi> kalemler = new ArrayList<>();
        BigDecimal toplam = BigDecimal.ZERO;
        for (TadilatKalemiIstegi perde : istek.perdeler()) {
            TadilatKalemiBuilder kurucu = new TadilatKalemiBuilder(perde.perdeTuru())
                    .siparis(siparis, tadilatTuru)
                    .oda(perde.odaAdi())
                    .aciklama(perde.aciklama());
            for (TadilatIslemiIstegi islem : perde.islemler()) {
                kurucu.islem(islem.tur(), islem.adet(), islem.yeniOlcu());
            }
            TadilatKalemi kalem = kurucu.olustur(tur -> fiyat(fiyatlar, tur).orElseThrow(() -> new IsKuraliException(
                    "Dahili fiyat listesinde \"" + tur.getAd() + "\" için adet, perde ya da düğme başı fiyat yok")));
            kalemler.add(kalem);
            toplam = toplam.add(kalem.getSatisFiyati());
        }
        siparis.setTahminiUcret(toplam);

        siparisRepository.save(siparis);
        siparisKalemiRepository.saveAll(kalemler);
        olayYayinlayici.publishEvent(new SiparisOlusturuldu(siparis.getId(), dukkanId, true));
        return siparisService.detay(dukkanId, maliyetGorunur, siparis.getId());
    }

    // İşlemin dahili listedeki fiyatı. Tadilat adetle çarpılır; metre başı girilmiş satır yanlış tutar vereceği için sayılmaz.
    private static Optional<BigDecimal> fiyat(List<DahiliFiyatKalemiResponse> fiyatlar, TadilatIslemTuru tur) {
        return fiyatlar.stream()
                .filter(f -> f.ad().equalsIgnoreCase(tur.getAd()) && f.hesapBirimi() != HesapBirimi.METRE)
                .map(DahiliFiyatKalemiResponse::birimFiyat)
                .findFirst();
    }

}
