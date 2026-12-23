package com.java.perde.katalog.mapper;

import com.java.perde.katalog.dto.request.StorJaluziModeliRequest;
import com.java.perde.katalog.dto.response.StorJaluziModeliResponse;
import com.java.perde.katalog.entity.StorJaluziModeli;
import com.java.perde.katalog.entity.Tedarikci;
import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.uyelik.entity.Dukkan;
import org.springframework.stereotype.Component;

/** Stor/jaluzi modeli için DTO ile entity arasında dönüşüm yapar; kaydetme servisin işidir. */
@Component
public class StorJaluziModeliMapper {

    public StorJaluziModeli olustur(StorJaluziModeliRequest istek, Dukkan dukkan, Tedarikci tedarikci, UrunTuru urunTuru) {
        StorJaluziModeli model = new StorJaluziModeli();
        model.setDukkan(dukkan);
        guncelle(model, istek, tedarikci, urunTuru);
        return model;
    }

    // İstekteki değerleri mevcut modelin üzerine yazar (dükkan değişmez).
    public void guncelle(StorJaluziModeli model, StorJaluziModeliRequest istek, Tedarikci tedarikci, UrunTuru urunTuru) {
        model.setKod(istek.kod().trim());
        model.setAd(istek.ad().trim());
        model.setFiyat(istek.fiyat());
        model.setTedarikci(tedarikci);
        model.setUrunTuru(urunTuru);
    }

    public StorJaluziModeliResponse cevabaCevir(StorJaluziModeli model, boolean gorselVar) {
        return new StorJaluziModeliResponse(
                model.getId(),
                model.getKod(),
                model.getAd(),
                model.getFiyat(),
                model.getTedarikci().getId(),
                model.getTedarikci().getAd(),
                model.getUrunTuru().getId(),
                model.getUrunTuru().getAd(),
                gorselVar
        );
    }

}
