package com.java.perde.siparis.entity;

import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.siparis.enums.TadilatIslemTuru;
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

/** Bir perdeye yapılacak tek işlem. Fiyat sipariş anında kopyalanır; liste sonradan değişse de aynı kalır. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class TadilatIslemi extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kalem_id", nullable = false)
    private TadilatKalemi kalem;

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private TadilatIslemTuru tur;

    @Column(nullable = false)
    private int adet; // Düğmede düğme sayısı, diğerlerinde parça sayısı

    @Column(precision = 8, scale = 2)
    private BigDecimal yeniOlcu; // Sadece kısaltmada: perdenin yeni eni ya da boyu (cm)

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal birimFiyat;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal tutar; // birimFiyat x adet

}
