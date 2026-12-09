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
 * Korniş tipi (rustik, raylı 2'li vb.). Kod ve açıklamalı addan oluşur; terzi aparat ve tarlatanı bu bilgiye bakarak seçer.
 * Dükkan boşsa sistemin hazır tipidir ve herkes görür. Dükkan LAZY yüklenir.
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"dukkan_id", "kod"}))
@Getter
@Setter
@NoArgsConstructor
public class KornisTipi extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dukkan_id") // Boş olabilir (hazır tip)
    private Dukkan dukkan;

    @Column(length = 50, nullable = false)
    private String kod;

    @Column(length = 100, nullable = false)
    private String ad;

}
