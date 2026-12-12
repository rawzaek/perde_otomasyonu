package com.java.perde.katalog.controller;

import com.java.perde.katalog.dto.request.StorJaluziModeliRequest;
import com.java.perde.katalog.dto.response.StorJaluziModeliResponse;
import com.java.perde.katalog.service.StorJaluziModeliService;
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

/** Stor/jaluzi modeli uç noktaları. Sadece patron kullanır; dükkan bilgisi token'dan alınır. */
@RestController
@RequestMapping("/api/katalog/stor-jaluzi-modelleri")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATRON')")
public class StorJaluziModeliController {

    private final StorJaluziModeliService modelService;

    // POST /api/katalog/stor-jaluzi-modelleri -> yeni model ekler. Başarılıysa 201 döner.
    @PostMapping
    public ResponseEntity<StorJaluziModeliResponse> olustur(@AuthenticationPrincipal Jwt token,
                                                             @Valid @RequestBody StorJaluziModeliRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        StorJaluziModeliResponse cevap = modelService.olustur(dukkanId, istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

    // GET /api/katalog/stor-jaluzi-modelleri -> dükkanın modellerini listeler.
    @GetMapping
    public ResponseEntity<List<StorJaluziModeliResponse>> listele(@AuthenticationPrincipal Jwt token) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(modelService.listele(dukkanId));
    }

    // PUT /api/katalog/stor-jaluzi-modelleri/{id} -> modeli günceller. Model yoksa ya da başka dükkanınsa 404 döner.
    @PutMapping("/{id}")
    public ResponseEntity<StorJaluziModeliResponse> guncelle(@AuthenticationPrincipal Jwt token,
                                                              @PathVariable Long id,
                                                              @Valid @RequestBody StorJaluziModeliRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(modelService.guncelle(dukkanId, id, istek));
    }

}
