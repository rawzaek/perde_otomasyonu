package com.java.perde.siparis.entity;

import com.java.perde.katalog.entity.KornisModeli;
import com.java.perde.katalog.entity.KatalogKalemi;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Korniş kalemi (metrelik ürün). Korniş modeli zorunludur. Model LAZY yüklenir. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class KornisKalemi extends SiparisKalemi {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kornis_modeli_id", nullable = false)
    private KornisModeli kornisModeli;

    @Override
    public KatalogKalemi katalogKalemi() {
        return kornisModeli;
    }

}
