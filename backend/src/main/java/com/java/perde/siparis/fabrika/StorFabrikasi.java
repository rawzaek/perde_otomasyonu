package com.java.perde.siparis.fabrika;

import com.java.perde.katalog.service.StorJaluziModeliService;
import com.java.perde.siparis.fiyat.FiyatHesaplayici;
import com.java.perde.siparis.fiyat.StorFiyatHesaplayici;
import org.springframework.stereotype.Component;

/** Stor takımı (normal ve zebra): MekanizmaliKalem + stor hesaplayıcısı. */
@Component
public class StorFabrikasi extends MekanizmaliUrunFabrikasi {

    public StorFabrikasi(StorJaluziModeliService storJaluziModeliService) {
        super(storJaluziModeliService);
    }

    @Override
    public FiyatHesaplayici hesaplayiciOlustur() {
        return new StorFiyatHesaplayici();
    }

}
