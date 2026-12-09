package com.java.perde.katalog.mapper;

import com.java.perde.katalog.dto.request.KarKuraliRequest;
import com.java.perde.katalog.dto.response.KarKuraliResponse;
import com.java.perde.katalog.entity.KarKurali;
import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.uyelik.entity.Dukkan;
import org.springframework.stereotype.Component;

/** Kâr kuralı için DTO ile entity arasında dönüşüm yapar; kaydetme servisin işidir. */
@Component
public class KarKuraliMapper {

    public KarKurali olustur(Dukkan dukkan, UrunTuru urunTuru) {
        KarKurali kural = new KarKurali();
        kural.setDukkan(dukkan);
        kural.setUrunTuru(urunTuru);
        return kural;
    }

    // İstekteki birim ve tutarı kuralın üzerine yazar (dükkan ve ürün türü değişmez).
    public void guncelle(KarKurali kural, KarKuraliRequest istek) {
        kural.setBirim(istek.birim());
        kural.setTutar(istek.tutar());
    }

    public KarKuraliResponse cevabaCevir(KarKurali kural) {
        return new KarKuraliResponse(
                kural.getId(),
                kural.getUrunTuru().getId(),
                kural.getUrunTuru().getAd(),
                kural.getBirim(),
                kural.getTutar()
        );
    }

}
