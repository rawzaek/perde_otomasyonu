package com.java.perde.katalog.entity;

import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.uyelik.entity.Dukkan;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Katalogdaki her kalemin ortak alanları (kumaş, korniş modeli, stor/jaluzi modeli).
 * Tablosu yoktur; alanlar alt sınıfların tablolarına yazılır. Stok tutulmaz. Dükkan ve tedarikçi LAZY yüklenir.
 */
@MappedSuperclass
@Getter
@Setter
@NoArgsConstructor
public abstract class KatalogKalemi extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dukkan_id", nullable = false)
    private Dukkan dukkan;

    @Column(length = 50, nullable = false)
    private String kod;

    @Column(length = 100, nullable = false)
    private String ad;

    @Column(nullable = false, precision = 12, scale = 2) // Para: numeric(12,2), Java'da BigDecimal
    private BigDecimal fiyat; // Alış fiyatı

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tedarikci_id", nullable = false)
    private Tedarikci tedarikci;

}
