package com.java.perde.katalog.controller;

import com.java.perde.katalog.dto.request.TedarikciRequest;
import com.java.perde.katalog.dto.response.TedarikciResponse;
import com.java.perde.katalog.service.TedarikciService;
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

/** Tedarikçi uç noktaları. Sadece patron kullanır; dükkan bilgisi token'dan alınır. */
@RestController
@RequestMapping("/api/katalog/tedarikciler")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATRON')")
public class TedarikciController {

    private final TedarikciService tedarikciService;

    // POST /api/katalog/tedarikciler -> yeni tedarikçi ekler. Başarılıysa 201 döner.
    @PostMapping
    public ResponseEntity<TedarikciResponse> olustur(@AuthenticationPrincipal Jwt token,
                                                      @Valid @RequestBody TedarikciRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        TedarikciResponse cevap = tedarikciService.olustur(dukkanId, istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

    // GET /api/katalog/tedarikciler -> dükkanın tedarikçilerini listeler.
    @GetMapping
    public ResponseEntity<List<TedarikciResponse>> listele(@AuthenticationPrincipal Jwt token) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(tedarikciService.listele(dukkanId));
    }

}
