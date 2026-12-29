package com.java.perde.bildirim.repository;

import com.java.perde.bildirim.entity.TelegramBaglantiKodu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TelegramBaglantiKoduRepository extends JpaRepository<TelegramBaglantiKodu, Long> {

    Optional<TelegramBaglantiKodu> findByKod(String kod);

    void deleteByMusteriId(Long musteriId);

}
