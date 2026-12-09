package com.java.perde.katalog.entity;

import com.java.perde.katalog.enums.HesapBirimi;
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
 * Dahili fiyat listesindeki bir terzi işi (dikiş, boy kısaltma vb.). Kalemleri patron kendisi girer.
 * Müşteri fiyatı = dahili fiyat + kâr. Aynı dükkanda aynı ad iki kez girilemez. Dükkan LAZY yüklenir.
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"dukkan_id", "ad"}))
@Getter
@Setter
@NoArgsConstructor
public class DahiliFiyatKalemi extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dukkan_id", nullable = false)
    private Dukkan dukkan;

    @Column(length = 100, nullable = false)
    private String ad; // İşlem adı

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal birimFiyat;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private HesapBirimi hesapBirimi;

}
