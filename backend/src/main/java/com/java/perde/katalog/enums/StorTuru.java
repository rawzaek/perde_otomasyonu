package com.java.perde.katalog.enums;

/**
 * Stor türü. Zebra ayrı bir ürün türü değildir; zebrada kumaş iki kat gittiği için katsayısı 2'dir.
 */
public enum StorTuru {
    NORMAL(1),
    ZEBRA(2);

    private final int kumasKatsayisi;

    StorTuru(int kumasKatsayisi) {
        this.kumasKatsayisi = kumasKatsayisi;
    }

    public int getKumasKatsayisi() {
        return kumasKatsayisi;
    }
}
