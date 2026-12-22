package com.java.perde.siparis.fabrika;

import com.java.perde.katalog.service.StorJaluziModeliService;
import com.java.perde.siparis.fiyat.FiyatHesaplayici;
import com.java.perde.siparis.fiyat.JaluziFiyatHesaplayici;
import org.springframework.stereotype.Component;

/** Jaluzi takımı: MekanizmaliKalem + jaluzi hesaplayıcısı. */
@Component
public class JaluziFabrikasi extends MekanizmaliUrunFabrikasi {

    public JaluziFabrikasi(StorJaluziModeliService storJaluziModeliService) {
        super(storJaluziModeliService);
    }

    @Override
    public FiyatHesaplayici hesaplayiciOlustur() {
        return new JaluziFiyatHesaplayici();
    }

}
