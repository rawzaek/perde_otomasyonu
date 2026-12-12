package com.java.perde.siparis.repository;

import com.java.perde.siparis.entity.SiparisKalemi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SiparisKalemiRepository extends JpaRepository<SiparisKalemi, Long> {

    // Bir siparişin bütün kalemleri (alt sınıflar da gelir)
    List<SiparisKalemi> findBySiparisId(Long siparisId);

    // Siparişin kalemleri eklenme sırasıyla (cevapta hep aynı sırada görünsün diye)
    List<SiparisKalemi> findBySiparisIdOrderById(Long siparisId);

    // Kalem o siparişin değilse bulunamaz (boş döner)
    Optional<SiparisKalemi> findByIdAndSiparisId(Long id, Long siparisId);

    // Dükkanın her siparişinin kalem sayısı, tek sorguda. Her satır: [siparisId (Long), kalemSayisi (Long)].
    // SQL karşılığı: SELECT siparis_id, COUNT(*) FROM siparis_kalemi ... GROUP BY siparis_id
    @Query("select k.siparis.id, count(k) from SiparisKalemi k where k.siparis.dukkan.id = :dukkanId group by k.siparis.id")
    List<Object[]> siparisBasinaKalemSayisi(@Param("dukkanId") Long dukkanId);

}
