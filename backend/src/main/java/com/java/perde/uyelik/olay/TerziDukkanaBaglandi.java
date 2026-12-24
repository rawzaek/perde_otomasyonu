package com.java.perde.uyelik.olay;

/** Terzi bir dükkana bağlanınca yayınlanır. Üretim modülü dinler ve terzinin fiyat listesini o dükkan için kopyalar. */
public record TerziDukkanaBaglandi(
        Long terziId,
        Long dukkanId
) {
}
