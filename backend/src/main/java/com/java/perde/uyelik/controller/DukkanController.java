package com.java.perde.uyelik.controller;

import com.java.perde.uyelik.dto.request.DukkanAyarlariRequest;
import com.java.perde.uyelik.dto.response.DukkanAyarlariResponse;
import com.java.perde.uyelik.service.DukkanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Dükkan ayarları uç noktaları. Sadece patron; dükkan bilgisi token'dan alınır. */
@RestController
@RequestMapping("/api/dukkan/ayarlar")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATRON')") // Sınıfın üstünde: bütün metotlar için geçerli
public class DukkanController {

    private final DukkanService dukkanService;

    // GET /api/dukkan/ayarlar -> dükkanın güncel ayarları
    @GetMapping
    public ResponseEntity<DukkanAyarlariResponse> getir(@AuthenticationPrincipal Jwt token) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(dukkanService.ayarlariGetir(dukkanId));
    }

    // PUT /api/dukkan/ayarlar -> ayarları günceller
    @PutMapping
    public ResponseEntity<DukkanAyarlariResponse> guncelle(@AuthenticationPrincipal Jwt token,
                                                           @Valid @RequestBody DukkanAyarlariRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(dukkanService.ayarlariGuncelle(dukkanId, istek));
    }

}
