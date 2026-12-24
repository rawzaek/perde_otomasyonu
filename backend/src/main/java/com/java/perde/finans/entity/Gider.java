package com.java.perde.finans.entity;

import com.java.perde.finans.enums.GiderKategorisi;
import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.uyelik.entity.Dukkan;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Dükkanın bir gideri (kira, fatura, malzeme vb.). */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Gider extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dukkan_id", nullable = false)
    private Dukkan dukkan;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private GiderKategorisi kategori;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal tutar;

    @Column(nullable = false)
    private LocalDate tarih;

    @Column(length = 200)
    private String aciklama;

}
