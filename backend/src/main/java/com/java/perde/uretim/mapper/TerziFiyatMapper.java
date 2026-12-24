package com.java.perde.uretim.mapper;

import com.java.perde.uretim.dto.request.TerziFiyatKalemiRequest;
import com.java.perde.uretim.dto.response.TerziFiyatKalemiResponse;
import com.java.perde.uretim.entity.TerziFiyatKalemi;
import com.java.perde.uretim.entity.TerziFiyatListesi;
import org.springframework.stereotype.Component;

import java.util.List;

/** Terzi fiyatı istek/entity/cevap dönüşümleri. */
@Component
public class TerziFiyatMapper {

    public void kalemeYaz(TerziFiyatKalemi kalem, TerziFiyatKalemiRequest istek) {
        kalem.setAd(istek.ad().trim());
        kalem.setBirimFiyat(istek.birimFiyat());
        kalem.setHesapBirimi(istek.hesapBirimi());
    }

    public TerziFiyatKalemiResponse kalemCevabi(TerziFiyatKalemi kalem) {
        return new TerziFiyatKalemiResponse(kalem.getId(), kalem.getAd(), kalem.getBirimFiyat(), kalem.getHesapBirimi());
    }

    // Liste henüz yoksa (null) boş döner
    public List<TerziFiyatKalemiResponse> kalemler(TerziFiyatListesi liste) {
        return liste == null ? List.of() : liste.getKalemler().stream().map(this::kalemCevabi).toList();
    }

}
