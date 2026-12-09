package com.java.perde.katalog.controller;

import com.java.perde.katalog.dto.request.DahiliFiyatKalemiRequest;
import com.java.perde.katalog.dto.response.DahiliFiyatKalemiResponse;
import com.java.perde.katalog.service.DahiliFiyatKalemiService;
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

/** Dahili fiyat listesi uç noktaları. Sadece patron kullanır; dükkan bilgisi token'dan alınır. */
@RestController
@RequestMapping("/api/katalog/dahili-fiyatlar")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATRON')")
public class DahiliFiyatKalemiController {

    private final DahiliFiyatKalemiService kalemService;

    // POST /api/katalog/dahili-fiyatlar -> listeye yeni kalem ekler. Başarılıysa 201 döner.
    @PostMapping
    public ResponseEntity<DahiliFiyatKalemiResponse> olustur(@AuthenticationPrincipal Jwt token,
                                                              @Valid @RequestBody DahiliFiyatKalemiRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        DahiliFiyatKalemiResponse cevap = kalemService.olustur(dukkanId, istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

    // GET /api/katalog/dahili-fiyatlar -> dükkanın dahili fiyat listesini döner.
    @GetMapping
    public ResponseEntity<List<DahiliFiyatKalemiResponse>> listele(@AuthenticationPrincipal Jwt token) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(kalemService.listele(dukkanId));
    }

    // PUT /api/katalog/dahili-fiyatlar/{id} -> kalemi (ad, fiyat, birim) günceller. Kalem yoksa ya da başka dükkanınsa 404.
    @PutMapping("/{id}")
    public ResponseEntity<DahiliFiyatKalemiResponse> guncelle(@AuthenticationPrincipal Jwt token,
                                                               @PathVariable Long id,
                                                               @Valid @RequestBody DahiliFiyatKalemiRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(kalemService.guncelle(dukkanId, id, istek));
    }

}
