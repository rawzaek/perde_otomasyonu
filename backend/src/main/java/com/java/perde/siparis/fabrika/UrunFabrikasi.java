package com.java.perde.siparis.fabrika;

import com.java.perde.katalog.entity.KatalogKalemi;
import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.katalog.enums.StorTuru;
import com.java.perde.siparis.entity.SiparisKalemi;
import com.java.perde.siparis.fiyat.FiyatHesaplayici;

/**
 * Abstract Factory deseni: birbirine ait nesneleri (sipariş kalemi + fiyat hesaplayıcısı) takım halinde veren fabrika.
 * Her ürün için ayrı bir fabrika sınıfı var; böylece ör. stor kalemiyle jaluzi hesaplayıcısı yanlışlıkla eşleşemez.
 * Çağıran taraf (SiparisServiceImpl) hangi fabrikayla çalıştığını bilmez, sadece bu arayüzü kullanır.
 */
public interface UrunFabrikasi {

    // Kalemin bağlanacağı katalog kaydı (kumaş, stor/jaluzi modeli ya da korniş modeli).
    // Kayıt yoksa ya da başka dükkanınsa 404, ürün türüyle uyuşmuyorsa 400.
    KatalogKalemi katalogKalemiGetir(Long dukkanId, UrunTuru urunTuru, Long katalogKalemiId);

    // Takımın 1. ürünü: yeni ve boş kalem, katalog kaydı bağlanmış. Her çağrıda yeni nesne (her oda ayrı kalem).
    // katalogKalemi aynı fabrikanın katalogKalemiGetir metodundan gelmelidir. storTuru sadece storda kullanılır.
    SiparisKalemi kalemOlustur(KatalogKalemi katalogKalemi, StorTuru storTuru);

    // Takımın 2. ürünü: bu kalemin fiyatını hesaplayan strateji (Strategy deseni)
    FiyatHesaplayici hesaplayiciOlustur();

}
