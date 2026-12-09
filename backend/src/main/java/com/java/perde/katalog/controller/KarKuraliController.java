package com.java.perde.katalog.controller;

import com.java.perde.katalog.dto.request.KarKuraliRequest;
import com.java.perde.katalog.dto.response.KarKuraliKayitSonucu;
import com.java.perde.katalog.dto.response.KarKuraliResponse;
import com.java.perde.katalog.service.KarKuraliService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

/** Kâr kuralı uç noktaları. Sadece patron kullanır; dükkan bilgisi token'dan alınır. */
@RestController
@RequestMapping("/api/katalog/kar-kurallari")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATRON')")
public class KarKuraliController {

    private final KarKuraliService karKuraliService;

    // PUT /api/katalog/kar-kurallari/{urunTuruId} -> kuralı oluşturur ya da günceller.
    // Yeni kural 201, var olanın güncellenmesi 200 döner; ürün türü yoksa ya da başka dükkanınsa 404.
    @PutMapping("/{urunTuruId}")
    public ResponseEntity<KarKuraliResponse> kaydet(@AuthenticationPrincipal Jwt token,
                                                     @PathVariable Long urunTuruId,
                                                     @Valid @RequestBody KarKuraliRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        KarKuraliKayitSonucu sonuc = karKuraliService.kaydet(dukkanId, urunTuruId, istek);
        HttpStatus durum = sonuc.yeniOlusturuldu() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(durum).body(sonuc.kural());
    }

    // GET /api/katalog/kar-kurallari -> dükkanın kâr kurallarını listeler.
    @GetMapping
    public ResponseEntity<List<KarKuraliResponse>> listele(@AuthenticationPrincipal Jwt token) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(karKuraliService.listele(dukkanId));
    }

}
