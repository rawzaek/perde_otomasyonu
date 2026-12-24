package com.java.perde.odeme.entity;

import com.java.perde.odeme.enums.OdemeDurumu;
import com.java.perde.odeme.enums.OdemeTuru;
import com.java.perde.odeme.enums.OdemeYontemi;
import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.uyelik.entity.Calisan;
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

/** Siparişe alınan bir ödeme. Ödeme silinmez; IBAN ödemesi gelmediyse REDDEDILDI olarak kalır. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Odeme extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "siparis_id", nullable = false)
    private Siparis siparis;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "taksit_id") // Sadece taksit tahsilatında dolu
    private Taksit taksit;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal tutar;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private OdemeYontemi yontem;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private OdemeTuru tur;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private OdemeDurumu durum;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alan_calisan_id", nullable = false)
    private Calisan alanCalisan; // Ödemeyi kaydeden kişi

    @Column
    private LocalDate tahsilTarihi; // Paranın kasaya girdiği gün; onaylanana kadar boş. Finans raporu buna bakar.

    @Column(length = 200)
    private String aciklama;

}
