package com.java.perde.siparis.fiyat;

import com.java.perde.katalog.enums.HesapBirimi;
import com.java.perde.ortak.exception.IsKuraliException;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kumaşlı ürünler (tül, fon, güneşlik).
 * Kumaş metresi = Σ (en metre x pile oranı).
 * Alış = kumaş alış fiyatı (metre başı) x kumaş metresi.
 * İşçilik = dikiş birim fiyatı x kumaş metresi. Dikiş sadece METRE başı ücretlendirilir; başka birim hata verir.
 * Kâr = kâr kuralı; METRE ise kumaş metresiyle, METREKARE ise en x boy alanıyla çarpılır.
 */
public class KumasliPerdeFiyatHesaplayici implements FiyatHesaplayici {

    @Override
    public FiyatSonucu hesapla(FiyatGirdisi girdi) {
        List<OlcuGirdisi> olculer = FiyatYardimcisi.olculer(girdi);
        BigDecimal kumasMetresi = FiyatYardimcisi.kumasMetresi(olculer);

        BigDecimal alis = FiyatYardimcisi.zorunlu(girdi.getMalzemeAlisFiyati(), "Kumaş alış fiyatı")
                .multiply(kumasMetresi);
        BigDecimal iscilik = dikisHesapla(girdi, kumasMetresi);
        BigDecimal kar = FiyatYardimcisi.karHesapla(girdi, kumasMetresi);

        return new FiyatSonucu(
                FiyatYardimcisi.paraYuvarla(alis),
                FiyatYardimcisi.paraYuvarla(iscilik),
                FiyatYardimcisi.paraYuvarla(kar),
                FiyatYardimcisi.paraYuvarla(kumasMetresi));
    }

    private BigDecimal dikisHesapla(FiyatGirdisi girdi, BigDecimal kumasMetresi) {
        BigDecimal birimFiyat = FiyatYardimcisi.zorunlu(girdi.getDikisBirimFiyati(), "Dikiş birim fiyatı");
        HesapBirimi birim = FiyatYardimcisi.zorunlu(girdi.getDikisHesapBirimi(), "Dikiş hesap birimi");
        if (birim != HesapBirimi.METRE) {
            throw new IsKuraliException("Dikiş metre başı ücretlendirilir, desteklenmeyen hesap birimi: " + birim);
        }
        return birimFiyat.multiply(kumasMetresi);
    }

}
