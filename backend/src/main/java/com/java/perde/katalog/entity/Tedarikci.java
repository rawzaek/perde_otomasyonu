package com.java.perde.katalog.entity;

import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.uyelik.entity.Dukkan;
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

/**
 * Dükkanın kumaş ve model aldığı tedarikçi firma. Fabrika listesi bu firmaya göre gruplanır.
 * Aynı dükkanda aynı ad iki kez eklenemez. Dükkan LAZY yüklenir.
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"dukkan_id", "ad"}))
@Getter
@Setter
@NoArgsConstructor
public class Tedarikci extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dukkan_id", nullable = false)
    private Dukkan dukkan;

    @Column(length = 100, nullable = false)
    private String ad;

    @Column(length = 20, nullable = false)
    private String telefon;

}
