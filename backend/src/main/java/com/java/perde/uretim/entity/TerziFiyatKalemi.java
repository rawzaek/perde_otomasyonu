package com.java.perde.uretim.entity;

import com.java.perde.katalog.enums.HesapBirimi;
import com.java.perde.ortak.Kopyalanabilir;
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

/** Terzinin fiyat listesindeki bir iş (ör. dikiş, metresi 25 TL). Aynı listede aynı ad iki kez girilemez. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"liste_id", "ad"}))
@Getter
@Setter
@NoArgsConstructor
public class TerziFiyatKalemi extends BaseEntity implements Kopyalanabilir<TerziFiyatKalemi> {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "liste_id", nullable = false)
    private TerziFiyatListesi liste;

    @Column(length = 100, nullable = false)
    private String ad;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal birimFiyat;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private HesapBirimi hesapBirimi;

    /** İd ve liste kopyalanmaz: kopya, ekleneceği listede yeni bir kayıt olur. */
    @Override
    public TerziFiyatKalemi kopyala() {
        TerziFiyatKalemi kopya = new TerziFiyatKalemi();
        kopya.ad = ad;
        kopya.birimFiyat = birimFiyat;
        kopya.hesapBirimi = hesapBirimi;
        return kopya;
    }

}
