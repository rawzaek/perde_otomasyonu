package com.java.perde.siparis.dto.response;

import com.java.perde.siparis.enums.TadilatIslemTuru;
import com.java.perde.siparis.enums.TadilatPerdeTuru;

import java.math.BigDecimal;
import java.util.List;

/** Tadilat kaleminin ayrıntısı: perdenin türü ve yapılacak işlemler. */
public record TadilatResponse(TadilatPerdeTuru perdeTuru, String aciklama, List<Islem> islemler) {

    public record Islem(Long id, TadilatIslemTuru tur, String ad, int adet, BigDecimal yeniOlcu,
                        BigDecimal birimFiyat, BigDecimal tutar) {
    }

}
