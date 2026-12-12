package com.java.perde.siparis.fiyat;

import com.java.perde.katalog.enums.StorTuru;
import com.java.perde.katalog.enums.UrunAilesi;
import com.java.perde.ortak.exception.IsKuraliException;

/**
 * Kalemin ürün ailesine bakıp hangi fiyat hesaplayıcının (Strategy) kullanılacağını seçer.
 * Strategy deseninde stratejiyi seçen taraf ("istemci") burasıdır; hesaplayıcılar birbirini bilmez.
 * Abstract Factory (ürün ailesine göre kalem + hesaplayıcı + ilk durum) Sprint 6'da bunun yerini alabilir.
 * Hesaplayıcıların alanı (durumu) olmadığı için her biri bir kez oluşturulup tekrar kullanılır.
 */
public class FiyatHesaplayiciSecici {

    private final FiyatHesaplayici kumasliPerde = new KumasliPerdeFiyatHesaplayici();
    private final FiyatHesaplayici stor = new StorFiyatHesaplayici();
    private final FiyatHesaplayici jaluzi = new JaluziFiyatHesaplayici();
    private final FiyatHesaplayici kornis = new KornisFiyatHesaplayici();

    // Mekanizmalı ailede stor ile jaluziyi storTuru ayırır (karar, 12 Aralık):
    // storTuru doluysa (NORMAL/ZEBRA) stor, boşsa jaluzi hesaplayıcı kullanılır.
    public FiyatHesaplayici sec(UrunAilesi aile, StorTuru storTuru) {
        switch (aile) {
            case KUMASLI:
                return kumasliPerde;
            case MEKANIZMALI:
                return storTuru != null ? stor : jaluzi;
            case METRELIK:
                return kornis;
            default:
                throw new IsKuraliException("Bu ürün ailesi için sipariş henüz alınamıyor: " + aile);
        }
    }

}
