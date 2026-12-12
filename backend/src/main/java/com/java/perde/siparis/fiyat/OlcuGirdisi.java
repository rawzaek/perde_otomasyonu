package com.java.perde.siparis.fiyat;

import java.math.BigDecimal;

/**
 * Fiyat hesabına giren tek bir camın ölçüsü. Entity değil, sade bir veri kutusudur:
 * hesaplayıcılar veritabanına dokunmaz, ihtiyaç duydukları değerler buradan gelir.
 * Boyutlar santimetredir. Değişmez: oluşturulduktan sonra alanları değiştirilemez.
 */
public final class OlcuGirdisi {

    private final BigDecimal en;        // cm
    private final BigDecimal boy;       // cm; korniş gibi sadece enle ölçülen ürünlerde boş olabilir
    private final BigDecimal pileOrani; // Ör. 2.5; sadece kumaşlı ürünlerde dolu

    public OlcuGirdisi(BigDecimal en, BigDecimal boy, BigDecimal pileOrani) {
        this.en = en;
        this.boy = boy;
        this.pileOrani = pileOrani;
    }

    public BigDecimal getEn() {
        return en;
    }

    public BigDecimal getBoy() {
        return boy;
    }

    public BigDecimal getPileOrani() {
        return pileOrani;
    }

}
