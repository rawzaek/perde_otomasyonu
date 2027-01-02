package com.java.perde.bildirim.entity;

import com.java.perde.ortak.entity.BaseEntity;
import com.java.perde.uyelik.entity.Musteri;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/** Müşteriye gönderilen Telegram bağlantısının içindeki tek kullanımlık, süreli kod. Kullanılınca silinir. */
@Entity
@Table(indexes = @Index(name = "telegram_baglanti_kodu_musteri_ix", columnList = "musteri_id"))
@Getter
@Setter
@NoArgsConstructor
public class TelegramBaglantiKodu extends BaseEntity {

    @Column(length = 64, nullable = false, unique = true) // Telegram en fazla 64 karakter kabul eder
    private String kod;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "musteri_id", nullable = false)
    private Musteri musteri;

    @Column(nullable = false)
    private Instant gecerlilikBitisi;

}
