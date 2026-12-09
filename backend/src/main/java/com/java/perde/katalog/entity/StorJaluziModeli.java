package com.java.perde.katalog.entity;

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
 * Katalogdaki stor ya da jaluzi modeli. Hangisi olduğu ürün türünden anlaşılır (türün ailesi MEKANIZMALI olmalıdır).
 * Aynı dükkanda aynı kod iki kez eklenemez. Ürün türü LAZY yüklenir.
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"dukkan_id", "kod"}))
@Getter
@Setter
@NoArgsConstructor
public class StorJaluziModeli extends KatalogKalemi {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "urun_turu_id", nullable = false)
    private UrunTuru urunTuru;

}
