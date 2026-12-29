package com.java.perde.bildirim.entity;

import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.uyelik.entity.Calisan;
import com.java.perde.uyelik.entity.Dukkan;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** "Kim ne yaptı" kaydı. Ne zaman yapıldığı BaseEntity'deki olusturulmaZamani alanındadır. */
@Entity
@Table(indexes = @Index(name = "sistem_hareketi_dukkan_ix", columnList = "dukkan_id"))
@Getter
@Setter
@NoArgsConstructor
public class SistemHareketi extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dukkan_id", nullable = false)
    private Dukkan dukkan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "yapan_id")
    private Calisan yapan; // Boşsa işlemi bir kişi değil sistem yapmıştır

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "siparis_id")
    private Siparis siparis; // Siparişle ilgili değilse boş

    @Column(length = 500, nullable = false)
    private String aciklama;

}
