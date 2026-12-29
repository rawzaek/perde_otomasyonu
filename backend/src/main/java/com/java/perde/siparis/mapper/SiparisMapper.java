package com.java.perde.siparis.mapper;

import com.java.perde.katalog.entity.KatalogKalemi;
import com.java.perde.katalog.enums.StorTuru;
import com.java.perde.siparis.dto.request.OlcuIstegi;
import com.java.perde.siparis.dto.response.FabrikaListesiResponse;
import com.java.perde.siparis.dto.response.OlcuResponse;
import com.java.perde.siparis.dto.response.SahaIsiResponse;
import com.java.perde.siparis.dto.response.SiparisDurumResponse;
import com.java.perde.siparis.dto.response.SiparisKalemiResponse;
import com.java.perde.siparis.dto.response.SiparisOzetResponse;
import com.java.perde.siparis.dto.response.SiparisResponse;
import com.java.perde.siparis.dto.response.TadilatResponse;
import com.java.perde.siparis.entity.KumasliKalem;
import com.java.perde.siparis.entity.MekanizmaliKalem;
import com.java.perde.siparis.entity.Olcu;
import com.java.perde.siparis.entity.SahaIsi;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.entity.SiparisKalemi;
import com.java.perde.siparis.entity.TadilatKalemi;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.fiyat.FiyatSonucu;
import com.java.perde.uyelik.dto.response.AdresResponse;
import com.java.perde.uyelik.entity.Adres;
import com.java.perde.uyelik.entity.Calisan;
import com.java.perde.uyelik.entity.Musteri;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Sipariş için DTO ile entity arasında dönüşümler. Kayıt ve katalog araması servisin işidir. */
@Component
public class SiparisMapper {

    // İstekteki ölçüyü kaleme bağlı bir Olcu'ya çevirir. kesin: evde alınan ölçü mü (true) yoksa tahmini mi (false).
    public Olcu olcuOlustur(OlcuIstegi istek, SiparisKalemi kalem, boolean kesin) {
        Olcu olcu = new Olcu();
        olcu.setKalem(kalem);
        olcu.setEn(istek.en());
        olcu.setBoy(istek.boy());
        olcu.setPileOrani(istek.pileOrani());
        olcu.setCamAciklamasi(istek.camAciklamasi() == null ? null : istek.camAciklamasi().trim());
        olcu.setKesinOlcu(kesin);
        return olcu;
    }

    // Hesaplanan fiyatları kaleme kopyalar: katalog fiyatı sonradan değişse de siparişin fiyatı değişmez.
    public void fiyatlariYaz(SiparisKalemi kalem, FiyatSonucu sonuc) {
        kalem.setAlisFiyati(sonuc.getAlisFiyati());
        kalem.setIscilikUcreti(sonuc.getIscilikUcreti());
        kalem.setKarTutari(sonuc.getKarTutari());
        kalem.setSatisFiyati(sonuc.getSatisFiyati());
    }

    // maliyetGorunur false ise (eleman) alış, işçilik ve kâr boş döner; satış fiyatı ve ücret görünür.
    // olculerKalemBasina: kalem id -> o kalemin ölçüleri. uyarilar servis tarafından role göre hazırlanmış gelir.
    public SiparisResponse siparisCevabi(Siparis siparis, List<SiparisKalemi> kalemler,
                                         Map<Long, List<Olcu>> olculerKalemBasina, List<SahaIsi> sahaIsleri,
                                         List<String> uyarilar, boolean maliyetGorunur) {
        List<SiparisKalemiResponse> kalemCevaplari = new ArrayList<>();
        for (SiparisKalemi kalem : kalemler) {
            List<Olcu> olculer = olculerKalemBasina.getOrDefault(kalem.getId(), List.of());
            kalemCevaplari.add(kalemCevabi(kalem, olculer, maliyetGorunur));
        }
        Calisan olcuyuAlan = siparis.getOlcuyuAlan();
        Adres adres = siparis.getAdres(); // LAZY: servis bu metodu transaction içinde çağırır
        return new SiparisResponse(
                siparis.getId(),
                siparis.getMusteri().getId(),
                siparis.getMusteri().getAd() + " " + siparis.getMusteri().getSoyad(),
                adres.getId(),
                adresCevabi(adres),
                siparis.getDurum(),
                siparis.isTadilat(),
                siparis.getIptalGerekcesi(),
                siparis.getTahminiUcret(),
                olcuyuAlan == null ? null : olcuyuAlan.getId(),
                olcuyuAlan == null ? null : olcuyuAlan.getAd() + " " + olcuyuAlan.getSoyad(),
                sahaIsleri.stream().map(this::sahaIsiCevabi).toList(),
                kalemCevaplari,
                uyarilar
        );
    }

