package com.java.perde.uyelik.entity;

import com.java.perde.ortak.entity.BaseEntity;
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
 * Terzi ile dükkan arasındaki bağlantı: bir terzi birden çok dükkanda çalışabilir.
 * Aynı terzi aynı dükkana iki kez eklenemez. Terzi ve dükkan LAZY yüklenir.
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"terzi_id", "dukkan_id"})) // Bu iki sütunun birleşimi tekrar edemez
@Getter
@Setter
@NoArgsConstructor
public class TerziDukkan extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "terzi_id", nullable = false)
    private Terzi terzi;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dukkan_id", nullable = false)
    private Dukkan dukkan;

}
