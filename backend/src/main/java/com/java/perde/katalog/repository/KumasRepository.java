package com.java.perde.katalog.repository;

import com.java.perde.katalog.entity.Kumas;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KumasRepository extends JpaRepository<Kumas, Long> {

    boolean existsByDukkanIdAndKod(Long dukkanId, String kod);

    // Güncellemede kayıt kendi koduyla çakışmış sayılmasın diye kendi id'si hariç tutulur
    boolean existsByDukkanIdAndKodAndIdNot(Long dukkanId, String kod, Long id);

    // Başka dükkanın kumaşı bulunamaz (boş döner)
    Optional<Kumas> findByIdAndDukkanId(Long id, Long dukkanId);

    // EntityGraph: tedarikçi aynı sorguda yüklenir (her kumaş için ayrı sorgu atılmaz)
    @EntityGraph(attributePaths = "tedarikci")
    List<Kumas> findByDukkanIdOrderByKod(Long dukkanId);

}
