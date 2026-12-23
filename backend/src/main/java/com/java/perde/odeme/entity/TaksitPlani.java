package com.java.perde.odeme.entity;

import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.siparis.entity.Siparis;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Siparişin taksit planı; bir siparişin en fazla bir planı olur.
 * Seçeneğin adı, oranı ve taksit sayısı buraya kopyalanır: seçenek sonradan değişse de plan değişmez.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class TaksitPlani extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "siparis_id", nullable = false, unique = true)
    private Siparis siparis;

    @Column(length = 100, nullable = false)
    private String secenekAd;

    @Column(nullable = false)
    private int taksitSayisi;

    @Column(precision = 5, scale = 2, nullable = false)
    private BigDecimal vadeFarkiOrani;

    // Plan yapılırken siparişin ücreti. Ücret sonradan değişirse plan güncel değildir; ekranda uyarı gösterilir.
    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal siparisTutari;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal anapara; // Taksitlendirilen tutar: ücret - o güne kadar ödenen

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal vadeFarki;

}
