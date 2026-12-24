package com.java.perde.finans.entity;

import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.uyelik.entity.Eleman;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

/**
 * Elemanın aylık maaşı ve hangi aydan itibaren geçerli olduğu. Zam yapılınca yeni satır eklenir;
 * böylece geçmiş ayların maaşı değişmez. Bir ayın maaşı: başlangıcı o ay ya da öncesi olan en son satır.
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"eleman_id", "baslangic_ayi"}))
@Getter
@Setter
@NoArgsConstructor
public class Maas extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "eleman_id", nullable = false)
    private Eleman eleman;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal tutar;

    @Column(nullable = false)
    private LocalDate baslangicAyi; // Ayın ilk günü olarak yazılır (2026-12-01)

}
