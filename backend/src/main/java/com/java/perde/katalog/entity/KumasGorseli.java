package com.java.perde.katalog.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Kumaşın fotoğrafı. */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class KumasGorseli extends KatalogGorseli<Kumas> {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kumas_id", nullable = false, unique = true)
    private Kumas kalem;

}
