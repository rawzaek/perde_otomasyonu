package com.java.perde.siparis.fiyat;

import java.math.BigDecimal;
import java.util.List;

/**
 * Jaluzi.
 * Alış = model alış fiyatı (m² başı) x Σ (en x boy metrekare). Katsayı yoktur.
 * İşçilik yoktur. Kâr = kâr kuralı; METREKARE ise alanla, METRE ise toplam enle (metre) çarpılır.
 * Kumaş metresi yoktur: fabrikaya en ve boy söylenir.
 */
public class JaluziFiyatHesaplayici implements FiyatHesaplayici {

    @Override
    public FiyatSonucu hesapla(FiyatGirdisi girdi) {
        List<OlcuGirdisi> olculer = FiyatYardimcisi.olculer(girdi);
        BigDecimal metrekare = FiyatYardimcisi.toplamMetrekare(olculer);

        BigDecimal alis = FiyatYardimcisi.zorunlu(girdi.getMalzemeAlisFiyati(), "Model alış fiyatı")
                .multiply(metrekare);
        BigDecimal kar = FiyatYardimcisi.karHesapla(girdi, FiyatYardimcisi.toplamEnMetre(olculer));

        return new FiyatSonucu(
                FiyatYardimcisi.paraYuvarla(alis),
                FiyatYardimcisi.paraYuvarla(BigDecimal.ZERO),
                FiyatYardimcisi.paraYuvarla(kar),
                null);
    }

}
