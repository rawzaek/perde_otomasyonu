package com.java.perde.katalog.mapper;

import com.java.perde.katalog.dto.request.KornisModeliRequest;
import com.java.perde.katalog.dto.response.KornisModeliResponse;
import com.java.perde.katalog.entity.KornisModeli;
import com.java.perde.katalog.entity.Tedarikci;
import com.java.perde.uyelik.entity.Dukkan;
import org.springframework.stereotype.Component;

/** Korniş modeli için DTO ile entity arasında dönüşüm yapar; kaydetme servisin işidir. */
@Component
public class KornisModeliMapper {

    public KornisModeli olustur(KornisModeliRequest istek, Dukkan dukkan, Tedarikci tedarikci) {
        KornisModeli kornisModeli = new KornisModeli();
        kornisModeli.setDukkan(dukkan);
        guncelle(kornisModeli, istek, tedarikci);
        return kornisModeli;
    }

    // İstekteki değerleri mevcut korniş modelinin üzerine yazar (dükkan değişmez).
    public void guncelle(KornisModeli kornisModeli, KornisModeliRequest istek, Tedarikci tedarikci) {
        kornisModeli.setKod(istek.kod().trim());
        kornisModeli.setAd(istek.ad().trim());
        kornisModeli.setFiyat(istek.fiyat());
        kornisModeli.setTedarikci(tedarikci);
    }

    public KornisModeliResponse cevabaCevir(KornisModeli kornisModeli, boolean gorselVar) {
        return new KornisModeliResponse(
                kornisModeli.getId(),
                kornisModeli.getKod(),
                kornisModeli.getAd(),
                kornisModeli.getFiyat(),
                kornisModeli.getTedarikci().getId(),
                kornisModeli.getTedarikci().getAd(),
                gorselVar
        );
    }

}
