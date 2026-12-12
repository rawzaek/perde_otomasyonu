package com.java.perde.siparis.repository;

import com.java.perde.siparis.entity.SiparisKalemi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SiparisKalemiRepository extends JpaRepository<SiparisKalemi, Long> {

    // Bir siparişin bütün kalemleri (alt sınıflar da gelir)
    List<SiparisKalemi> findBySiparisId(Long siparisId);

}
