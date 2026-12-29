package com.java.perde.siparis.fabrika;

import com.java.perde.katalog.enums.StorTuru;
import com.java.perde.katalog.enums.UrunAilesi;
import com.java.perde.ortak.exception.IsKuraliException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Ürün ailesine göre hangi fabrikanın kullanılacağını seçer. Siparişte aileye bakan tek switch burasıdır:
 * yeni bir ürün eklenince yeni fabrika yazılır ve buraya bir satır eklenir, servis değişmez.
 */
@Component
@RequiredArgsConstructor
public class UrunFabrikasiSecici {

    private final KumasliUrunFabrikasi kumasliUrunFabrikasi;
    private final StorFabrikasi storFabrikasi;
    private final JaluziFabrikasi jaluziFabrikasi;
    private final KornisFabrikasi kornisFabrikasi;

    // Mekanizmalı ailede stor ile jaluziyi storTuru ayırır (karar, 12 Aralık):
    // doluysa (NORMAL/ZEBRA) stor, boşsa jaluzi.
    public UrunFabrikasi sec(UrunAilesi aile, StorTuru storTuru) {
        switch (aile) {
            case KUMASLI:
                storTuruBosOlmali(storTuru);
                return kumasliUrunFabrikasi;
            case MEKANIZMALI:
                return storTuru != null ? storFabrikasi : jaluziFabrikasi;
            case METRELIK:
                storTuruBosOlmali(storTuru);
                return kornisFabrikasi;
            case TADILAT: // Katalogdan ürün seçilmez; TadilatKalemiBuilder ile kendi siparişinde kurulur
                throw new IsKuraliException("Tadilat normal siparişe eklenmez, ayrı tadilat siparişi açılır");
            default:
                throw new IsKuraliException("Bu ürün ailesi için sipariş alınamıyor: " + aile);
        }
    }

    // Stor türü sadece stor kaleminde anlamlı; başka kalemde girilirse yanlışlık olduğu söylenir
    private static void storTuruBosOlmali(StorTuru storTuru) {
        if (storTuru != null) {
            throw new IsKuraliException("Stor türü sadece stor kaleminde girilir");
        }
    }

}
