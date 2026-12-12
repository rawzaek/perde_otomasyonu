package com.java.perde.siparis.repository;

import com.java.perde.siparis.entity.Siparis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SiparisRepository extends JpaRepository<Siparis, Long> {

    // Başka dükkanın siparişi bulunamaz (boş döner)
    Optional<Siparis> findByIdAndDukkanId(Long id, Long dukkanId);

}
