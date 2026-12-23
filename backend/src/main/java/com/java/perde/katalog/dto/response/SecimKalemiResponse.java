package com.java.perde.katalog.dto.response;

/**
 * Sipariş formunda seçilecek bir katalog kaydı (kumaş, stor/jaluzi modeli ya da korniş modeli).
 * Fiyat ve tedarikçi bilerek yok: bu liste elemana da açık, eleman alış fiyatını görmez.
 * urunTuruId sadece stor/jaluzi modelinde dolu (model hangi ürün türüne ait); diğerlerinde boş.
 */
public record SecimKalemiResponse(
        Long id,
        String kod,
        String ad,
        Long urunTuruId,
        boolean gorselVar // Fotoğrafı yüklenmiş mi
) {
}
