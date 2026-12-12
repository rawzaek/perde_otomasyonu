package com.java.perde.siparis.fiyat;

/**
 * Strategy deseni: her ürün ailesinin fiyat hesabı ayrı bir sınıftır, hepsi bu arayüzü gerçekleştirir.
 * Hangisinin kullanılacağını hesaplayıcının kendisi değil, onu çağıran taraf seçer.
 * Hesaplayıcılar veritabanına ve Spring'e dokunmaz; gerekli her şey FiyatGirdisi ile gelir.
 */
public interface FiyatHesaplayici {

    FiyatSonucu hesapla(FiyatGirdisi girdi);

}
