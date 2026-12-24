package com.java.perde.katalog.mapper;

import com.java.perde.katalog.dto.request.KumasRequest;
import com.java.perde.katalog.dto.response.KumasResponse;
import com.java.perde.katalog.entity.Kumas;
import com.java.perde.katalog.entity.Tedarikci;
import com.java.perde.uyelik.entity.Dukkan;
import org.springframework.stereotype.Component;

/** Kumaş için DTO ile entity arasında dönüşüm yapar; kaydetme servisin işidir. */
@Component
public class KumasMapper {

    public Kumas olustur(KumasRequest istek, Dukkan dukkan, Tedarikci tedarikci) {
        Kumas kumas = new Kumas();
        kumas.setDukkan(dukkan);
        guncelle(kumas, istek, tedarikci);
        return kumas;
    }

    // İstekteki değerleri mevcut kumaşın üzerine yazar (dükkan değişmez).
    public void guncelle(Kumas kumas, KumasRequest istek, Tedarikci tedarikci) {
        kumas.setKod(istek.kod().trim());
        kumas.setAd(istek.ad().trim());
        kumas.setFiyat(istek.fiyat());
        kumas.setTedarikci(tedarikci);
    }

    public KumasResponse cevabaCevir(Kumas kumas, boolean gorselVar) {
        return new KumasResponse(
                kumas.getId(),
                kumas.getKod(),
                kumas.getAd(),
                kumas.getFiyat(),
                kumas.getTedarikci().getId(),
                kumas.getTedarikci().getAd(),
                gorselVar
        );
    }

}
