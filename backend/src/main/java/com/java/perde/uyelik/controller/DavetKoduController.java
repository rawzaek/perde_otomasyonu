package com.java.perde.uyelik.controller;

import com.java.perde.uyelik.dto.request.DavetKoduOlusturRequest;
import com.java.perde.uyelik.dto.response.DavetKoduResponse;
import com.java.perde.uyelik.service.DavetKoduService;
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

/** Davet kodu uç noktaları. Dükkan bilgisi istekten değil, giriş yapanın token'ından alınır. */
@RestController
@RequestMapping("/api/davet")
@RequiredArgsConstructor
public class DavetKoduController {

    private final DavetKoduService davetKoduService;

    // POST /api/davet -> davet kodu üretir. Başarılıysa 201 döner.
    // @PreAuthorize: metot çalışmadan önce kuralı kontrol eder; sağlanmazsa 403 döner. Sadece patron kod üretebilir.
    // @AuthenticationPrincipal: doğrulanmış token'ın içeriğini (Jwt) metoda verir.
    @PreAuthorize("hasRole('PATRON')")
    @PostMapping
    public ResponseEntity<DavetKoduResponse> olustur(@AuthenticationPrincipal Jwt token,
                                                      @Valid @RequestBody DavetKoduOlusturRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        DavetKoduResponse cevap = davetKoduService.olustur(dukkanId, istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

    // GET /api/davet -> dükkanın bütün davet kodları ve durumları, en yeni üstte. Sadece patron.
    @PreAuthorize("hasRole('PATRON')")
    @GetMapping
    public ResponseEntity<List<DavetKoduResponse>> listele(@AuthenticationPrincipal Jwt token) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(davetKoduService.listele(dukkanId));
    }

    // PUT /api/davet/{id}/iptal -> kullanılmamış kodu iptal eder. Gövde (body) yok.
    @PreAuthorize("hasRole('PATRON')")
    @PutMapping("/{id}/iptal")
    public ResponseEntity<DavetKoduResponse> iptalEt(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(davetKoduService.iptalEt(dukkanId, id));
    }

}
