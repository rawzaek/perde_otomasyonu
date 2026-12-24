package com.java.perde.odeme.repository;

import com.java.perde.odeme.entity.TaksitPlani;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TaksitPlaniRepository extends JpaRepository<TaksitPlani, Long> {

    Optional<TaksitPlani> findBySiparisId(Long siparisId);

}
