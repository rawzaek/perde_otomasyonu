package com.java.perde.siparis.entity;

import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.siparis.enums.SahaIsiTuru;
import com.java.perde.uyelik.entity.Calisan;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Siparişin ölçü ya da montaj işi: ne zaman ve kim gidecek. İkisi de boş olabilir (henüz belli değil).
 * Kayıt ilk randevu ya da ilk üstlenmede açılır; iş bitince silinmez, kimin gittiği görünsün diye durur.
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"siparis_id", "tur"})) // Bir siparişte her türden en fazla bir iş
@Getter
@Setter
@NoArgsConstructor
public class SahaIsi extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "siparis_id", nullable = false)
    private Siparis siparis;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private SahaIsiTuru tur;

    @Column
    private Instant randevuZamani;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "giden_id")
    private Calisan giden;

    // "Ben gidiyorum": ilk diyen alır. Aynı kişi ikinci kez basarsa sorun olmaz.
    public void ustlen(Calisan calisan) {
        if (giden != null && !giden.getId().equals(calisan.getId())) {
            throw new IsKuraliException("Bu işe " + giden.getAd() + " " + giden.getSoyad() + " gidiyor");
        }
        this.giden = calisan;
    }

}
