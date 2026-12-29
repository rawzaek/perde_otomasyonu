package com.java.perde.bildirim.controller;

import com.java.perde.bildirim.dto.response.TelegramBaglantisiResponse;
import com.java.perde.bildirim.dto.response.TelegramDurumuResponse;
import com.java.perde.bildirim.service.TelegramBaglantiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Müşterinin Telegram'ını bağlama. Yetki, müşteri kaydıyla aynıdır; başka dükkanın müşterisi 404 döner. */
@RestController
@RequestMapping("/api/musteri/{musteriId}/telegram")
@PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_SIPARIS_OLUSTURMA')")
@RequiredArgsConstructor
public class TelegramBaglantiController {

    private final TelegramBaglantiService baglantiService;

    // GET -> bot açık mı, müşteri bağlı mı
    @GetMapping
    public ResponseEntity<TelegramDurumuResponse> durum(@AuthenticationPrincipal Jwt token, @PathVariable Long musteriId) {
        return ResponseEntity.ok(baglantiService.durum(dukkanId(token), musteriId));
    }

    // POST -> müşteriye gönderilecek yeni bağlantı üretir, eskisi geçersiz olur. 201. Bot açık değilse 400.
    @PostMapping
    public ResponseEntity<TelegramBaglantisiResponse> olustur(@AuthenticationPrincipal Jwt token,
                                                              @PathVariable Long musteriId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(baglantiService.olustur(dukkanId(token), musteriId));
    }

    // DELETE -> müşterinin Telegram'ını ayırır, bekleyen bağlantısını da geçersiz yapar. 204.
    @DeleteMapping
    public ResponseEntity<Void> kaldir(@AuthenticationPrincipal Jwt token, @PathVariable Long musteriId) {
        baglantiService.kaldir(dukkanId(token), musteriId);
        return ResponseEntity.noContent().build();
    }

    private static Long dukkanId(Jwt token) {
        return ((Number) token.getClaim("dukkanId")).longValue();
    }

}
