package com.java.perde.katalog.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.NoArgsConstructor;

/** Katalogdaki kumaş. Aynı dükkanda aynı kod iki kez eklenemez. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"dukkan_id", "kod"}))
@NoArgsConstructor
public class Kumas extends KatalogKalemi {

}
