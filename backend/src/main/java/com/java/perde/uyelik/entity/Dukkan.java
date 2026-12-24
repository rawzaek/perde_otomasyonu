package com.java.perde.uyelik.entity;

import com.java.perde.ortak.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;

/** Dükkan ve patronun değiştirebildiği ayarları (iletişim, kapora oranı, IBAN). */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Dukkan extends BaseEntity {

    @Column(length = 100, nullable = false)
    private String ad;

    @Column(length = 20)
    private String telefon;

    @Column(length = 500)
    private String adres;

    // Siparişte önerilen kapora yüzdesi (30.00 = %30).
    // @ColumnDefault: sütun sonradan eklendiği için, var olan dükkanlara da bu değer yazılır.
    @Column(precision = 5, scale = 2, nullable = false)
    @ColumnDefault("30")
    private BigDecimal kaporaOrani = new BigDecimal("30.00");

    @Column(length = 34)
    private String iban; // Boşluksuz saklanır (TR + 24 rakam)

    @Column(length = 150)
    private String ibanSahibi;

}
