package com.java.perde.uyelik.controller;

import com.java.perde.uyelik.dto.request.DukkanaBaglanRequest;
import com.java.perde.uyelik.dto.response.DukkanaBaglanmaResponse;
import com.java.perde.uyelik.service.TerziService;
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

/** Terzi uç noktaları. Terzinin kimliği istekten değil, giriş yapanın token'ından alınır. */
@RestController
@RequestMapping("/api/terzi")
@RequiredArgsConstructor
public class TerziController {

    private final TerziService terziService;

    // POST /api/terzi/dukkan-ekle -> terzi koduyla dükkana bağlanır. Başarılıysa 201 döner. Sadece terzi yapabilir.
    @PreAuthorize("hasRole('TERZI')")
    @PostMapping("/dukkan-ekle")
    public ResponseEntity<DukkanaBaglanmaResponse> dukkanaBaglan(@AuthenticationPrincipal Jwt token,
                                                                  @Valid @RequestBody DukkanaBaglanRequest istek) {
        Long terziId = Long.valueOf(token.getSubject()); // Token'ın sub değeri çalışanın id'sidir
        DukkanaBaglanmaResponse cevap = terziService.dukkanaBaglan(terziId, istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

}
