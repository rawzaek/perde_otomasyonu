package com.java.perde.siparis.repository;

import com.java.perde.siparis.entity.Siparis;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SiparisRepository extends JpaRepository<Siparis, Long> {

    // Başka dükkanın siparişi bulunamaz (boş döner)
    Optional<Siparis> findByIdAndDukkanId(Long id, Long dukkanId);

    // Dükkanın bütün siparişleri, en yeni üstte. @EntityGraph: müşteri aynı sorguda birlikte yüklenir;
    // yoksa listede her satır için müşteriyi okumak ayrı bir sorgu olurdu ("N+1" sorunu).
    @EntityGraph(attributePaths = "musteri")
    List<Siparis> findByDukkanIdOrderByIdDesc(Long dukkanId);

}
