package com.java.perde.uyelik.entity;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Bağımsız hesap açan terzi. Dükkana bağlı değildir; çalıştığı dükkanlar TerziDukkan tablosunda tutulur.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Terzi extends Calisan {

}
