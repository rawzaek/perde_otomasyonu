package com.java.perde.siparis.controller;

import com.java.perde.siparis.dto.request.SiparisOlusturRequest;
import com.java.perde.siparis.dto.response.SiparisDurumResponse;
import com.java.perde.siparis.dto.response.SiparisResponse;
import com.java.perde.siparis.service.SiparisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Sipariş uç noktaları. Dükkan bilgisi token'dan alınır. */
@RestController
@RequestMapping("/api/siparisler")
@RequiredArgsConstructor
public class SiparisController {

    private final SiparisService siparisService;

    // POST /api/siparisler -> siparişi kalemleri ve tahmini ölçüleriyle oluşturur, tahmini ücreti hesaplar. 201 döner.
    // Patron ya da SIPARIS_OLUSTURMA yetkisi olan eleman (müşteri kaydındaki kuralla aynı).
    // Alış fiyatı, işçilik ve kâr sadece patrona gösterilir; eleman satış fiyatını ve tahmini ücreti görür.
    @PostMapping
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_SIPARIS_OLUSTURMA')")
    public ResponseEntity<SiparisResponse> olustur(@AuthenticationPrincipal Jwt token,
                                                   @Valid @RequestBody SiparisOlusturRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        boolean patron = "PATRON".equals(token.getClaimAsString("rol"));
        SiparisResponse cevap = siparisService.olustur(dukkanId, istek, patron);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

    // PUT /api/siparisler/{id}/durum/ilerlet -> siparişi bir sonraki duruma geçirir. Gövde (body) yok.
    // Sadece patron. Sipariş yoksa ya da başka dükkanınsa 404, son durumdaysa 400.
    @PutMapping("/{id}/durum/ilerlet")
    @PreAuthorize("hasRole('PATRON')")
    public ResponseEntity<SiparisDurumResponse> durumIlerlet(@AuthenticationPrincipal Jwt token,
                                                              @PathVariable Long id) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(siparisService.durumIlerlet(dukkanId, id));
    }

}
