package com.java.perde.katalog.repository;

import com.java.perde.katalog.entity.StorJaluziModeli;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StorJaluziModeliRepository extends JpaRepository<StorJaluziModeli, Long> {

    boolean existsByDukkanIdAndKod(Long dukkanId, String kod);

    // Güncellemede kayıt kendi koduyla çakışmış sayılmasın diye kendi id'si hariç tutulur
    boolean existsByDukkanIdAndKodAndIdNot(Long dukkanId, String kod, Long id);

    // Başka dükkanın modeli bulunamaz (boş döner)
    Optional<StorJaluziModeli> findByIdAndDukkanId(Long id, Long dukkanId);

    // EntityGraph: tedarikçi ve ürün türü aynı sorguda yüklenir
    @EntityGraph(attributePaths = {"tedarikci", "urunTuru"})
    List<StorJaluziModeli> findByDukkanIdOrderByKod(Long dukkanId);

}
