package com.java.perde.siparis.entity;

import com.java.perde.katalog.entity.KatalogKalemi;
import com.java.perde.siparis.enums.TadilatPerdeTuru;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Tadilat kalemi: müşterinin getirdiği bir perde ve ona yapılacak işlemler. Katalogdan bir şey satılmaz.
 * Kuralları kontrol edilmiş kalemi TadilatKalemiBuilder kurar.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class TadilatKalemi extends SiparisKalemi {

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private TadilatPerdeTuru perdeTuru;

    @Column(length = 200)
    private String aciklama; // Ör. "zincir tarafı kırık"

    @OneToMany(mappedBy = "kalem", cascade = CascadeType.PERSIST) // Kalem kaydedilince işlemleri de kaydedilir
    @OrderBy("id")
    private List<TadilatIslemi> islemler = new ArrayList<>();

    @Override
    public KatalogKalemi katalogKalemi() {
        return null; // Tadilatta katalogdan seçilen kumaş ya da model yoktur
    }

}
