package com.java.perde.uyelik.repository;

import com.java.perde.uyelik.entity.Calisan;
import com.java.perde.uyelik.entity.Patron;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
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

    // Dükkan bilgisi Calisan'da değil Patron'da olduğu için metot adı yerine sorgu yazıldı.
    @Query("select p from Patron p where p.dukkan.id = :dukkanId order by p.id")
    List<Patron> dukkaninPatronlari(@Param("dukkanId") Long dukkanId);

}
