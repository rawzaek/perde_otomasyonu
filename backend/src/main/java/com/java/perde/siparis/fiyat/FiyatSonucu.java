package com.java.perde.siparis.fiyat;

import java.math.BigDecimal;

/**
 * Bir kalemin hesaplanmış fiyatı. Alanlar SiparisKalemi'ndeki fiyat sütunlarına kopyalanır.
 * Satış fiyatı ayrıca verilmez, alış + işçilik + kâr toplamından kendisi hesaplanır (tutarsızlık olmasın diye).
 * Kumaş metresi sadece kumaşlı üründe vardır; stor, jaluzi ve kornişte boştur (fabrikaya en ve boy söylenir).
 */
public final class FiyatSonucu {

    private final BigDecimal alisFiyati;
    private final BigDecimal iscilikUcreti;
    private final BigDecimal karTutari;
    private final BigDecimal satisFiyati;
    private final BigDecimal kumasMetresi; // Boş olabilir

    public FiyatSonucu(BigDecimal alisFiyati, BigDecimal iscilikUcreti, BigDecimal karTutari, BigDecimal kumasMetresi) {
        this.alisFiyati = alisFiyati;
        this.iscilikUcreti = iscilikUcreti;
        this.karTutari = karTutari;
        this.satisFiyati = alisFiyati.add(iscilikUcreti).add(karTutari);
        this.kumasMetresi = kumasMetresi;
    }

    public BigDecimal getAlisFiyati() {
        return alisFiyati;
    }

    public BigDecimal getIscilikUcreti() {
        return iscilikUcreti;
    }

    public BigDecimal getKarTutari() {
        return karTutari;
    }

    public BigDecimal getSatisFiyati() {
        return satisFiyati;
    }

    public BigDecimal getKumasMetresi() {
        return kumasMetresi;
    }

}
