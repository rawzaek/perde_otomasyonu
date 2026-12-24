package com.java.perde.odeme.entity;

import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.uyelik.entity.Dukkan;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Patronun tanımladığı taksit seçeneği (ör. "6 taksit, %10 vade farkı"). Silinmez, kullanımdan kaldırılır. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class TaksitSecenegi extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dukkan_id", nullable = false)
    private Dukkan dukkan;

    @Column(length = 100, nullable = false)
    private String ad;

    @Column(nullable = false)
    private int taksitSayisi;

    @Column(precision = 5, scale = 2, nullable = false)
    private BigDecimal vadeFarkiOrani; // Kalan tutara eklenecek yüzde (10.00 = %10)

    @Column(nullable = false)
    private boolean aktif = true; // false: yeni siparişlerde seçilemez, eski planlar etkilenmez

}
