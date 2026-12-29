package com.java.perde.bildirim.entity;

import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.uyelik.entity.Calisan;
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

/** Bir çalışana giden bildirim. Aynı olay birden çok kişiyi ilgilendiriyorsa her kişi için ayrı satır yazılır. */
@Entity
@Table(indexes = @Index(name = "bildirim_alici_ix", columnList = "alici_id, okundu")) // Kişinin okunmamışları hızlı bulunur
@Getter
@Setter
@NoArgsConstructor
public class Bildirim extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alici_id", nullable = false)
    private Calisan alici;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "siparis_id")
    private Siparis siparis; // Siparişle ilgili değilse boş (ör. terzi dükkana bağlandı)

    @Column(length = 500, nullable = false)
    private String metin;

    @Column(nullable = false)
    private boolean okundu = false;

}
