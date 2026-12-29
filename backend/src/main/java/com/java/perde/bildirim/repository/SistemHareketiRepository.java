package com.java.perde.bildirim.repository;

import com.java.perde.bildirim.entity.SistemHareketi;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SistemHareketiRepository extends JpaRepository<SistemHareketi, Long> {

    // Dükkanın verilen id'den eski hareketleri, en yeni üstte. Kişi ve müşteri adları aynı sorguda gelir.
    @EntityGraph(attributePaths = {"yapan", "siparis.musteri"})
    List<SistemHareketi> findByDukkanIdAndIdLessThanOrderByIdDesc(Long dukkanId, Long oncekiId, Limit enFazla);

}
