package com.java.perde.katalog.mapper;

import com.java.perde.katalog.dto.request.DahiliFiyatKalemiRequest;
import com.java.perde.katalog.dto.response.DahiliFiyatKalemiResponse;
import com.java.perde.katalog.entity.DahiliFiyatKalemi;
import com.java.perde.uyelik.entity.Dukkan;
import org.springframework.stereotype.Component;

/** Dahili fiyat kalemi için DTO ile entity arasında dönüşüm yapar; kaydetme servisin işidir. */
@Component
public class DahiliFiyatKalemiMapper {

    public DahiliFiyatKalemi olustur(DahiliFiyatKalemiRequest istek, Dukkan dukkan) {
        DahiliFiyatKalemi kalem = new DahiliFiyatKalemi();
        kalem.setDukkan(dukkan);
        guncelle(kalem, istek);
        return kalem;
    }

    // İstekteki değerleri mevcut kalemin üzerine yazar (dükkan değişmez).
    public void guncelle(DahiliFiyatKalemi kalem, DahiliFiyatKalemiRequest istek) {
        kalem.setAd(istek.ad().trim());
        kalem.setBirimFiyat(istek.birimFiyat());
        kalem.setHesapBirimi(istek.hesapBirimi());
    }

    public DahiliFiyatKalemiResponse cevabaCevir(DahiliFiyatKalemi kalem) {
        return new DahiliFiyatKalemiResponse(
                kalem.getId(), kalem.getAd(), kalem.getBirimFiyat(), kalem.getHesapBirimi());
    }

}
