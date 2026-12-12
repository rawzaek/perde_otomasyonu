package com.java.perde.siparis.fiyat;

import com.java.perde.katalog.enums.KarBirimi;
import com.java.perde.ortak.exception.IsKuraliException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Hesaplayıcıların ortak ölçü ve para işleri. Sadece bu pakette kullanılır (paket-içi görünür).
 * Ölçüler santimetre gelir, hesap metreyle yapılır. Para sonuçları 2 basamağa yuvarlanır (HALF_UP).
 */
final class FiyatYardimcisi {

    private static final BigDecimal YUZ = new BigDecimal("100");

    private FiyatYardimcisi() {
        // Nesnesi üretilmesin diye
    }

    // Boş değer gelirse hesaplayıcı çökmesin, anlaşılır bir hata gitsin
    static <T> T zorunlu(T deger, String ad) {
        if (deger == null) {
            throw new IsKuraliException(ad + " gerekli");
        }
        return deger;
    }

    static List<OlcuGirdisi> olculer(FiyatGirdisi girdi) {
        List<OlcuGirdisi> olculer = girdi.getOlculer();
        if (olculer == null || olculer.isEmpty()) {
            throw new IsKuraliException("Fiyat hesabı için en az bir ölçü gerekli");
        }
        return olculer;
    }

    static BigDecimal santimetreyiMetreye(BigDecimal santimetre) {
        return santimetre.divide(YUZ, 6, RoundingMode.HALF_UP);
    }

    // Bütün camların eninin toplamı (metre)
    static BigDecimal toplamEnMetre(List<OlcuGirdisi> olculer) {
        BigDecimal toplam = BigDecimal.ZERO;
        for (OlcuGirdisi olcu : olculer) {
            toplam = toplam.add(santimetreyiMetreye(zorunlu(olcu.getEn(), "En")));
        }
        return toplam;
    }

    // Bütün camların en x boy alanlarının toplamı (metrekare)
    static BigDecimal toplamMetrekare(List<OlcuGirdisi> olculer) {
        BigDecimal toplam = BigDecimal.ZERO;
        for (OlcuGirdisi olcu : olculer) {
            BigDecimal en = santimetreyiMetreye(zorunlu(olcu.getEn(), "En"));
            BigDecimal boy = santimetreyiMetreye(zorunlu(olcu.getBoy(), "Boy"));
            toplam = toplam.add(en.multiply(boy));
        }
        return toplam;
    }

    // Kumaş metresi = her camın eni (metre) x pile oranı, hepsinin toplamı
    static BigDecimal kumasMetresi(List<OlcuGirdisi> olculer) {
        BigDecimal toplam = BigDecimal.ZERO;
        for (OlcuGirdisi olcu : olculer) {
            BigDecimal en = santimetreyiMetreye(zorunlu(olcu.getEn(), "En"));
            toplam = toplam.add(en.multiply(zorunlu(olcu.getPileOrani(), "Pile oranı")));
        }
        return toplam;
    }

    // Kâr kuralı METRE ise "metre" ile, METREKARE ise toplam metrekare ile çarpılır
    static BigDecimal karHesapla(FiyatGirdisi girdi, BigDecimal metre) {
        BigDecimal tutar = zorunlu(girdi.getKarBirimTutari(), "Kâr tutarı");
        KarBirimi birim = zorunlu(girdi.getKarBirimi(), "Kâr birimi");
        if (birim == KarBirimi.METRE) {
            return tutar.multiply(metre);
        }
        return tutar.multiply(toplamMetrekare(girdi.getOlculer()));
    }

    static BigDecimal paraYuvarla(BigDecimal tutar) {
        return tutar.setScale(2, RoundingMode.HALF_UP);
    }

}
