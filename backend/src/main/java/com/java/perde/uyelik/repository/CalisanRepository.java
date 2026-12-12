package com.java.perde.uyelik.repository;

import com.java.perde.uyelik.entity.Calisan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Çalışan kayıtları için veritabanı erişimi. Sorguları Spring metot adından üretir.
 */
@Repository
public interface CalisanRepository extends JpaRepository<Calisan, Long> {

    // Giriş sırasında kullanılır.
    Optional<Calisan> findByEposta(String eposta);

    // Kayıtta "bu e-posta kullanılmış mı" kontrolü için.
    boolean existsByEposta(String eposta);

}
