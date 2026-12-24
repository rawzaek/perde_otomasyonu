package com.java.perde.uyelik.repository;

import com.java.perde.uyelik.entity.DavetKodu;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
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

    // Dükkanın bütün kodları, en yeni üstte. @EntityGraph: yetkiler aynı sorguda yüklenir (her kod için ayrı sorgu olmasın).
    @EntityGraph(attributePaths = "yetkiler")
    List<DavetKodu> findByDukkanIdOrderByIdDesc(Long dukkanId);

    Optional<DavetKodu> findByIdAndDukkanId(Long id, Long dukkanId);

    // Kod kullanılmamışsa iptal eder ve 1 döner. Tek hamlede yapılır: aynı anda biri kodla katılırsa ikisinden biri geçerli olur.
    @Modifying(clearAutomatically = true) // Sorgudan sonra bellekteki eski kayıt unutulur, yeniden okununca güncel gelir
    @Query("update DavetKodu d set d.iptalEdildi = true "
            + "where d.id = :id and d.dukkan.id = :dukkanId and d.kullanildi = false and d.iptalEdildi = false")
    int iptalEt(@Param("id") Long id, @Param("dukkanId") Long dukkanId);

}
