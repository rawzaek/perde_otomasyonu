package com.java.perde.siparis.entity;

import com.java.perde.katalog.entity.Kumas;
import jakarta.persistence.Column;
import com.java.perde.katalog.entity.KatalogKalemi;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Kumaşlı ürün kalemi (tül, fon, güneşlik). Kumaş zorunludur. Kumaş LAZY yüklenir. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class KumasliKalem extends SiparisKalemi {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kumas_id", nullable = false)
    private Kumas kumas;

    @Column(precision = 8, scale = 2)
    private BigDecimal kumasMetresi; // Fabrikaya söylenecek kumaş metresi; hesaplanana kadar boş

    @Override
    public KatalogKalemi katalogKalemi() {
        return kumas;
    }

}
