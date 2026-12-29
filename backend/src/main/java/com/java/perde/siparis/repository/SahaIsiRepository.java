package com.java.perde.siparis.repository;

import com.java.perde.siparis.entity.SahaIsi;
import com.java.perde.siparis.enums.SahaIsiTuru;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SahaIsiRepository extends JpaRepository<SahaIsi, Long> {

    Optional<SahaIsi> findBySiparisIdAndTur(Long siparisId, SahaIsiTuru tur);

    // @EntityGraph: giden kişi aynı sorguda gelir, adını yazmak için ayrı sorgu atılmaz
    @EntityGraph(attributePaths = "giden")
    List<SahaIsi> findBySiparisIdOrderById(Long siparisId);

    // Sipariş listesi için dükkanın bütün işleri tek sorguda
    @EntityGraph(attributePaths = "giden")
    List<SahaIsi> findBySiparisDukkanId(Long dukkanId);

}
