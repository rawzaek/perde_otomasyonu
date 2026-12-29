package com.java.perde.uyelik.controller;

import com.java.perde.uyelik.dto.request.ElemanGirisIzniRequest;
import com.java.perde.uyelik.dto.request.ElemanYetkileriRequest;
import com.java.perde.uyelik.dto.response.ElemanResponse;
import com.java.perde.uyelik.service.ElemanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Dükkanın elemanlarını yönetme uç noktaları. Sadece patron; dükkan bilgisi token'dan alınır. */
@RestController
@RequestMapping("/api/dukkan/elemanlar")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATRON')") // Sınıfın üstünde: bütün metotlar için geçerli
public class ElemanController {

    private final ElemanService elemanService;

    // GET /api/dukkan/elemanlar -> dükkanın elemanları, yetkileri ve giriş izinleri
    @GetMapping
    public ResponseEntity<List<ElemanResponse>> listele(@AuthenticationPrincipal Jwt token) {
        return ResponseEntity.ok(elemanService.dukkaninElemanlari(dukkanId(token)));
    }

    // PUT /api/dukkan/elemanlar/{id}/yetkiler -> { "yetkiler": ["SIPARIS_GORUNTULEME"] } eskilerin yerine geçer
    @PutMapping("/{id}/yetkiler")
    public ResponseEntity<ElemanResponse> yetkileriDegistir(@AuthenticationPrincipal Jwt token, @PathVariable Long id,
                                                            @Valid @RequestBody ElemanYetkileriRequest istek) {
        return ResponseEntity.ok(elemanService.yetkileriDegistir(dukkanId(token), id, istek.yetkiler()));
    }

    // PUT /api/dukkan/elemanlar/{id}/giris-izni -> { "aktif": false } girişini kapatır, true yeniden açar
    @PutMapping("/{id}/giris-izni")
    public ResponseEntity<ElemanResponse> girisIzniniDegistir(@AuthenticationPrincipal Jwt token, @PathVariable Long id,
                                                              @Valid @RequestBody ElemanGirisIzniRequest istek) {
        return ResponseEntity.ok(elemanService.girisIzniniDegistir(dukkanId(token), id, istek.aktif()));
    }

    private static Long dukkanId(Jwt token) {
        return ((Number) token.getClaim("dukkanId")).longValue();
    }

}
