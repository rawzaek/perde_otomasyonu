package com.java.perde.bildirim.controller;

import com.java.perde.bildirim.dto.response.HareketSayfasiResponse;
import com.java.perde.bildirim.service.SistemHareketiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** "Kim ne yaptı" listesi. Ödeme tutarları da yazdığı için yalnız patron görür; dükkan token'dan alınır. */
@RestController
@RequestMapping("/api/sistem-hareketleri")
@RequiredArgsConstructor
public class SistemHareketiController {

    private final SistemHareketiService hareketService;

    // GET /api/sistem-hareketleri?oncekiId=120 -> en yeni üstte. oncekiId verilirse ondan daha eski hareketler gelir.
    @PreAuthorize("hasRole('PATRON')")
    @GetMapping
    public ResponseEntity<HareketSayfasiResponse> listele(@AuthenticationPrincipal Jwt token,
                                                          @RequestParam(required = false) Long oncekiId) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(hareketService.listele(dukkanId, oncekiId));
    }

}
