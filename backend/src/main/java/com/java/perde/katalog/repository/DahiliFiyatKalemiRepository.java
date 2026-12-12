package com.java.perde.katalog.repository;

import com.java.perde.katalog.entity.DahiliFiyatKalemi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DahiliFiyatKalemiRepository extends JpaRepository<DahiliFiyatKalemi, Long> {

    boolean existsByDukkanIdAndAd(Long dukkanId, String ad);

    // Güncellemede kayıt kendi adıyla çakışmış sayılmasın diye kendi id'si hariç tutulur
    boolean existsByDukkanIdAndAdAndIdNot(Long dukkanId, String ad, Long id);

    // Başka dükkanın kalemi bulunamaz (boş döner)
    Optional<DahiliFiyatKalemi> findByIdAndDukkanId(Long id, Long dukkanId);

    List<DahiliFiyatKalemi> findByDukkanIdOrderByAd(Long dukkanId);

    // Dükkanın listesinde adı tam olarak verilen ad olan satır (ör. "Dikiş")
    Optional<DahiliFiyatKalemi> findByDukkanIdAndAd(Long dukkanId, String ad);

}
