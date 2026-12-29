package com.java.perde.siparis.repository;

import com.java.perde.siparis.entity.SiparisKalemi;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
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

    // Dükkanın verilen durumdaki siparişlerinin katalogdan seçilmiş kalemleri (tadilat hariç), eski sipariş önce.
    // Müşteri ve ürün türü aynı sorguda gelir; kumaş, model ve tedarikçi her kayıt için bir kez okunur.
    @EntityGraph(attributePaths = {"siparis", "siparis.musteri", "urunTuru"})
    @Query("""
            select k from SiparisKalemi k
            where k.siparis.dukkan.id = :dukkanId and k.siparis.durum = :durum and k.siparis.tadilat = false
            order by k.siparis.id, k.id""")
    List<SiparisKalemi> urunKalemleri(@Param("dukkanId") Long dukkanId, @Param("durum") SiparisDurumKodu durum);

    // Siparişi iptal edilmiş ama iptali fabrikaya henüz bildirilmemiş kalemler, eski sipariş önce
    @EntityGraph(attributePaths = {"siparis", "siparis.musteri", "urunTuru"})
    @Query("""
            select k from SiparisKalemi k
            where k.siparis.dukkan.id = :dukkanId and k.fabrikaIptaliBekliyor = true
            order by k.siparis.id, k.id""")
    List<SiparisKalemi> iptaliBildirilecekKalemler(@Param("dukkanId") Long dukkanId);

    // Başka dükkanın kalemi listede dönmez
    List<SiparisKalemi> findByIdInAndSiparisDukkanId(Collection<Long> idler, Long dukkanId);

    // Dükkanın her siparişinin kalem sayısı, tek sorguda. Her satır: [siparisId (Long), kalemSayisi (Long)].
    // SQL karşılığı: SELECT siparis_id, COUNT(*) FROM siparis_kalemi ... GROUP BY siparis_id
    @Query("select k.siparis.id, count(k) from SiparisKalemi k where k.siparis.dukkan.id = :dukkanId group by k.siparis.id")
    List<Object[]> siparisBasinaKalemSayisi(@Param("dukkanId") Long dukkanId);

}
