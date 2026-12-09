package com.java.perde.katalog.controller;

import com.java.perde.katalog.dto.request.KornisModeliRequest;
import com.java.perde.katalog.dto.response.KornisModeliResponse;
import com.java.perde.katalog.service.KornisModeliService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Korniş modeli uç noktaları. Sadece patron kullanır; dükkan bilgisi token'dan alınır. */
@RestController
@RequestMapping("/api/katalog/kornis-modelleri")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATRON')")
public class KornisModeliController {

    private final KornisModeliService kornisModeliService;

    // POST /api/katalog/kornis-modelleri -> yeni korniş modeli ekler. Başarılıysa 201 döner.
    @PostMapping
    public ResponseEntity<KornisModeliResponse> olustur(@AuthenticationPrincipal Jwt token,
                                                  @Valid @RequestBody KornisModeliRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        KornisModeliResponse cevap = kornisModeliService.olustur(dukkanId, istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

    // GET /api/katalog/kornis-modelleri -> dükkanın korniş modellerini listeler.
    @GetMapping
    public ResponseEntity<List<KornisModeliResponse>> listele(@AuthenticationPrincipal Jwt token) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(kornisModeliService.listele(dukkanId));
    }

    // PUT /api/katalog/kornis-modelleri/{id} -> korniş modelini günceller. Korniş modeli yoksa ya da başka dükkanınsa 404 döner.
    @PutMapping("/{id}")
    public ResponseEntity<KornisModeliResponse> guncelle(@AuthenticationPrincipal Jwt token,
                                                   @PathVariable Long id,
                                                   @Valid @RequestBody KornisModeliRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(kornisModeliService.guncelle(dukkanId, id, istek));
    }

}
