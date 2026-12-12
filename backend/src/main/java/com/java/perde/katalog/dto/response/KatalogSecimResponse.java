package com.java.perde.katalog.dto.response;

import java.util.List;

/**
 * Sipariş formunun ihtiyacı olan katalog, tek cevapta.
 * Ürün türünün ailesi hangi listeden seçileceğini söyler:
 * KUMASLI -> kumaslar, MEKANIZMALI -> storJaluziModelleri (urunTuruId eşleşenler), METRELIK -> kornisModelleri.
 */
public record KatalogSecimResponse(
        List<UrunTuruResponse> urunTurleri,
        List<SecimKalemiResponse> kumaslar,
        List<SecimKalemiResponse> storJaluziModelleri,
        List<SecimKalemiResponse> kornisModelleri
) {
}
