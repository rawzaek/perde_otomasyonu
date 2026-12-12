package com.java.perde.siparis.fiyat;

import com.java.perde.katalog.enums.StorTuru;

import java.math.BigDecimal;
import java.util.List;

/**
 * Stor (normal ve zebra).
 * Alış = model alış fiyatı (m² başı) x Σ (en x boy metrekare) x stor katsayısı (normal 1, zebra 2).
 * Zebra katsayısı maliyete (alış) uygulanır, kâra uygulanmaz.
 * İşçilik yoktur (terziye gitmez). Kâr = kâr kuralı; METREKARE ise alanla, METRE ise toplam enle (metre) çarpılır.
 * Kumaş metresi yoktur: fabrikaya en ve boy söylenir.
 */
public class StorFiyatHesaplayici implements FiyatHesaplayici {

    @Override
    public FiyatSonucu hesapla(FiyatGirdisi girdi) {
        List<OlcuGirdisi> olculer = FiyatYardimcisi.olculer(girdi);
        BigDecimal metrekare = FiyatYardimcisi.toplamMetrekare(olculer);

        StorTuru storTuru = girdi.getStorTuru();
        int katsayi = storTuru == null ? 1 : storTuru.getKumasKatsayisi();

        BigDecimal alis = FiyatYardimcisi.zorunlu(girdi.getMalzemeAlisFiyati(), "Model alış fiyatı")
                .multiply(metrekare)
                .multiply(BigDecimal.valueOf(katsayi));
        BigDecimal kar = FiyatYardimcisi.karHesapla(girdi, FiyatYardimcisi.toplamEnMetre(olculer));

        return new FiyatSonucu(
                FiyatYardimcisi.paraYuvarla(alis),
                FiyatYardimcisi.paraYuvarla(BigDecimal.ZERO),
                FiyatYardimcisi.paraYuvarla(kar),
                null);
    }

}
