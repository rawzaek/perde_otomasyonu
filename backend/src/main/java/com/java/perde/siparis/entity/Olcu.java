package com.java.perde.siparis.entity;

import com.java.perde.katalog.entity.KornisTipi;
import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.siparis.enums.KanatYonu;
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

/**
 * Bir kalemin bir camının ölçüsü. Bir kalemin birden fazla ölçüsü olabilir (odada birden fazla cam).
 * Ölçü kaleme bağlıdır, çünkü pile oranı ürüne göre değişir (tül ve fon farklı pile oranı alabilir).
 * Boyutlar santimetredir. Kalem ve korniş tipi LAZY yüklenir.
 * Tahmini ölçü sadece tahmini ücret içindir; kesin ölçü kesinOlcu ile ayrıca işaretlenir.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Olcu extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kalem_id", nullable = false) // Kalemsiz ölçü olmaz
    private SiparisKalemi kalem;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal en;

    @Column(precision = 8, scale = 2) // Boş olabilir: korniş gibi sadece enle ölçülen ürünlerde boy gerekmez
    private BigDecimal boy;

    @Column(length = 50)
    private String pileTipi; // Sadece kumaşlı ürünlerde dolu

    @Column(precision = 4, scale = 2)
    private BigDecimal pileOrani; // Ör. 2.50 (kumaş eni 2,5 katı)

    @Column
    private Integer kanatSayisi; // 1-4 arası; sınır kontrolü istek (DTO) tarafında yapılacak

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private KanatYonu tekKanatYonu; // Sadece kanat sayısı 1 ise dolu

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kornis_tipi_id") // Boş olabilir
    private KornisTipi kornisTipi;

    @Column(length = 200)
    private String camAciklamasi; // Hangi cam olduğunu anlatan kısa not (ör. "kapının yanındaki cam")

    @Column(nullable = false)
    private boolean kesinOlcu = false; // false: tahmini ölçü, true: kesin ölçü

}
