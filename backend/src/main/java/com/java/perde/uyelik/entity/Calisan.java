package com.java.perde.uyelik.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * E-posta ve şifreyle giriş yapabilen kişiler (Patron, ileride Eleman ve Terzi).
 * Şifre düz değil, BCrypt hash'i olarak saklanır.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public abstract class Calisan extends Kullanici {

    @Column(length = 255, nullable = false, unique = true) // unique: aynı e-posta iki kayıtta olamaz
    private String eposta;

    @Column(length = 100, nullable = false)
    private String sifreHash;

}
