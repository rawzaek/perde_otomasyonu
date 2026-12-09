package com.java.perde.katalog.mapper;

import com.java.perde.katalog.dto.request.KornisTipiOlusturRequest;
import com.java.perde.katalog.dto.response.KornisTipiResponse;
import com.java.perde.katalog.entity.KornisTipi;
import com.java.perde.uyelik.entity.Dukkan;
import org.springframework.stereotype.Component;

/** Korniş tipi için DTO ile entity arasında dönüşüm yapar; kaydetme servisin işidir. */
@Component
public class KornisTipiMapper {

    public KornisTipi olustur(KornisTipiOlusturRequest istek, Dukkan dukkan) {
        KornisTipi tip = new KornisTipi();
        tip.setDukkan(dukkan);
        tip.setKod(istek.kod().trim());
        tip.setAd(istek.ad().trim());
        return tip;
    }

    // Dükkanı boş olan tip sistemin hazır tipidir.
    public KornisTipiResponse cevabaCevir(KornisTipi tip) {
        return new KornisTipiResponse(tip.getId(), tip.getKod(), tip.getAd(), tip.getDukkan() == null);
    }

}
