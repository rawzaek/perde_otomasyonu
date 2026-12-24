package com.java.perde.finans.entity;

import com.java.perde.finans.enums.MaasOdemeTuru;
import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.uyelik.entity.Eleman;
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

/** Elemana yapılan maaş ya da avans ödemesi. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class MaasOdemesi extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "eleman_id", nullable = false)
    private Eleman eleman;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private MaasOdemeTuru tur;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal tutar;

    @Column(nullable = false)
    private LocalDate donem; // Hangi ayın maaşı için; ayın ilk günü olarak yazılır

    @Column(nullable = false)
    private LocalDate odemeTarihi; // Paranın verildiği gün; finans raporu buna bakar

    @Column(length = 200)
    private String aciklama;

}
