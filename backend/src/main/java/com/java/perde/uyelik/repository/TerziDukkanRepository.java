package com.java.perde.uyelik.repository;

import com.java.perde.uyelik.entity.TerziDukkan;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TerziDukkanRepository extends JpaRepository<TerziDukkan, Long> {

    boolean existsByTerziIdAndDukkanId(Long terziId, Long dukkanId);

    // Terzi bu dükkana bağlı değilse boş döner. @EntityGraph: dükkan aynı sorguda yüklenir.
    @EntityGraph(attributePaths = "dukkan")
    Optional<TerziDukkan> findByTerziIdAndDukkanId(Long terziId, Long dukkanId);

    @EntityGraph(attributePaths = "dukkan")
    List<TerziDukkan> findByTerziIdOrderByDukkanAdAscIdAsc(Long terziId);

    @EntityGraph(attributePaths = "terzi")
    List<TerziDukkan> findByDukkanIdOrderByTerziAdAscTerziSoyadAscIdAsc(Long dukkanId);

}
