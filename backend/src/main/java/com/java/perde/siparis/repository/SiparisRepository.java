package com.java.perde.siparis.repository;

import com.java.perde.siparis.entity.Siparis;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface SiparisRepository extends JpaRepository<Siparis, Long> {

    // Başka dükkanın siparişi bulunamaz (boş döner)
    Optional<Siparis> findByIdAndDukkanId(Long id, Long dukkanId);

    // Aynı sorgu, ama satırı işlem bitene kadar kilitler (SELECT ... FOR UPDATE). Durum değiştirirken kullanılır:
    // iki kişi aynı anda basarsa ikincisi birincinin bitmesini bekler ve siparişin yeni durumunu görür.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Siparis> findKilitliByIdAndDukkanId(Long id, Long dukkanId);

    // Verilen kalemlerin siparişlerini kilitler. Hep numara sırasıyla: iki işlem birbirinin kilidini karşılıklı beklemez.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select s from Siparis s
            where s.dukkan.id = :dukkanId
              and exists (select 1 from SiparisKalemi k where k.siparis = s and k.id in :kalemIdler)
            order by s.id""")
    List<Siparis> kalemlerinSiparisleriniKilitle(@Param("dukkanId") Long dukkanId,
                                                 @Param("kalemIdler") Collection<Long> kalemIdler);

    // Dükkanın bütün siparişleri, en yeni üstte. @EntityGraph: müşteri aynı sorguda birlikte yüklenir;
    // yoksa listede her satır için müşteriyi okumak ayrı bir sorgu olurdu ("N+1" sorunu).
    @EntityGraph(attributePaths = "musteri")
    List<Siparis> findByDukkanIdOrderByIdDesc(Long dukkanId);

}
