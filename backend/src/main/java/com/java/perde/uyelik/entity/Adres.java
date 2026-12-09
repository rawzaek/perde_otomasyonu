package com.java.perde.uyelik.entity;

import com.java.perde.ortak.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Müşterinin adresi. Bir müşterinin birden fazla adresi olabilir; sipariş bunlardan birine bağlanır.
 * Müşteri LAZY yüklenir.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Adres extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "musteri_id", nullable = false)
    private Musteri musteri;

    @Column(length = 50)
    private String baslik; // Ev, iş gibi kısa ad; boş olabilir

    @Column(length = 50, nullable = false)
    private String il;

    @Column(length = 50, nullable = false)
    private String ilce;

    @Column(length = 100)
    private String mahalle;

    @Column(length = 500, nullable = false)
    private String acikAdres;

}
