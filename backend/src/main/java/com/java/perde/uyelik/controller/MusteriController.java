package com.java.perde.uyelik.controller;

import com.java.perde.uyelik.dto.request.MusteriKaydiRequest;
import com.java.perde.uyelik.dto.response.MusteriResponse;
import com.java.perde.uyelik.service.MusteriService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Müşteri uç noktaları. Dükkan bilgisi istekten değil, giriş yapanın token'ından alınır. */
@RestController
@RequestMapping("/api/musteri")
@RequiredArgsConstructor
public class MusteriController {

    private final MusteriService musteriService;

    // POST /api/musteri -> müşteri ve adres(ler)ini kaydeder. Başarılıysa 201 döner.
    // Patron ya da SIPARIS_OLUSTURMA yetkisi olan eleman yapabilir; terzi yapamaz (403).
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_SIPARIS_OLUSTURMA')")
    @PostMapping
    public ResponseEntity<MusteriResponse> olustur(@AuthenticationPrincipal Jwt token,
                                                    @Valid @RequestBody MusteriKaydiRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        MusteriResponse cevap = musteriService.olustur(dukkanId, istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

}
