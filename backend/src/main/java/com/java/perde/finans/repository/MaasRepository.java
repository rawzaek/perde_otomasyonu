package com.java.perde.finans.repository;

import com.java.perde.finans.entity.Maas;
import com.java.perde.uyelik.entity.Eleman;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MaasRepository extends JpaRepository<Maas, Long> {

    // Dükkanın elemanları, ada göre
    @Query("select e from Eleman e where e.dukkan.id = :dukkanId order by e.ad, e.soyad, e.id")
    List<Eleman> dukkaninElemanlari(@Param("dukkanId") Long dukkanId);

    // Elemanı işlem bitene kadar kilitler: aynı anda girilen iki ödeme birlikte maaşı aşamaz
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Eleman e where e.id = :elemanId and e.dukkan.id = :dukkanId")
    Optional<Eleman> elemaniKilitle(@Param("elemanId") Long elemanId, @Param("dukkanId") Long dukkanId);

    // O ay geçerli olabilecek maaş satırları, eskiden yeniye; her elemanın son satırı geçerli olandır
    List<Maas> findByElemanDukkanIdAndBaslangicAyiLessThanEqualOrderByBaslangicAyi(Long dukkanId, LocalDate ay);

    Optional<Maas> findFirstByElemanIdAndBaslangicAyiLessThanEqualOrderByBaslangicAyiDesc(Long elemanId, LocalDate ay);

    Optional<Maas> findByElemanIdAndBaslangicAyi(Long elemanId, LocalDate baslangicAyi);

}
