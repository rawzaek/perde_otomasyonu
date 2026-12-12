package com.java.perde.siparis.service.impl;

import com.java.perde.katalog.entity.DahiliFiyatKalemi;
import com.java.perde.katalog.entity.KarKurali;
import com.java.perde.katalog.entity.KatalogKalemi;
import com.java.perde.katalog.entity.KornisModeli;
import com.java.perde.katalog.entity.Kumas;
import com.java.perde.katalog.entity.StorJaluziModeli;
import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.katalog.enums.KarBirimi;
import com.java.perde.katalog.enums.StorTuru;
import com.java.perde.katalog.service.DahiliFiyatKalemiService;
import com.java.perde.katalog.service.KarKuraliService;
import com.java.perde.katalog.service.KornisModeliService;
import com.java.perde.katalog.service.KumasService;
import com.java.perde.katalog.service.StorJaluziModeliService;
import com.java.perde.katalog.service.UrunTuruService;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.siparis.dto.request.OlcuIstegi;
import com.java.perde.siparis.dto.request.SiparisKalemiIstegi;
import com.java.perde.siparis.dto.request.SiparisOlusturRequest;
import com.java.perde.siparis.dto.response.SiparisDurumResponse;
import com.java.perde.siparis.dto.response.SiparisResponse;
import com.java.perde.siparis.entity.KornisKalemi;
import com.java.perde.siparis.entity.KumasliKalem;
import com.java.perde.siparis.entity.MekanizmaliKalem;
import com.java.perde.siparis.entity.Olcu;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.entity.SiparisKalemi;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.fiyat.FiyatGirdisi;
import com.java.perde.siparis.fiyat.FiyatHesaplayici;
import com.java.perde.siparis.fiyat.FiyatHesaplayiciSecici;
import com.java.perde.siparis.fiyat.FiyatSonucu;
import com.java.perde.siparis.fiyat.OlcuGirdisi;
import com.java.perde.siparis.mapper.SiparisMapper;
import com.java.perde.siparis.repository.OlcuRepository;
import com.java.perde.siparis.repository.SiparisKalemiRepository;
import com.java.perde.siparis.repository.SiparisRepository;
import com.java.perde.siparis.service.SiparisService;
import com.java.perde.uyelik.entity.Adres;
import com.java.perde.uyelik.entity.Musteri;
import com.java.perde.uyelik.service.MusteriService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Sipariş iş mantığı. Her dükkan sadece kendi siparişlerini görür ve değiştirir.
 * Başka modüllerin (katalog, üyelik) kayıtlarına onların servisleri üzerinden ulaşılır, repository'lerine dokunulmaz.
 */
@Service
@RequiredArgsConstructor
public class SiparisServiceImpl implements SiparisService {

    private final SiparisRepository siparisRepository;
    private final SiparisKalemiRepository siparisKalemiRepository;
    private final OlcuRepository olcuRepository;
    private final SiparisMapper siparisMapper;

    // Diğer modüllerin servisleri
    private final MusteriService musteriService;
    private final UrunTuruService urunTuruService;
    private final KarKuraliService karKuraliService;
    private final DahiliFiyatKalemiService dahiliFiyatKalemiService;
    private final KumasService kumasService;
    private final StorJaluziModeliService storJaluziModeliService;
    private final KornisModeliService kornisModeliService;

    // Spring bean'i değil, sade Java nesnesi. Alanına değer verildiği için Lombok onu constructor'a eklemez.
    private final FiyatHesaplayiciSecici hesaplayiciSecici = new FiyatHesaplayiciSecici();

