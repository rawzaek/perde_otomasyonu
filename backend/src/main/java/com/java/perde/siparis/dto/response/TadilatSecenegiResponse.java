package com.java.perde.siparis.dto.response;

import com.java.perde.siparis.enums.TadilatIslemTuru;
import com.java.perde.siparis.enums.TadilatPerdeTuru;

import java.math.BigDecimal;
import java.util.List;

/** Tadilat formunun seçenekleri: bir perde türü ve ona yapılabilen işlemler. Kurallar arayüzde tekrar yazılmasın diye. */
public record TadilatSecenegiResponse(TadilatPerdeTuru perdeTuru, String ad, List<Islem> islemler) {

    /** birimFiyat: dükkanın dahili listesindeki fiyat; girilmemişse boş (null) ve işlem seçilemez. */
    public record Islem(TadilatIslemTuru tur, String ad, boolean olcuGerekir, TadilatIslemTuru birlikteSecilemeyen,
                        BigDecimal birimFiyat) {
    }

}
