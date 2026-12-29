package com.java.perde.siparis.service.impl;

import com.java.perde.katalog.entity.DahiliFiyatKalemi;
import com.java.perde.katalog.entity.KarKurali;
import com.java.perde.katalog.entity.KatalogKalemi;
import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.katalog.enums.KarBirimi;
import com.java.perde.katalog.enums.StorTuru;
import com.java.perde.katalog.service.DahiliFiyatKalemiService;
import com.java.perde.katalog.service.KarKuraliService;
import com.java.perde.katalog.service.UrunTuruService;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.siparis.dto.request.DurumIlerletRequest;
import com.java.perde.siparis.dto.request.KalemEkleRequest;
import com.java.perde.siparis.dto.request.OlcuIstegi;
import com.java.perde.siparis.dto.request.OlcuKaydetRequest;
import com.java.perde.siparis.dto.request.SiparisKalemiIstegi;
import com.java.perde.siparis.dto.request.SiparisIptalRequest;
import com.java.perde.siparis.dto.request.SiparisOlusturRequest;
import com.java.perde.siparis.dto.response.SiparisDurumResponse;
import com.java.perde.siparis.dto.response.SiparisOzetResponse;
import com.java.perde.siparis.dto.response.SiparisResponse;
import com.java.perde.siparis.entity.KumasliKalem;
import com.java.perde.siparis.entity.MekanizmaliKalem;
import com.java.perde.siparis.entity.Olcu;
import com.java.perde.siparis.entity.SahaIsi;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.entity.SiparisKalemi;
import com.java.perde.siparis.enums.SahaIsiTuru;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.fabrika.UrunFabrikasi;
import com.java.perde.siparis.fabrika.UrunFabrikasiSecici;
import com.java.perde.siparis.fiyat.FiyatGirdisi;
import com.java.perde.siparis.fiyat.FiyatHesaplayici;
import com.java.perde.siparis.fiyat.FiyatSonucu;
import com.java.perde.siparis.fiyat.OlcuGirdisi;
import com.java.perde.siparis.mapper.SiparisMapper;
import com.java.perde.siparis.olay.FabrikaIptaliBekliyor;
import com.java.perde.siparis.olay.OnaydakiFiyatDegisti;
import com.java.perde.siparis.olay.SiparisDurumuDegisti;
import com.java.perde.siparis.olay.SiparisOlusturuldu;
import com.java.perde.siparis.repository.OlcuRepository;
import com.java.perde.siparis.repository.SahaIsiRepository;
import com.java.perde.siparis.repository.SiparisKalemiRepository;
import com.java.perde.siparis.repository.SiparisRepository;
import com.java.perde.siparis.service.IlerletmeKontrolu;
import com.java.perde.siparis.service.SiparisService;
import com.java.perde.uyelik.entity.Adres;
import com.java.perde.uyelik.entity.Calisan;
import com.java.perde.uyelik.entity.Musteri;
import com.java.perde.uyelik.enums.Yetki;
import com.java.perde.uyelik.service.CalisanService;
import com.java.perde.uyelik.service.MusteriService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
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
    private final SahaIsiRepository sahaIsiRepository;
    private final SiparisMapper siparisMapper;
    private final ApplicationEventPublisher olayYayinlayici; // Spring'in olay yayınlayıcısı; dinleyenleri Spring bulur
    private final UrunFabrikasiSecici fabrikaSecici; // Ürüne göre kalem + hesaplayıcı takımını veren fabrika (Abstract Factory)

    // Diğer modüllerin servisleri
    private final MusteriService musteriService;
    private final CalisanService calisanService;
    private final UrunTuruService urunTuruService;
    private final KarKuraliService karKuraliService;
    private final DahiliFiyatKalemiService dahiliFiyatKalemiService;

    // İlerletmeden önce sorulan kontroller (ör. dikiş bitti mi). Spring, arayüzü uygulayan bütün sınıfları verir.
    private final List<IlerletmeKontrolu> ilerletmeKontrolleri;

    private static final Locale TURKCE = Locale.forLanguageTag("tr");

    // ------------------------------------------------------------------ Sipariş oluşturma (5. kart)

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
        List<Olcu> olculer = new ArrayList<>();
        List<String> patronUyarilari = new ArrayList<>(); // Sadece patrona (ör. kâr kuralı eksik)

        kalemleriKur(dukkanId, siparis, istek.kalemler(), kalemler, olculer, patronUyarilari);
        siparis.setTahminiUcret(toplamUcret(kalemler));

        // 3) Kayıt: önce sipariş (kalemler ona bağlı), sonra kalemler, en son ölçüler
        siparisRepository.save(siparis);
        siparisKalemiRepository.saveAll(kalemler);
        olcuRepository.saveAll(olculer);
        olayYayinlayici.publishEvent(new SiparisOlusturuldu(siparis.getId(), dukkanId, false));

        return cevapHazirla(siparis, kalemler, patronUyarilari, maliyetGorunur);
    }

    // ------------------------------------------------------------------ Evde ölçü girişi (18. kart)

    @Override
    @Transactional
    public SiparisResponse olculeriKaydet(Long dukkanId, Long calisanId, boolean patron,
                                          Long siparisId, Long kalemId, OlcuKaydetRequest istek) {
        // Kilit: ölçü (fiyat) değişirken müşteri eski fiyatı onaylayamaz
        Siparis siparis = dukkaninSiparisiniKilitle(dukkanId, siparisId);
        if (siparis.isTadilat()) {
            throw new IsKuraliException("Tadilatta ölçü sipariş açılırken girilir, sonradan değiştirilemez");
        }
        // Kural durum sınıfında (State): teslim edilmiş siparişin ölçüsü değişmez
        if (!siparis.olcuDegistirilebilir()) {
            throw new IsKuraliException("Bu durumdaki siparişin ölçüsü değiştirilemez: " + siparis.getDurum());
        }
        // Kalem önce yüklenir; böylece aşağıda ölçüler okunurken aynı kalem nesnesi kullanılır
        SiparisKalemi kalem = siparisKalemiRepository.findByIdAndSiparisId(kalemId, siparisId)
                .orElseThrow(() -> new KayitBulunamadiException("Kalem bulunamadı"));

        // Ölçüye kimin gideceği belliyse ölçüyü sadece o ve patron girer. Belli değilse ilk giren "işi alan" olur;
        // sonra sadece o ve patron düzenleyebilir (karar, 12 Aralık)
        Long gidenId = olcuyeGidenId(siparisId);
        if (gidenId == null) {
            isiAlanKontrolu(siparis, calisanId, patron);
        } else if (!patron && !gidenId.equals(calisanId)) {
            throw new AccessDeniedException("Bu siparişin ölçüsüne başka bir çalışan gidiyor"); // 403
        }
        if (siparis.getOlcuyuAlan() == null || calisanId.equals(gidenId)) {
            siparis.setOlcuyuAlan(calisanService.calisanGetir(calisanId));
        }

        // Eski ölçüler (dükkandaki tahmini ya da önceki kesin) silinir, gönderilenler kesin ölçü olarak kaydedilir
        olcuRepository.deleteAll(olcuRepository.findByKalemId(kalemId));
        List<Olcu> yeniOlculer = new ArrayList<>();
        for (OlcuIstegi olcuIstegi : istek.olculer()) {
            yeniOlculer.add(siparisMapper.olcuOlustur(olcuIstegi, kalem, true));
        }
        olcuRepository.saveAll(yeniOlculer);

        // Kalemin fiyatı yeni ölçülerle; siparişin ücreti bütün kalemlerin toplamıyla üstüne yazılır
        List<String> patronUyarilari = new ArrayList<>();
        fiyatHesapla(dukkanId, kalem, istek.olculer(), patronUyarilari);
        List<SiparisKalemi> kalemler = siparisKalemiRepository.findBySiparisIdOrderById(siparisId);
        BigDecimal eskiUcret = siparis.getTahminiUcret();
        siparis.setTahminiUcret(toplamUcret(kalemler));
        if (siparis.getDurum() == SiparisDurumKodu.ONAY_BEKLIYOR
                && (eskiUcret == null || eskiUcret.compareTo(siparis.getTahminiUcret()) != 0)) {
            olayYayinlayici.publishEvent(new OnaydakiFiyatDegisti(siparisId, dukkanId)); // Müşteriye yeni fiyat sorulur
        }
        // save çağrılmaz: işlem içinde yüklenen kayıtlar değişince Hibernate işlem sonunda kendisi günceller

        return cevapHazirla(siparis, kalemler, patronUyarilari, patron);
    }

    // ------------------------------------------------------------------ Kalem ekleme / silme (19. kart)

    @Override
    @Transactional
    public SiparisResponse kalemEkle(Long dukkanId, Long calisanId, boolean patron,
                                     Long siparisId, KalemEkleRequest istek) {
        Siparis siparis = kalemDegisecekSiparis(dukkanId, calisanId, patron, siparisId);

        List<SiparisKalemi> yeniKalemler = new ArrayList<>();
        List<Olcu> olculer = new ArrayList<>();
        List<String> patronUyarilari = new ArrayList<>();
        kalemleriKur(dukkanId, siparis, istek.kalemler(), yeniKalemler, olculer, patronUyarilari);
        siparisKalemiRepository.saveAll(yeniKalemler);
        olcuRepository.saveAll(olculer);

        // Sorgu çalışmadan önce Hibernate bekleyen kayıtları veritabanına yazar; yeni kalemler de listede gelir
        List<SiparisKalemi> kalemler = siparisKalemiRepository.findBySiparisIdOrderById(siparisId);
        siparis.setTahminiUcret(toplamUcret(kalemler));
        return cevapHazirla(siparis, kalemler, patronUyarilari, patron);
    }

    @Override
    @Transactional
    public SiparisResponse kalemSil(Long dukkanId, Long calisanId, boolean patron, Long siparisId, Long kalemId) {
        Siparis siparis = kalemDegisecekSiparis(dukkanId, calisanId, patron, siparisId);
        SiparisKalemi kalem = siparisKalemiRepository.findByIdAndSiparisId(kalemId, siparisId)
                .orElseThrow(() -> new KayitBulunamadiException("Kalem bulunamadı"));
        if (siparisKalemiRepository.findBySiparisId(siparisId).size() <= 1) {
            // Kalemsiz sipariş olmaz; müşteri tamamen vazgeçtiyse sipariş iptal edilmeli
            throw new IsKuraliException("Siparişin son kalemi silinemez");
        }
        // Önce ölçüler (kaleme bağlılar), sonra kalemin kendisi silinir
        olcuRepository.deleteAll(olcuRepository.findByKalemId(kalemId));
        siparisKalemiRepository.delete(kalem);

        List<SiparisKalemi> kalemler = siparisKalemiRepository.findBySiparisIdOrderById(siparisId);
        siparis.setTahminiUcret(toplamUcret(kalemler));
        return cevapHazirla(siparis, kalemler, new ArrayList<>(), patron);
    }

    // Kalem eklenip silinecek siparişi getirir ve kuralları kontrol eder:
    // dükkanın siparişi olmalı (404), durum izin vermeli (State, 400), işi alan belliyse o ya da patron olmalı (403).
    private Siparis kalemDegisecekSiparis(Long dukkanId, Long calisanId, boolean patron, Long siparisId) {
        Siparis siparis = dukkaninSiparisiniGetir(dukkanId, siparisId);
        if (!siparis.kalemDegistirilebilir()) {
            throw new IsKuraliException("Bu durumdaki siparişe kalem eklenemez ve kalemi silinemez: " + siparis.getDurum());
        }
        // Ölçüye giden kişi, ölçüyü daha önce başkası girmiş olsa da kalemi değiştirebilir
        if (!calisanId.equals(olcuyeGidenId(siparisId))) {
            isiAlanKontrolu(siparis, calisanId, patron);
        }
        return siparis;
    }

    // ------------------------------------------------------------------ Liste ve detay (20. kart)

    @Override
    @Transactional(readOnly = true) // Sadece okuma: Hibernate değişiklik takibi yapmaz, biraz daha hızlı
    public List<SiparisOzetResponse> listele(Long dukkanId, boolean patron, SiparisDurumKodu durum,
                                             String musteriArama, boolean teslimEdilenler) {
        // Kalem sayıları tek sorguda: siparisId -> sayı
        Map<Long, Long> kalemSayilari = new HashMap<>();
        for (Object[] satir : siparisKalemiRepository.siparisBasinaKalemSayisi(dukkanId)) {
            kalemSayilari.put((Long) satir[0], (Long) satir[1]);
        }
        List<Siparis> siparisler = siparisRepository.findByDukkanIdOrderByIdDesc(dukkanId);
        // Şu an beklenen ölçü ya da montaj işleri: siparisId -> iş. Geçmişte kalan işler listeye yazılmaz.
        Map<Long, SahaIsi> sahaIsleri = new HashMap<>();
        for (SahaIsi is : sahaIsiRepository.findBySiparisDukkanId(dukkanId)) {
            if (is.getTur() == is.getSiparis().sahaIsiTuru()) {
                sahaIsleri.put(is.getSiparis().getId(), is);
            }
        }
        // Arama Türkçe kurallarıyla küçük harfe çevrilir ("İ" -> "i", "I" -> "ı"); yoksa "AYŞE" ile "ayşe" eşleşmeyebilir
        String arama = musteriArama == null || musteriArama.isBlank() ? null : musteriArama.trim().toLowerCase(TURKCE);

        // Tek dükkanın siparişleri az olduğu için süzme Java'da yapılır (sorgu sade kalır)
        List<SiparisOzetResponse> sonuc = new ArrayList<>();
        for (Siparis siparis : siparisler) {
            if (!gorebilir(siparis, patron)) {
                continue; // Eleman teslim edilmiş siparişi görmez
            }
            if (durum != null) {
                if (siparis.getDurum() != durum) {
                    continue; // Durum filtresi verildiyse sadece o durum
                }
            } else if (siparis.bittiMi()
                    && !(teslimEdilenler && siparis.getDurum() == SiparisDurumKodu.TESLIM_EDILDI)) {
                continue; // Teslim ve iptal edilenler varsayılan olarak gizli
            }
            if (arama != null) {
                String adSoyad = (siparis.getMusteri().getAd() + " " + siparis.getMusteri().getSoyad()).toLowerCase(TURKCE);
                if (!adSoyad.contains(arama)) {
                    continue;
                }
            }
            sonuc.add(siparisMapper.ozetCevabi(siparis, kalemSayilari.getOrDefault(siparis.getId(), 0L),
                    sahaIsleri.get(siparis.getId())));
        }
        return sonuc;
    }

    @Override
    @Transactional(readOnly = true)
    public SiparisResponse detay(Long dukkanId, boolean patron, Long siparisId) {
        Siparis siparis = dukkaninSiparisiniGetir(dukkanId, siparisId);
        if (!gorebilir(siparis, patron)) {
            throw new KayitBulunamadiException("Sipariş bulunamadı"); // Elemana teslim edilmiş sipariş yokmuş gibi
        }
        List<SiparisKalemi> kalemler = siparisKalemiRepository.findBySiparisIdOrderById(siparisId);
        return cevapHazirla(siparis, kalemler, new ArrayList<>(), patron);
    }

    // Karar notları: eleman teslim (ve iptal) edilmiş siparişleri görmez; patron hepsini görür
    private static boolean gorebilir(Siparis siparis, boolean patron) {
        return patron || !siparis.bittiMi();
    }

    // ------------------------------------------------------------------ Durum (3. kart)

    @Override
    @Transactional
    public SiparisDurumResponse durumIlerlet(Long dukkanId, Long calisanId, boolean patron, Set<String> yetkiler,
                                             Long siparisId, DurumIlerletRequest istek) {
        // Başka dükkanın siparişi de "bulunamadı" sayılır: var olduğu bile belli edilmez
        Siparis siparis = dukkaninSiparisiniKilitle(dukkanId, siparisId);

        // Kullanıcının ekranı eskiyse (sipariş bu arada değiştiyse) ilerletme; yoksa bir adım fazla atlardı
        if (siparis.getDurum() != istek.beklenenDurum()) {
            throw new IsKuraliException("Siparişin durumu değişmiş, sayfayı yenileyin");
        }

        // Hangi yetkinin gerektiğini şu anki durum söyler (State). Son durumda null: aşağıda durumuIlerlet 400 verir.
        Yetki gerekenYetki = siparis.ilerletmeYetkisi();
        if (!patron && gerekenYetki != null && !yetkiler.contains(gerekenYetki.name())) {
            throw new AccessDeniedException("Bu durumdan ilerletmek için " + gerekenYetki + " yetkisi gerekli"); // 403
        }
        // Ölçü Bekliyor'dan çıkarken bütün kalemlerin ölçüsü (fiyatı) girilmiş olmalı
        if (siparis.ilerlemekIcinOlcuGerekir()) {
            List<String> eksikler = new ArrayList<>();
            for (SiparisKalemi kalem : siparisKalemiRepository.findBySiparisIdOrderById(siparisId)) {
                if (kalem.getSatisFiyati() == null) {
                    eksikler.add(kalem.getOdaAdi() + " / " + kalem.getUrunTuru().getAd());
                }
            }
            if (!eksikler.isEmpty()) {
                throw new IsKuraliException("Ölçüsü girilmemiş kalemler var: " + String.join(", ", eksikler));
            }
        }
        for (IlerletmeKontrolu kontrol : ilerletmeKontrolleri) {
            kontrol.engel(siparisId).ifPresent(sebep -> {
                throw new IsKuraliException(sebep);
            });
        }
        SiparisDurumKodu oncekiDurum = siparis.getDurum();
        siparis.durumuIlerlet(istek.teslimSekli()); // Kural durum sınıflarında; son durumdaysa burada 400 fırlar
        // save çağrılmaz: işlem içinde yüklenen kayıt değişince Hibernate işlem sonunda kendisi günceller

        return durumDegistiDuyur(siparis, siparisId, dukkanId, calisanId, oncekiDurum);
    }

    @Override
    @Transactional
    public SiparisDurumResponse iptalEt(Long dukkanId, Long calisanId, Long siparisId, SiparisIptalRequest istek) {
        Siparis siparis = dukkaninSiparisiniKilitle(dukkanId, siparisId);
        SiparisDurumKodu oncekiDurum = siparis.getDurum();
        siparis.iptalEt(istek.gerekce().trim()); // Teslim edilmiş ya da zaten iptalse burada 400 fırlar
        SiparisDurumResponse cevap = durumDegistiDuyur(siparis, siparisId, dukkanId, calisanId, oncekiDurum);
        if (oncekiDurum == SiparisDurumKodu.HAZIRLANIYOR) {
            fabrikaIptaliniIsaretle(siparisId, dukkanId);
        }
        return cevap;
    }

    // Hazırlanırken iptal edilen siparişin fabrikaya verilmiş ürünlerini "iptali bildirilecek" diye işaretler ve duyurur.
    // Hazırlanıyor'dan sonraki durumlarda ürün fabrikadan gelmiş sayılır, bildirilecek bir şey kalmaz.
    private void fabrikaIptaliniIsaretle(Long siparisId, Long dukkanId) {
        boolean bildirilecekVar = false;
        for (SiparisKalemi kalem : siparisKalemiRepository.findBySiparisIdOrderById(siparisId)) {
            if (kalem.getFabrikaSiparisZamani() != null) {
                kalem.setFabrikaIptaliBekliyor(true);
                bildirilecekVar = true;
            }
        }
        if (bildirilecekVar) {
            olayYayinlayici.publishEvent(new FabrikaIptaliBekliyor(siparisId, dukkanId));
        }
    }

    // Durum değişti duyurusu ve cevabı. Dinleyen @TransactionalEventListener kullanırsa kayıt kesinleşince çalışır;
    // öncesinde hata fırlarsa buraya gelinmez, olay hiç yayınlanmaz.
    private SiparisDurumResponse durumDegistiDuyur(Siparis siparis, Long siparisId, Long dukkanId, Long calisanId,
                                                   SiparisDurumKodu oncekiDurum) {
        olayYayinlayici.publishEvent(new SiparisDurumuDegisti(
                siparisId, dukkanId, oncekiDurum, siparis.getDurum(), calisanId, Instant.now()));
        return siparisMapper.durumCevabi(siparis, oncekiDurum);
    }

    // ------------------------------------------------------------------ Modüller arası kullanım

    // Bu sınıftaki metotlar da siparişi buradan okur; "bulunamadı" kuralı tek yerde durur.
    @Override
    @Transactional(readOnly = true) // Çağıranın açık işlemi varsa ona katılır, yenisini açmaz
    public Siparis dukkaninSiparisiniGetir(Long dukkanId, Long siparisId) {
        return siparisRepository.findByIdAndDukkanId(siparisId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Sipariş bulunamadı"));
    }

    @Override
    @Transactional
    public Siparis dukkaninSiparisiniKilitle(Long dukkanId, Long siparisId) {
        return siparisRepository.findKilitliByIdAndDukkanId(siparisId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Sipariş bulunamadı"));
    }

    // ------------------------------------------------------------------ Yardımcılar

    // İstekteki kalemleri bellekte kurar: her oda için ayrı kalem, ölçü varsa tahmini ölçü + fiyat.
    // Sonuçlar verilen listelere eklenir; kaydetmek çağıranın işidir. Sipariş oluşturma ve kalem ekleme kullanır.
    private void kalemleriKur(Long dukkanId, Siparis siparis, List<SiparisKalemiIstegi> kalemIstekleri,
                              List<SiparisKalemi> kalemler, List<Olcu> olculer, List<String> patronUyarilari) {
        for (SiparisKalemiIstegi kalemIstegi : kalemIstekleri) {
            UrunTuru urunTuru = urunTuruService.dukkaninUrunTurunuGetir(dukkanId, kalemIstegi.urunTuruId());
            List<OlcuIstegi> olcuIstekleri = kalemIstegi.olculer() == null ? List.of() : kalemIstegi.olculer();
            if (kalemIstegi.odalar().size() > 1 && !olcuIstekleri.isEmpty()) {
                // Birden fazla odaya tek ölçü listesi gelirse hangi ölçünün hangi odaya ait olduğu belli olmaz
                throw new IsKuraliException("Birden fazla oda seçildiğinde ölçü girilmez; ölçüler her odanın kalemine ayrıca girilir");
            }
            // Ürüne uygun fabrika seçilir; katalog kaydını o okur ve kontrol eder (her oda için aynı kayıt kullanılır)
            UrunFabrikasi fabrika = fabrikaSecici.sec(urunTuru.getAile(), kalemIstegi.storTuru());
            KatalogKalemi katalogKalemi = fabrika.katalogKalemiGetir(dukkanId, urunTuru, kalemIstegi.katalogKalemiId());

            // Her oda için ayrı kalem (aynı ürün birden fazla odaya seçilebilir; karar, 12 Aralık)
            for (String odaAdi : kalemIstegi.odalar()) {
                SiparisKalemi kalem = fabrika.kalemOlustur(katalogKalemi, kalemIstegi.storTuru());
                kalem.setSiparis(siparis);
                kalem.setUrunTuru(urunTuru);
                kalem.setOdaAdi(odaAdi.trim());
                if (!olcuIstekleri.isEmpty()) {
                    // Dükkanda söylenen kaba ölçü: tahmini (kesinOlcu = false); fiyat hemen hesaplanır
                    for (OlcuIstegi olcuIstegi : olcuIstekleri) {
                        olculer.add(siparisMapper.olcuOlustur(olcuIstegi, kalem, false));
                    }
                    fiyatHesapla(dukkanId, kalem, olcuIstekleri, patronUyarilari);
                }
                kalemler.add(kalem);
            }
        }
    }

    // İşi alan (siparişe ilk ölçüyü giren) belliyse sipariş üzerinde ölçü/kalem değişikliğini sadece o ve patron yapar.
    // Henüz belli değilse yetkisi olan herkes yapabilir.
    private static void isiAlanKontrolu(Siparis siparis, Long calisanId, boolean patron) {
        if (!patron && siparis.getOlcuyuAlan() != null && !siparis.getOlcuyuAlan().getId().equals(calisanId)) {
            throw new AccessDeniedException("Bu siparişin işini başka bir çalışan alıyor"); // 403
        }
    }

    // Ölçüye gideceği belli olan kişi; kimse almadıysa null
    private Long olcuyeGidenId(Long siparisId) {
        return sahaIsiRepository.findBySiparisIdAndTur(siparisId, SahaIsiTuru.OLCU)
                .map(SahaIsi::getGiden)
                .map(Calisan::getId)
                .orElse(null);
    }

    // Kalemin fiyatını verilen ölçülerle hesaplar (Strategy) ve kaleme yazar. Sipariş oluşturma ve ölçü girişi kullanır.
    // Kâr kuralı yoksa kâr 0 sayılır (fiyat = maliyet) ve patron uyarısı eklenir (karar, 12 Aralık).
    private void fiyatHesapla(Long dukkanId, SiparisKalemi kalem, List<OlcuIstegi> olcuIstekleri,
                              List<String> patronUyarilari) {
        UrunTuru urunTuru = kalem.getUrunTuru();
        Optional<KarKurali> karKurali = karKuraliService.urunTuruKarKuraliBul(dukkanId, urunTuru.getId());
        if (karKurali.isEmpty()) {
            tekKezEkle(patronUyarilari,
                    urunTuru.getAd() + " için kâr kuralı tanımlı değil, fiyat maliyet üzerinden hesaplandı");
        }
        // Dikiş sadece kumaşlı kalemde: dahili listede adı "Dikiş" olan satır (yoksa 400)
        DahiliFiyatKalemi dikis = kalem instanceof KumasliKalem ? dahiliFiyatKalemiService.dikisKalemi(dukkanId) : null;
        StorTuru storTuru = kalem instanceof MekanizmaliKalem ? ((MekanizmaliKalem) kalem).getStorTuru() : null;

        List<OlcuGirdisi> olcuGirdileri = new ArrayList<>();
        for (OlcuIstegi olcuIstegi : olcuIstekleri) {
            olcuGirdileri.add(new OlcuGirdisi(olcuIstegi.en(), olcuIstegi.boy(), olcuIstegi.pileOrani()));
        }
        FiyatGirdisi girdi = new FiyatGirdisi(
                olcuGirdileri,
                kalem.katalogKalemi().getFiyat(),                  // Kumaş/model alış fiyatı
                dikis == null ? null : dikis.getBirimFiyat(),
                dikis == null ? null : dikis.getHesapBirimi(),
                // Kural yoksa birim METRE: 0 x metre = 0 ve boy istemez (METREKARE boy isterdi)
                karKurali.map(KarKurali::getBirim).orElse(KarBirimi.METRE),
                karKurali.map(KarKurali::getTutar).orElse(BigDecimal.ZERO),
                storTuru);
        FiyatHesaplayici hesaplayici = fabrikaSecici.sec(urunTuru.getAile(), storTuru).hesaplayiciOlustur();
        FiyatSonucu sonuc = hesaplayici.hesapla(girdi);

        siparisMapper.fiyatlariYaz(kalem, sonuc);
        if (kalem instanceof KumasliKalem) {
            ((KumasliKalem) kalem).setKumasMetresi(sonuc.getKumasMetresi());
        }
    }

    // Cevabı hazırlar: siparişin bütün ölçüleri tek sorguda okunur ve kalemlere dağıtılır, uyarılar role göre eklenir.
    // Ölçüler kaydedildikten sonra çağrılır (sorgu çalışmadan önce Hibernate bekleyen kayıtları veritabanına yazar).
    private SiparisResponse cevapHazirla(Siparis siparis, List<SiparisKalemi> kalemler,
                                         List<String> patronUyarilari, boolean patron) {
        Map<Long, List<Olcu>> olculerKalemBasina = new HashMap<>();
        for (Olcu olcu : olcuRepository.findByKalemSiparisIdOrderById(siparis.getId())) {
            // computeIfAbsent: kalemin listesi yoksa yeni liste açar, sonra ölçüyü ekler
            olculerKalemBasina.computeIfAbsent(olcu.getKalem().getId(), k -> new ArrayList<>()).add(olcu);
        }
        return siparisMapper.siparisCevabi(siparis, kalemler, olculerKalemBasina,
                sahaIsiRepository.findBySiparisIdOrderById(siparis.getId()),
                uyarilariHazirla(kalemler, patronUyarilari, patron), patron);
    }

    // Fiyatı hesaplanmış kalemlerin toplamı; hiçbir kalemin fiyatı yoksa boş (null)
    private static BigDecimal toplamUcret(List<SiparisKalemi> kalemler) {
        BigDecimal toplam = null;
        for (SiparisKalemi kalem : kalemler) {
            if (kalem.getSatisFiyati() != null) {
                toplam = toplam == null ? kalem.getSatisFiyati() : toplam.add(kalem.getSatisFiyati());
            }
        }
        return toplam;
    }

    // Ölçüsü olmayan kalemler için uyarı herkese; kâr kuralı uyarıları sadece patrona
    private static List<String> uyarilariHazirla(List<SiparisKalemi> kalemler, List<String> patronUyarilari,
                                                 boolean patron) {
        List<String> uyarilar = new ArrayList<>();
        for (SiparisKalemi kalem : kalemler) {
            if (kalem.getSatisFiyati() == null) {
                uyarilar.add(kalem.getOdaAdi() + " / " + kalem.getUrunTuru().getAd()
                        + ": ölçü yok, ücrete dahil değil");
            }
        }
        if (patron) {
            uyarilar.addAll(patronUyarilari);
        }
        return uyarilar;
    }

    // Aynı uyarı birden fazla kalemde geçerse bir kez yazılır
    private static void tekKezEkle(List<String> liste, String mesaj) {
        if (!liste.contains(mesaj)) {
            liste.add(mesaj);
        }
    }

}
