package com.java.perde.katalog.mapper;

import com.java.perde.katalog.dto.request.UrunTuruOlusturRequest;
import com.java.perde.katalog.dto.response.UrunTuruResponse;
import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.uyelik.entity.Dukkan;
import org.springframework.stereotype.Component;

/** Ürün türü için DTO ile entity arasında dönüşüm yapar; kaydetme servisin işidir. */
@Component
public class UrunTuruMapper {

    public UrunTuru olustur(UrunTuruOlusturRequest istek, Dukkan dukkan) {
        UrunTuru urunTuru = new UrunTuru();
        urunTuru.setDukkan(dukkan);
        urunTuru.setAd(istek.ad().trim());
        urunTuru.setAile(istek.aile());
        return urunTuru;
    }

    public UrunTuruResponse cevabaCevir(UrunTuru urunTuru) {
        return new UrunTuruResponse(urunTuru.getId(), urunTuru.getAd(), urunTuru.getAile());
    }

}