    @Override
    @Transactional // Sipariş, kalemler ve ölçüler ya hep birlikte kaydedilir ya da hiçbiri (hata olursa geri alınır)
    public SiparisResponse olustur(Long dukkanId, SiparisOlusturRequest istek, boolean maliyetGorunur) {
        // 1) Müşteri bu dükkanın, adres de bu müşterinin olmalı; değilse 404
        Musteri musteri = musteriService.dukkaninMusterisiniGetir(dukkanId, istek.musteriId());
        Adres adres = musteriService.musterininAdresiniGetir(musteri.getId(), istek.adresId());

        Siparis siparis = new Siparis(); // durum varsayılan olarak TALEP_ALINDI
        siparis.setDukkan(musteri.getDukkan());
        siparis.setMusteri(musteri);
        siparis.setAdres(adres);

        // 2) Önce her şey bellekte kurulur ve hesaplanır; bir kalemde hata çıkarsa veritabanına hiçbir şey yazılmamış olur
        List<SiparisKalemi> kalemler = new ArrayList<>();
        List<KatalogKalemi> secilenKatalogKalemleri = new ArrayList<>(); // Cevap için: i. kalemin kumaşı/modeli
        List<Olcu> olculer = new ArrayList<>();
        BigDecimal tahminiUcret = null; // Hiçbir kalemin ölçüsü yoksa boş kalır
        DahiliFiyatKalemi dikis = null; // Sadece ölçüsü olan kumaşlı kalem varsa ve bir kez okunur
        List<String> genelUyarilar = new ArrayList<>();  // Herkese (ör. ölçüsü olmayan kalem)
        List<String> patronUyarilari = new ArrayList<>(); // Sadece patrona (ör. kâr kuralı eksik)

        for (SiparisKalemiIstegi kalemIstegi : istek.kalemler()) {
            UrunTuru urunTuru = urunTuruService.dukkaninUrunTurunuGetir(dukkanId, kalemIstegi.urunTuruId());
            List<OlcuIstegi> olcuIstekleri = kalemIstegi.olculer() == null ? List.of() : kalemIstegi.olculer();
            if (kalemIstegi.odalar().size() > 1 && !olcuIstekleri.isEmpty()) {
                // Birden fazla odaya tek ölçü listesi gelirse hangi ölçünün hangi odaya ait olduğu belli olmaz
                throw new IsKuraliException("Birden fazla oda seçildiğinde ölçü girilmez; ölçüler her odanın kalemine ayrıca girilir");
            }

            // 2a) Katalog kaydı ürün ailesine göre okunur ve kontrol edilir (her oda için aynı kayıt kullanılır)
            KatalogKalemi katalogKalemi = katalogKalemiGetir(dukkanId, urunTuru, kalemIstegi);

            // Kâr kuralı yoksa kâr 0 sayılır: fiyat maliyet üzerinden hesaplanır ve patrona uyarı eklenir (karar, 12 Aralık).
            // Birim METRE seçilir, çünkü 0 x metre = 0 ve boy ölçüsü istemez (METREKARE boy isterdi).
            Optional<KarKurali> karKurali = karKuraliService.urunTuruKarKuraliBul(dukkanId, urunTuru.getId());
            if (karKurali.isEmpty()) {
                tekKezEkle(patronUyarilari,
                        urunTuru.getAd() + " için kâr kuralı tanımlı değil, fiyat maliyet üzerinden hesaplandı");
            }

            // 2b) Her oda için ayrı kalem (aynı ürün birden fazla odaya seçilebilir; karar, 12 Aralık)
            for (String odaAdi : kalemIstegi.odalar()) {
                SiparisKalemi kalem = yeniKalem(urunTuru, katalogKalemi, kalemIstegi.storTuru());
                kalem.setSiparis(siparis);
                kalem.setUrunTuru(urunTuru);
                kalem.setOdaAdi(odaAdi.trim());

                if (olcuIstekleri.isEmpty()) {
                    // Ölçü evde alınacak: kalem fiyatsız kaydedilir, tahmini ücrete girmez
                    genelUyarilar.add(kalem.getOdaAdi() + " / " + urunTuru.getAd()
                            + ": ölçü yok, tahmini ücrete dahil değil");
                } else {
                    // 2c) Fiyat: Strategy. Hangi hesaplayıcının kullanılacağına seçici karar verir.
                    List<OlcuGirdisi> olcuGirdileri = new ArrayList<>();
                    for (OlcuIstegi olcuIstegi : olcuIstekleri) {
                        olcuGirdileri.add(new OlcuGirdisi(olcuIstegi.en(), olcuIstegi.boy(), olcuIstegi.pileOrani()));
                        olculer.add(siparisMapper.olcuOlustur(olcuIstegi, kalem));
                    }
                    boolean kumasli = kalem instanceof KumasliKalem;
                    if (kumasli && dikis == null) {
                        dikis = dahiliFiyatKalemiService.dikisKalemi(dukkanId);
                    }
                    FiyatGirdisi girdi = new FiyatGirdisi(
                            olcuGirdileri,
                            katalogKalemi.getFiyat(),                         // Kumaş/model alış fiyatı
                            kumasli ? dikis.getBirimFiyat() : null,
                            kumasli ? dikis.getHesapBirimi() : null,
                            karKurali.map(KarKurali::getBirim).orElse(KarBirimi.METRE),
                            karKurali.map(KarKurali::getTutar).orElse(BigDecimal.ZERO),
                            kalemIstegi.storTuru());
                    FiyatHesaplayici hesaplayici = hesaplayiciSecici.sec(urunTuru.getAile(), kalemIstegi.storTuru());
                    FiyatSonucu sonuc = hesaplayici.hesapla(girdi);

                    siparisMapper.fiyatlariYaz(kalem, sonuc);
                    if (kumasli) {
                        ((KumasliKalem) kalem).setKumasMetresi(sonuc.getKumasMetresi());
                    }
                    tahminiUcret = tahminiUcret == null ? sonuc.getSatisFiyati() : tahminiUcret.add(sonuc.getSatisFiyati());
                }
                kalemler.add(kalem);
                secilenKatalogKalemleri.add(katalogKalemi);
            }
        }
        siparis.setTahminiUcret(tahminiUcret);

        // 3) Kayıt: önce sipariş (kalemler ona bağlı), sonra kalemler, en son ölçüler
        siparisRepository.save(siparis);
        siparisKalemiRepository.saveAll(kalemler);
        olcuRepository.saveAll(olculer);

        List<String> uyarilar = new ArrayList<>(genelUyarilar);
        if (maliyetGorunur) {
            uyarilar.addAll(patronUyarilari);
        }
        return siparisMapper.siparisCevabi(siparis, kalemler, secilenKatalogKalemleri, uyarilar, maliyetGorunur);
    }

