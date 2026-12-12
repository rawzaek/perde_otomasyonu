package com.java.perde.katalog.enums;

/**
 * Ürünün hangi ailede olduğu; fiyat ve sipariş kuralları aileye göre değişir.
 * Ürün türü (Tül, Fon, Stor, Jaluzi, Korniş gibi) patron tarafından veri olarak eklenir ve bir aileye bağlanır.
 */
public enum UrunAilesi {
    KUMASLI,        // Tül, fon, güneşlik: metre x pile, terziye gider
    MEKANIZMALI,    // Stor, jaluzi: en x boy
    METRELIK,       // Korniş
    TADILAT         // Mevcut perdede değişiklik
}
