package com.java.perde.siparis.entity;

import com.java.perde.katalog.entity.StorJaluziModeli;
import com.java.perde.katalog.enums.StorTuru;
import jakarta.persistence.Column;
import com.java.perde.katalog.entity.KatalogKalemi;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Mekanizmalı ürün kalemi (stor, jaluzi). Model zorunludur. Model LAZY yüklenir. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class MekanizmaliKalem extends SiparisKalemi {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stor_jaluzi_modeli_id", nullable = false)
    private StorJaluziModeli model;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StorTuru storTuru; // Sadece storda dolu; jaluzide boş. Zebrada kumaş katsayısı 2'dir.

    @Override
    public KatalogKalemi katalogKalemi() {
        return model;
    }

}
