package com.java.perde.katalog.repository;

import com.java.perde.katalog.entity.KornisModeli;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KornisModeliRepository extends JpaRepository<KornisModeli, Long> {

    boolean existsByDukkanIdAndKod(Long dukkanId, String kod);

    // Güncellemede kayıt kendi koduyla çakışmış sayılmasın diye kendi id'si hariç tutulur
    boolean existsByDukkanIdAndKodAndIdNot(Long dukkanId, String kod, Long id);

    // Başka dükkanın korniş modeli bulunamaz (boş döner)
    Optional<KornisModeli> findByIdAndDukkanId(Long id, Long dukkanId);

    // EntityGraph: tedarikçi aynı sorguda yüklenir (her korniş modeli için ayrı sorgu atılmaz)
    @EntityGraph(attributePaths = "tedarikci")
    List<KornisModeli> findByDukkanIdOrderByKod(Long dukkanId);

}
