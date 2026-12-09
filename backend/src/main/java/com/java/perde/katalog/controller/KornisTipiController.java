package com.java.perde.katalog.controller;

import com.java.perde.katalog.dto.request.KornisTipiOlusturRequest;
import com.java.perde.katalog.dto.response.KornisTipiResponse;
import com.java.perde.katalog.service.KornisTipiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Korniş tipi uç noktaları. Şimdilik sadece patron kullanır; dükkan bilgisi token'dan alınır. */
@RestController
@RequestMapping("/api/katalog/kornis-tipleri")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATRON')")
public class KornisTipiController {

    private final KornisTipiService kornisTipiService;

    // POST /api/katalog/kornis-tipleri -> dükkana yeni korniş tipi ekler. Başarılıysa 201 döner.
    @PostMapping
    public ResponseEntity<KornisTipiResponse> olustur(@AuthenticationPrincipal Jwt token,
                                                       @Valid @RequestBody KornisTipiOlusturRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        KornisTipiResponse cevap = kornisTipiService.olustur(dukkanId, istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

    // GET /api/katalog/kornis-tipleri -> hazır tipleri ve dükkanın kendi tiplerini listeler.
    @GetMapping
    public ResponseEntity<List<KornisTipiResponse>> listele(@AuthenticationPrincipal Jwt token) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(kornisTipiService.listele(dukkanId));
    }

}
