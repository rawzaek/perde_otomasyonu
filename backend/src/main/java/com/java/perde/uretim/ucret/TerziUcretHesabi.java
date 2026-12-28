package com.java.perde.uretim.ucret;

import com.java.perde.siparis.dto.response.SiparisKalemiResponse;
import com.java.perde.siparis.dto.response.SiparisResponse;
import com.java.perde.siparis.dto.response.TadilatResponse;
import com.java.perde.uretim.entity.TerziFiyatListesi;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * Terzinin bir dikiş işinden alacağı ücret, kendi fiyat listesine göre.
 * Normal siparişte: metre başı "Dikiş" fiyatı x toplam kumaş. Tadilatta: her işlemin fiyatı x adet, toplanır.
 * Listede fiyatı olmayan iş varsa ucret boştur ve adı eksikFiyatlar'da yazar; terzi o işi kabul edemez.
 * birimFiyat sadece normal siparişte doludur (tadilatta tek bir birim fiyat yoktur).
 */
public record TerziUcretHesabi(BigDecimal birimFiyat, BigDecimal ucret, List<String> eksikFiyatlar) {

    private static final String DIKIS = "Dikiş";

    // liste: terzinin bu dükkana özel fiyat listesi (yoksa boş)
    public static TerziUcretHesabi hesapla(Optional<TerziFiyatListesi> liste, SiparisResponse siparis,
                                           BigDecimal kumasMetresi) {
        return siparis.tadilat() ? tadilat(liste, siparis) : dikis(liste, kumasMetresi);
    }

    private static TerziUcretHesabi dikis(Optional<TerziFiyatListesi> liste, BigDecimal kumasMetresi) {
        return liste.flatMap(l -> l.isFiyati(DIKIS, true))
                .map(fiyat -> new TerziUcretHesabi(fiyat, yuvarla(fiyat.multiply(kumasMetresi)), List.of()))
                .orElseGet(() -> new TerziUcretHesabi(null, null, List.of(DIKIS)));
    }

    private static TerziUcretHesabi tadilat(Optional<TerziFiyatListesi> liste, SiparisResponse siparis) {
        BigDecimal toplam = BigDecimal.ZERO;
        Set<String> eksikler = new TreeSet<>(); // Aynı iş birden çok perdede olsa da bir kez yazılır
        for (SiparisKalemiResponse kalem : siparis.kalemler()) {
            if (!kalem.terziyeGider()) {
                continue; // Stor ve jaluzi tadilatı terzinin işi değil
            }
            for (TadilatResponse.Islem islem : kalem.tadilat().islemler()) {
                Optional<BigDecimal> fiyat = liste.flatMap(l -> l.isFiyati(islem.ad(), false));
                if (fiyat.isEmpty()) {
                    eksikler.add(islem.ad());
                } else {
                    toplam = toplam.add(fiyat.get().multiply(BigDecimal.valueOf(islem.adet())));
                }
            }
        }
        return new TerziUcretHesabi(null, eksikler.isEmpty() ? yuvarla(toplam) : null, List.copyOf(eksikler));
    }

    private static BigDecimal yuvarla(BigDecimal tutar) {
        return tutar.setScale(2, RoundingMode.HALF_UP);
    }

}
