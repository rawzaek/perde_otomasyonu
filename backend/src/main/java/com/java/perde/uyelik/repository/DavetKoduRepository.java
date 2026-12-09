package com.java.perde.uyelik.repository;

import com.java.perde.uyelik.entity.DavetKodu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface DavetKoduRepository extends JpaRepository<DavetKodu, Long> {

    Optional<DavetKodu> findByKod(String kod);

    boolean existsByKod(String kod);

    // Kod hâlâ kullanılabilirse "kullanıldı" yapar ve 1 döner; kullanılmış, iptal edilmiş ya da süresi dolmuşsa 0 döner.
    @Modifying // Bu sorgu veri değiştirir (select değil), kaç satırı etkilediğini döner
    @Query("update DavetKodu d set d.kullanildi = true "
            + "where d.id = :id and d.kullanildi = false and d.iptalEdildi = false and d.gecerlilikBitisi > :simdi")
    int kullanildiIsaretle(@Param("id") Long id, @Param("simdi") Instant simdi);

}
