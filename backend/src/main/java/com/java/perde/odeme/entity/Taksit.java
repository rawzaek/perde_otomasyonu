package com.java.perde.odeme.entity;

import com.java.perde.odeme.enums.TaksitDurumu;
import com.java.perde.ortak.entity.BaseEntity;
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
import java.time.LocalDate;

/** Taksit planının bir satırı: kaçıncı taksit, ne kadar, ne zaman. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"plan_id", "taksit_no"}))
@Getter
@Setter
@NoArgsConstructor
public class Taksit extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private TaksitPlani plan;

    @Column(nullable = false)
    private int taksitNo;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal tutar;

    @Column(nullable = false)
    private LocalDate vadeTarihi;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private TaksitDurumu durum = TaksitDurumu.BEKLIYOR;

}
