package com.java.perde.uyelik.entity;

import com.java.perde.ortak.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Dukkan extends BaseEntity {

    @Column(length = 100 ,nullable = false )
    private String ad;


}
