package com.java.perde.katalog.controller;

import com.java.perde.katalog.dto.request.KumasRequest;
import com.java.perde.katalog.dto.response.KumasResponse;
import com.java.perde.katalog.service.KumasService;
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

/** Kumaş uç noktaları. Sadece patron kullanır; dükkan bilgisi token'dan alınır. */
@RestController
@RequestMapping("/api/katalog/kumaslar")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATRON')")
public class KumasController {

    private final KumasService kumasService;

    // POST /api/katalog/kumaslar -> yeni kumaş ekler. Başarılıysa 201 döner.
    @PostMapping
    public ResponseEntity<KumasResponse> olustur(@AuthenticationPrincipal Jwt token,
                                                  @Valid @RequestBody KumasRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        KumasResponse cevap = kumasService.olustur(dukkanId, istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

    // GET /api/katalog/kumaslar -> dükkanın kumaşlarını listeler.
    @GetMapping
    public ResponseEntity<List<KumasResponse>> listele(@AuthenticationPrincipal Jwt token) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(kumasService.listele(dukkanId));
    }

    // PUT /api/katalog/kumaslar/{id} -> kumaşı günceller. Kumaş yoksa ya da başka dükkanınsa 404 döner.
    @PutMapping("/{id}")
    public ResponseEntity<KumasResponse> guncelle(@AuthenticationPrincipal Jwt token,
                                                   @PathVariable Long id,
                                                   @Valid @RequestBody KumasRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(kumasService.guncelle(dukkanId, id, istek));
    }

}
