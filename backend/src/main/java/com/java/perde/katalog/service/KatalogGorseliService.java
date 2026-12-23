package com.java.perde.katalog.service;

import com.java.perde.katalog.dto.response.GorselIcerigi;
import com.java.perde.katalog.entity.KatalogKalemi;
import com.java.perde.katalog.enums.GorselBoyutu;

/** Katalog fotoğrafı iş mantığı arayüzü. K: fotoğrafın ait olduğu kalem (Kumas, StorJaluziModeli, KornisModeli). */
public interface KatalogGorseliService<K extends KatalogKalemi> {

    // Kalemin fotoğrafını kaydeder; varsa yenisiyle değiştirir. Dosyalar JPEG ya da PNG olmalıdır.
    void kaydet(Long dukkanId, Long kalemId, byte[] buyuk, byte[] kucuk);

    // Fotoğrafı istenen boyda getirir. Fotoğraf yoksa ya da kalem başka dükkanınsa "bulunamadı" hatası verir.
    GorselIcerigi getir(Long dukkanId, Long kalemId, GorselBoyutu boyut);

    // Fotoğrafı siler. Fotoğraf zaten yoksa hata vermez.
    void sil(Long dukkanId, Long kalemId);

}
