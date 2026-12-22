package com.java.perde.siparis.fabrika;

import com.java.perde.katalog.entity.KatalogKalemi;
import com.java.perde.katalog.entity.KornisModeli;
import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.katalog.enums.StorTuru;
import com.java.perde.katalog.service.KornisModeliService;
import com.java.perde.siparis.entity.KornisKalemi;
import com.java.perde.siparis.entity.SiparisKalemi;
import com.java.perde.siparis.fiyat.FiyatHesaplayici;
import com.java.perde.siparis.fiyat.KornisFiyatHesaplayici;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Korniş takımı (metrelik ürün): KornisKalemi + korniş hesaplayıcısı. */
@Component
@RequiredArgsConstructor
public class KornisFabrikasi implements UrunFabrikasi {

    private final KornisModeliService kornisModeliService;

    @Override
    public KatalogKalemi katalogKalemiGetir(Long dukkanId, UrunTuru urunTuru, Long katalogKalemiId) {
        return kornisModeliService.dukkaninKornisModeliniGetir(dukkanId, katalogKalemiId);
    }

    @Override
    public SiparisKalemi kalemOlustur(KatalogKalemi katalogKalemi, StorTuru storTuru) {
        KornisKalemi kalem = new KornisKalemi();
        kalem.setKornisModeli((KornisModeli) katalogKalemi);
        return kalem;
    }

    @Override
    public FiyatHesaplayici hesaplayiciOlustur() {
        return new KornisFiyatHesaplayici();
    }

}
