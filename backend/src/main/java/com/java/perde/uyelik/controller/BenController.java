package com.java.perde.uyelik.controller;

import com.java.perde.uyelik.dto.response.BenResponse;
import com.java.perde.uyelik.service.CalisanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Giriş yapan kişinin kendi bilgileri. Arayüz açılırken bir kez çağırır. */
@RestController
@RequestMapping("/api/ben")
@RequiredArgsConstructor
public class BenController {

    private final CalisanService calisanService;

    // GET /api/ben -> ad, rol, dükkan ve yetkiler. Giriş yapmış herkes (@PreAuthorize gerekmez; token yoksa 401).
    @GetMapping
    public ResponseEntity<BenResponse> ben(@AuthenticationPrincipal Jwt token) {
        Long calisanId = Long.valueOf(token.getSubject()); // Token'ın "sub" alanı çalışanın id'si
        return ResponseEntity.ok(calisanService.benimBilgilerim(calisanId));
    }

}
