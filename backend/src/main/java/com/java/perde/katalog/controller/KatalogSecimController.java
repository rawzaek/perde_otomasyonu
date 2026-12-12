package com.java.perde.katalog.controller;

import com.java.perde.katalog.dto.response.KatalogSecimResponse;
import com.java.perde.katalog.service.KatalogSecimService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Sipariş formu için katalog seçim listesi. Diğer katalog uç noktalarından farklı olarak elemana da açık. */
@RestController
@RequestMapping("/api/katalog/secim")
@RequiredArgsConstructor
public class KatalogSecimController {

    private final KatalogSecimService katalogSecimService;

    // GET /api/katalog/secim -> ürün türleri, kumaşlar, stor/jaluzi ve korniş modelleri; fiyatsız.
    // Patron, sipariş oluşturma ya da ölçü yetkili eleman (evde kalem eklerken de gerekir).
    @GetMapping
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_SIPARIS_OLUSTURMA') or hasAuthority('YETKI_OLCU_GIRME_DUZENLEME')")
    public ResponseEntity<KatalogSecimResponse> secimListesi(@AuthenticationPrincipal Jwt token) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(katalogSecimService.secimListesi(dukkanId));
    }

}
