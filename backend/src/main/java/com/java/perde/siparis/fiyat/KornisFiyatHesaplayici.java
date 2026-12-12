package com.java.perde.siparis.fiyat;

import java.math.BigDecimal;
import java.util.List;

/**
 * Korniş (metrelik ürün).
 * Alış = korniş modelinin alış fiyatı (metre başı) x Σ en (metre). İşçilik yoktur.
 * Kâr = kâr kuralı; METRE ise toplam enle çarpılır (METREKARE seçilirse boy gerekir).
 * Korniş modelinin fiyatı metre başıdır (kesinleşti).
 */
public class KornisFiyatHesaplayici implements FiyatHesaplayici {

    @Override
    public FiyatSonucu hesapla(FiyatGirdisi girdi) {
        List<OlcuGirdisi> olculer = FiyatYardimcisi.olculer(girdi);
        BigDecimal metre = FiyatYardimcisi.toplamEnMetre(olculer);

        BigDecimal alis = FiyatYardimcisi.zorunlu(girdi.getMalzemeAlisFiyati(), "Korniş alış fiyatı")
                .multiply(metre);
        BigDecimal kar = FiyatYardimcisi.karHesapla(girdi, metre);

        return new FiyatSonucu(
                FiyatYardimcisi.paraYuvarla(alis),
                FiyatYardimcisi.paraYuvarla(BigDecimal.ZERO),
                FiyatYardimcisi.paraYuvarla(kar),
                null);
    }

}
