package com.java.perde.siparis.mapper;

import com.java.perde.katalog.entity.KatalogKalemi;
import com.java.perde.katalog.enums.StorTuru;
import com.java.perde.siparis.dto.request.OlcuIstegi;
import com.java.perde.siparis.dto.response.SiparisDurumResponse;
import com.java.perde.siparis.dto.response.SiparisKalemiResponse;
import com.java.perde.siparis.dto.response.SiparisResponse;
import com.java.perde.siparis.entity.KumasliKalem;
import com.java.perde.siparis.entity.MekanizmaliKalem;
import com.java.perde.siparis.entity.Olcu;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.entity.SiparisKalemi;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.fiyat.FiyatSonucu;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Sipariş için DTO ile entity arasında dönüşümler. Kayıt ve katalog araması servisin işidir. */
@Component
public class SiparisMapper {

    // İstekteki tahmini ölçüyü kaleme bağlı bir Olcu'ya çevirir (kesinOlcu varsayılan olarak false kalır).
    public Olcu olcuOlustur(OlcuIstegi istek, SiparisKalemi kalem) {
        Olcu olcu = new Olcu();
        olcu.setKalem(kalem);
        olcu.setEn(istek.en());
        olcu.setBoy(istek.boy());
        olcu.setPileOrani(istek.pileOrani());
        olcu.setCamAciklamasi(istek.camAciklamasi() == null ? null : istek.camAciklamasi().trim());
        return olcu;
    }

    // Hesaplanan fiyatları kaleme kopyalar: katalog fiyatı sonradan değişse de siparişin fiyatı değişmez.
    public void fiyatlariYaz(SiparisKalemi kalem, FiyatSonucu sonuc) {
        kalem.setAlisFiyati(sonuc.getAlisFiyati());
        kalem.setIscilikUcreti(sonuc.getIscilikUcreti());
        kalem.setKarTutari(sonuc.getKarTutari());
        kalem.setSatisFiyati(sonuc.getSatisFiyati());
    }

    // kalemler ve secilenKatalogKalemleri aynı sıradadır (i. kalemin kumaşı/modeli i. sıradadır).
    // maliyetGorunur false ise (eleman) alış, işçilik, kâr ve uyarılar boş döner; satış fiyatı ve tahmini ücret görünür.
    public SiparisResponse siparisCevabi(Siparis siparis, List<SiparisKalemi> kalemler,
                                         List<KatalogKalemi> secilenKatalogKalemleri, List<String> uyarilar,
                                         boolean maliyetGorunur) {
        List<SiparisKalemiResponse> kalemCevaplari = new ArrayList<>();
        for (int i = 0; i < kalemler.size(); i++) {
            kalemCevaplari.add(kalemCevabi(kalemler.get(i), secilenKatalogKalemleri.get(i), maliyetGorunur));
        }
        return new SiparisResponse(
                siparis.getId(),
                siparis.getMusteri().getId(),
                siparis.getMusteri().getAd() + " " + siparis.getMusteri().getSoyad(),
                siparis.getAdres().getId(),
                siparis.getDurum(),
                siparis.getTahminiUcret(),
                kalemCevaplari,
                maliyetGorunur ? uyarilar : List.of()
        );
    }

    private SiparisKalemiResponse kalemCevabi(SiparisKalemi kalem, KatalogKalemi katalogKalemi, boolean maliyetGorunur) {
        // Kumaş metresi sadece kumaşlı kalemde vardır
        BigDecimal kumasMetresi = kalem instanceof KumasliKalem
                ? ((KumasliKalem) kalem).getKumasMetresi()
                : null;
        StorTuru storTuru = kalem instanceof MekanizmaliKalem
                ? ((MekanizmaliKalem) kalem).getStorTuru()
                : null;
        return new SiparisKalemiResponse(
                kalem.getId(),
                kalem.getUrunTuru().getId(),
                kalem.getUrunTuru().getAd(),
                kalem.getUrunTuru().getAile(),
                katalogKalemi.getId(),
                katalogKalemi.getAd(),
                kalem.getOdaAdi(),
                storTuru,
                kumasMetresi,
                maliyetGorunur ? kalem.getAlisFiyati() : null,
                maliyetGorunur ? kalem.getIscilikUcreti() : null,
                maliyetGorunur ? kalem.getKarTutari() : null,
                kalem.getSatisFiyati()
        );
    }

    public SiparisDurumResponse durumCevabi(Siparis siparis, SiparisDurumKodu oncekiDurum) {
        return new SiparisDurumResponse(siparis.getId(), oncekiDurum, siparis.getDurum());
    }

}
