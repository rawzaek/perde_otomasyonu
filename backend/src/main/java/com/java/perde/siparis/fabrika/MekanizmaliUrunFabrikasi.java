package com.java.perde.siparis.fabrika;

import com.java.perde.katalog.entity.KatalogKalemi;
import com.java.perde.katalog.entity.StorJaluziModeli;
import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.katalog.enums.StorTuru;
import com.java.perde.katalog.service.StorJaluziModeliService;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.entity.MekanizmaliKalem;
import com.java.perde.siparis.entity.SiparisKalemi;
import lombok.RequiredArgsConstructor;

/**
 * Stor ve jaluzi fabrikalarının ortak kısmı: ikisi de aynı katalogdan seçilir ve aynı kalem sınıfını kullanır.
 * Ayrıldıkları yer fiyat hesaplayıcısıdır; onu alt sınıflar verir.
 */
@RequiredArgsConstructor
public abstract class MekanizmaliUrunFabrikasi implements UrunFabrikasi {

    private final StorJaluziModeliService storJaluziModeliService;

    @Override
    public KatalogKalemi katalogKalemiGetir(Long dukkanId, UrunTuru urunTuru, Long katalogKalemiId) {
        StorJaluziModeli model = storJaluziModeliService.dukkaninStorJaluziModeliniGetir(dukkanId, katalogKalemiId);
        if (!model.getUrunTuru().getId().equals(urunTuru.getId())) {
            throw new IsKuraliException("Seçilen model bu ürün türüne ait değil");
        }
        return model;
    }

    @Override
    public SiparisKalemi kalemOlustur(KatalogKalemi katalogKalemi, StorTuru storTuru) {
        MekanizmaliKalem kalem = new MekanizmaliKalem();
        kalem.setModel((StorJaluziModeli) katalogKalemi);
        kalem.setStorTuru(storTuru); // Storda NORMAL/ZEBRA, jaluzide boş
        return kalem;
    }

}
