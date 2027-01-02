package com.java.perde.siparis.controller;

import com.java.perde.siparis.dto.request.FabrikaIptaliRequest;
import com.java.perde.siparis.dto.request.FabrikaSiparisiRequest;
import com.java.perde.siparis.dto.response.FabrikaListesiResponse;
import com.java.perde.siparis.service.FabrikaListesiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Fabrika listesi uç noktaları. Patron ya da FABRIKA_SIPARISI yetkili eleman. */
@RestController
@RequestMapping("/api/fabrika-listesi")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_FABRIKA_SIPARISI')")
public class FabrikaListesiController {

    private final FabrikaListesiService fabrikaListesiService;

    // GET /api/fabrika-listesi -> istenecek ürünler, tedarikçiye göre. ?verilenler=true siparişi verilmiş olanlar.
    @GetMapping
    public ResponseEntity<List<FabrikaListesiResponse>> listele(@AuthenticationPrincipal Jwt token,
                                                                @RequestParam(defaultValue = "false") boolean verilenler) {
        return ResponseEntity.ok(fabrikaListesiService.listele(dukkanId(token), verilenler));
    }

    // PUT /api/fabrika-listesi -> { "kalemIdler": [4, 7], "verildi": true } işaretler; false işareti geri alır. 204.
    @PutMapping
    public ResponseEntity<Void> isaretle(@AuthenticationPrincipal Jwt token,
                                         @Valid @RequestBody FabrikaSiparisiRequest istek) {
        fabrikaListesiService.isaretle(dukkanId(token), istek.kalemIdler(), istek.verildi());
        return ResponseEntity.noContent().build();
    }

    // GET /api/fabrika-listesi/iptaller -> iptali fabrikaya bildirilecek ürünler, tedarikçiye göre
    @GetMapping("/iptaller")
    public ResponseEntity<List<FabrikaListesiResponse>> iptaller(@AuthenticationPrincipal Jwt token) {
        return ResponseEntity.ok(fabrikaListesiService.iptaller(dukkanId(token)));
    }

    // PUT /api/fabrika-listesi/iptaller -> { "kalemIdler": [4, 7] } iptali fabrikaya bildirildi, listeden kalkar. 204.
    @PutMapping("/iptaller")
    public ResponseEntity<Void> iptaliBildirildi(@AuthenticationPrincipal Jwt token,
                                                 @Valid @RequestBody FabrikaIptaliRequest istek) {
        fabrikaListesiService.iptaliBildirildi(dukkanId(token), istek.kalemIdler());
        return ResponseEntity.noContent().build();
    }

    private static Long dukkanId(Jwt token) {
        return ((Number) token.getClaim("dukkanId")).longValue();
    }

}
