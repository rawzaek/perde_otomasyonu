package com.java.perde.katalog.entity;

import com.java.perde.katalog.enums.KarBirimi;
import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.uyelik.entity.Dukkan;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Bir ürün türü için patronun belirlediği kâr: birim başına (metre ya da metrekare) tutar.
 * Aynı dükkanda aynı ürün türü için tek kural olur. İlişkiler LAZY yüklenir.
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"dukkan_id", "urun_turu_id"}))
@Getter
@Setter
@NoArgsConstructor
public class KarKurali extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dukkan_id", nullable = false)
    private Dukkan dukkan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "urun_turu_id", nullable = false)
    private UrunTuru urunTuru;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private KarBirimi birim;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal tutar; // Birim başına kâr

}
