package com.java.perde.siparis.controller;

import com.java.perde.siparis.dto.request.TadilatOlusturRequest;
import com.java.perde.siparis.dto.response.SiparisResponse;
import com.java.perde.siparis.dto.response.TadilatSecenegiResponse;
import com.java.perde.siparis.service.TadilatService;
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

/** Tadilat siparişi açma. İlerletme, iptal, ödeme ve dikiş talebi normal siparişin uçlarıyla yapılır. */
@RestController
@RequestMapping("/api/siparisler/tadilat")
@PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_SIPARIS_OLUSTURMA')")
@RequiredArgsConstructor
public class TadilatController {

    private final TadilatService tadilatService;

    // GET /api/siparisler/tadilat/secenekler -> perde türleri, yapılabilen işlemler ve dükkanın fiyatları
    @GetMapping("/secenekler")
    public ResponseEntity<List<TadilatSecenegiResponse>> secenekler(@AuthenticationPrincipal Jwt token) {
        return ResponseEntity.ok(tadilatService.secenekler(dukkanId(token)));
    }

    // POST /api/siparisler/tadilat -> tadilat siparişi açar, 201 ve siparişin tamamı döner. Örnek gövde:
    // { "musteriId": 1, "adresId": 1, "perdeler": [ { "perdeTuru": "KUMAS", "odaAdi": "Salon", "aciklama": null,
    //   "islemler": [ { "tur": "BOY_KISALTMA", "adet": 2, "yeniOlcu": 240 } ] } ] }
    @PostMapping
    public ResponseEntity<SiparisResponse> olustur(@AuthenticationPrincipal Jwt token,
                                                   @Valid @RequestBody TadilatOlusturRequest istek) {
        boolean patron = "PATRON".equals(token.getClaimAsString("rol"));
        return ResponseEntity.status(HttpStatus.CREATED).body(tadilatService.olustur(dukkanId(token), istek, patron));
    }

    private static Long dukkanId(Jwt token) {
        return ((Number) token.getClaim("dukkanId")).longValue();
    }

}
