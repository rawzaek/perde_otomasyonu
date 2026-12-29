package com.java.perde.siparis.repository;

import com.java.perde.siparis.entity.Olcu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface OlcuRepository extends JpaRepository<Olcu, Long> {

    // Bir kalemin bütün ölçüleri (her cam için bir satır)
    List<Olcu> findByKalemId(Long kalemId);

    // Bir siparişin bütün kalemlerinin ölçüleri tek sorguda (cevapta kalemlere dağıtılır)
    List<Olcu> findByKalemSiparisIdOrderById(Long siparisId);

    // Birden çok kalemin ölçüleri tek sorguda
    List<Olcu> findByKalemIdInOrderById(Collection<Long> kalemIdler);

}
