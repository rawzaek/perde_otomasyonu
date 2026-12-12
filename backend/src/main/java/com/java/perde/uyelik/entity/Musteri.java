package com.java.perde.uyelik.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dükkanın müşterisi. Giriş yapmaz (e-posta ve şifresi yoktur). Meslek, aynı adlı müşterileri ayırt etmek içindir.
 * Dükkan LAZY yüklenir: transaction içinde okunmalıdır.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Musteri extends Kullanici {

    @Column(length = 100)
    private String meslek;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dukkan_id", nullable = false)
    private Dukkan dukkan;

}
