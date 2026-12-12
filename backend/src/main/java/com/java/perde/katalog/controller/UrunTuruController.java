package com.java.perde.katalog.controller;

import com.java.perde.katalog.dto.request.UrunTuruOlusturRequest;
import com.java.perde.katalog.dto.response.UrunTuruResponse;
import com.java.perde.katalog.service.UrunTuruService;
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

/** Ürün türü uç noktaları. Sadece patron kullanır; dükkan bilgisi token'dan alınır. */
@RestController
@RequestMapping("/api/katalog/urun-turleri")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATRON')") // Sınıfın tüm uç noktalarına uygulanır
public class UrunTuruController {

    private final UrunTuruService urunTuruService;

    // POST /api/katalog/urun-turleri -> yeni ürün türü ekler. Başarılıysa 201 döner.
    @PostMapping
    public ResponseEntity<UrunTuruResponse> olustur(@AuthenticationPrincipal Jwt token,
                                                     @Valid @RequestBody UrunTuruOlusturRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        UrunTuruResponse cevap = urunTuruService.olustur(dukkanId, istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

    // GET /api/katalog/urun-turleri -> dükkanın ürün türlerini listeler.
    @GetMapping
    public ResponseEntity<List<UrunTuruResponse>> listele(@AuthenticationPrincipal Jwt token) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(urunTuruService.listele(dukkanId));
    }

}