    // Adresi cevaba çevirir (müşteri cevabındaki AdresResponse ile aynı biçim)
    private AdresResponse adresCevabi(Adres adres) {
        return new AdresResponse(adres.getId(), adres.getBaslik(), adres.getIl(), adres.getIlce(),
                adres.getMahalle(), adres.getAcikAdres());
    }

    private SiparisKalemiResponse kalemCevabi(SiparisKalemi kalem, List<Olcu> olculer, boolean maliyetGorunur) {
        KatalogKalemi katalogKalemi = kalem.katalogKalemi(); // Alt sınıf kendi kumaşını/modelini verir
        // Kumaş metresi sadece kumaşlı kalemde, stor türü sadece mekanizmalı kalemde vardır
        BigDecimal kumasMetresi = kalem instanceof KumasliKalem ? ((KumasliKalem) kalem).getKumasMetresi() : null;
        StorTuru storTuru = kalem instanceof MekanizmaliKalem ? ((MekanizmaliKalem) kalem).getStorTuru() : null;
        TadilatKalemi tadilat = kalem instanceof TadilatKalemi ? (TadilatKalemi) kalem : null;
        return new SiparisKalemiResponse(
                kalem.getId(),
                kalem.getUrunTuru().getId(),
                kalem.getUrunTuru().getAd(),
                kalem.getUrunTuru().getAile(),
                tadilat == null ? katalogKalemi.getId() : null,
                tadilat == null ? katalogKalemi.getAd() : tadilat.getPerdeTuru().getAd(),
                kalem.getOdaAdi(),
                storTuru,
                kumasMetresi,
                maliyetGorunur ? kalem.getAlisFiyati() : null,
                maliyetGorunur ? kalem.getIscilikUcreti() : null,
                maliyetGorunur ? kalem.getKarTutari() : null,
                kalem.getSatisFiyati(),
                olculer.stream().map(this::olcuCevabi).toList(),
                tadilat == null ? null : tadilatCevabi(tadilat),
                kalem.getFabrikaSiparisZamani(),
                kalem.isFabrikaIptaliBekliyor()
        );
    }

    // Fabrika listesindeki satır: hangi siparişin hangi odası için, ne kadar
    public FabrikaListesiResponse.Kalem fabrikaKalemiCevabi(SiparisKalemi kalem, List<Olcu> olculer) {
        Musteri musteri = kalem.getSiparis().getMusteri();
        return new FabrikaListesiResponse.Kalem(kalem.getId(), kalem.getSiparis().getId(),
                musteri.getAd() + " " + musteri.getSoyad(), kalem.getOdaAdi(), kalem.getUrunTuru().getAd(),
                kalem instanceof MekanizmaliKalem mekanizmali ? mekanizmali.getStorTuru() : null,
                kalem instanceof KumasliKalem kumasli ? kumasli.getKumasMetresi() : null,
                olculer.stream().map(this::olcuCevabi).toList(), kalem.getFabrikaSiparisZamani());
    }

    private OlcuResponse olcuCevabi(Olcu olcu) {
        return new OlcuResponse(olcu.getId(), olcu.getEn(), olcu.getBoy(), olcu.getPileOrani(),
                olcu.getCamAciklamasi(), olcu.isKesinOlcu());
    }

    private TadilatResponse tadilatCevabi(TadilatKalemi kalem) {
        return new TadilatResponse(kalem.getPerdeTuru(), kalem.getAciklama(), kalem.getIslemler().stream()
                .map(i -> new TadilatResponse.Islem(i.getId(), i.getTur(), i.getTur().getAd(), i.getAdet(),
                        i.getYeniOlcu(), i.getBirimFiyat(), i.getTutar()))
                .toList());
    }

    // Liste satırı. Müşteri listeleme sorgusunda birlikte yüklenmiş olmalı (ek sorgu olmasın diye).
    // sahaIsi: siparişin şu an beklediği işin kaydı, yoksa null.
    public SiparisOzetResponse ozetCevabi(Siparis siparis, long kalemSayisi, SahaIsi sahaIsi) {
        return new SiparisOzetResponse(
                siparis.getId(),
                siparis.getMusteri().getId(),
                siparis.getMusteri().getAd() + " " + siparis.getMusteri().getSoyad(),
                siparis.getDurum(),
                siparis.isTadilat(),
                siparis.getTahminiUcret(),
                kalemSayisi,
                siparis.getOlusturulmaZamani(),
                sahaIsi == null ? null : sahaIsiCevabi(sahaIsi)
        );
    }

    public SahaIsiResponse sahaIsiCevabi(SahaIsi is) {
        Calisan giden = is.getGiden();
        return new SahaIsiResponse(is.getTur(), is.getRandevuZamani(),
                giden == null ? null : giden.getId(),
                giden == null ? null : giden.getAd() + " " + giden.getSoyad());
    }

    public SiparisDurumResponse durumCevabi(Siparis siparis, SiparisDurumKodu oncekiDurum) {
        return new SiparisDurumResponse(siparis.getId(), oncekiDurum, siparis.getDurum());
    }

}
