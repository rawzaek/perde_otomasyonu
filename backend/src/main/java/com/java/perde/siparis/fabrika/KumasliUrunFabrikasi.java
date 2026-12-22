package com.java.perde.siparis.fabrika;

import com.java.perde.katalog.entity.KatalogKalemi;
import com.java.perde.katalog.entity.Kumas;
import com.java.perde.katalog.entity.UrunTuru;
import com.java.perde.katalog.enums.StorTuru;
import com.java.perde.katalog.service.KumasService;
import com.java.perde.siparis.entity.KumasliKalem;
import com.java.perde.siparis.entity.SiparisKalemi;
import com.java.perde.siparis.fiyat.FiyatHesaplayici;
import com.java.perde.siparis.fiyat.KumasliPerdeFiyatHesaplayici;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Kumaşlı ürün takımı (tül, fon, güneşlik): KumasliKalem + kumaşlı perde hesaplayıcısı. */
@Component
@RequiredArgsConstructor
public class KumasliUrunFabrikasi implements UrunFabrikasi {

    private final KumasService kumasService;

    @Override
    public KatalogKalemi katalogKalemiGetir(Long dukkanId, UrunTuru urunTuru, Long katalogKalemiId) {
        return kumasService.dukkaninKumasiniGetir(dukkanId, katalogKalemiId);
    }

    @Override
    public SiparisKalemi kalemOlustur(KatalogKalemi katalogKalemi, StorTuru storTuru) {
        KumasliKalem kalem = new KumasliKalem();
        kalem.setKumas((Kumas) katalogKalemi);
        return kalem;
    }

    @Override
    public FiyatHesaplayici hesaplayiciOlustur() {
        return new KumasliPerdeFiyatHesaplayici();
    }

}