    // Ürün ailesine göre katalog kaydını getirir: kumaş, stor/jaluzi modeli ya da korniş modeli.
    // Kayıt yoksa ya da başka dükkanınsa 404; aileyle uyuşmayan seçimlerde 400.
    private KatalogKalemi katalogKalemiGetir(Long dukkanId, UrunTuru urunTuru, SiparisKalemiIstegi kalemIstegi) {
        switch (urunTuru.getAile()) {
            case KUMASLI:
                storTuruBosOlmali(kalemIstegi);
                return kumasService.dukkaninKumasiniGetir(dukkanId, kalemIstegi.katalogKalemiId());
            case MEKANIZMALI: {
                StorJaluziModeli model = storJaluziModeliService
                        .dukkaninStorJaluziModeliniGetir(dukkanId, kalemIstegi.katalogKalemiId());
                if (!model.getUrunTuru().getId().equals(urunTuru.getId())) {
                    throw new IsKuraliException("Seçilen model bu ürün türüne ait değil");
                }
                return model;
            }
            case METRELIK:
                storTuruBosOlmali(kalemIstegi);
                return kornisModeliService.dukkaninKornisModeliniGetir(dukkanId, kalemIstegi.katalogKalemiId());
            default:
                throw new IsKuraliException("Bu ürün ailesi için sipariş henüz alınamıyor: " + urunTuru.getAile());
        }
    }

    // Ailesine göre doğru kalem alt sınıfını yeni oluşturur ve katalog kaydını bağlar (her oda için ayrı nesne).
    private SiparisKalemi yeniKalem(UrunTuru urunTuru, KatalogKalemi katalogKalemi, StorTuru storTuru) {
        switch (urunTuru.getAile()) {
            case KUMASLI: {
                KumasliKalem kalem = new KumasliKalem();
                kalem.setKumas((Kumas) katalogKalemi);
                return kalem;
            }
            case MEKANIZMALI: {
                MekanizmaliKalem kalem = new MekanizmaliKalem();
                kalem.setModel((StorJaluziModeli) katalogKalemi);
                kalem.setStorTuru(storTuru); // Boşsa jaluzi sayılır
                return kalem;
            }
            case METRELIK: {
                KornisKalemi kalem = new KornisKalemi();
                kalem.setKornisModeli((KornisModeli) katalogKalemi);
                return kalem;
            }
            default:
                throw new IsKuraliException("Bu ürün ailesi için sipariş henüz alınamıyor: " + urunTuru.getAile());
        }
    }

    // Aynı uyarı birden fazla kalemde geçerse bir kez yazılır
    private static void tekKezEkle(List<String> liste, String mesaj) {
        if (!liste.contains(mesaj)) {
            liste.add(mesaj);
        }
    }

    @Override
    @Transactional
    public SiparisDurumResponse durumIlerlet(Long dukkanId, Long siparisId) {
        // Başka dükkanın siparişi de "bulunamadı" sayılır: var olduğu bile belli edilmez
        Siparis siparis = siparisRepository.findByIdAndDukkanId(siparisId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Sipariş bulunamadı"));
        SiparisDurumKodu oncekiDurum = siparis.getDurum();
        siparis.durumuIlerlet(); // Kural durum sınıflarında; son durumdaysa burada 400 fırlar
        // save çağrılmaz: işlem içinde yüklenen kayıt değişince Hibernate işlem sonunda kendisi günceller
        return siparisMapper.durumCevabi(siparis, oncekiDurum);
    }

    // Stor türü sadece stor kaleminde anlamlı; başka kalemde girilirse yanlışlık olduğu söylenir
    private void storTuruBosOlmali(SiparisKalemiIstegi kalemIstegi) {
        if (kalemIstegi.storTuru() != null) {
            throw new IsKuraliException("Stor türü sadece stor kaleminde girilir");
        }
    }

}
