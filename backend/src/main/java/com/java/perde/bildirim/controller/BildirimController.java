package com.java.perde.bildirim.controller;

import com.java.perde.bildirim.dto.response.BildirimSayfasiResponse;
import com.java.perde.bildirim.dto.response.OkunmamisSayisiResponse;
import com.java.perde.bildirim.service.BildirimService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Giriş yapan kişinin kendi bildirimleri. Kişi istekten değil token'dan alınır; başkasının bildirimi görülemez.
 * Giriş yapmış herkes kullanır (@PreAuthorize gerekmez; token yoksa 401).
 */
@RestController
@RequestMapping("/api/bildirimler")
@RequiredArgsConstructor
public class BildirimController {

    private final BildirimService bildirimService;

    // GET /api/bildirimler?oncekiId=120 -> en yeni üstte. oncekiId verilirse ondan daha eski bildirimler gelir.
    @GetMapping
    public ResponseEntity<BildirimSayfasiResponse> listele(@AuthenticationPrincipal Jwt token,
                                                           @RequestParam(required = false) Long oncekiId) {
        return ResponseEntity.ok(bildirimService.listele(kisiId(token), token.getClaimAsString("rol"), oncekiId));
    }

    // GET /api/bildirimler/okunmamis-sayisi -> zilin üstündeki sayı
    @GetMapping("/okunmamis-sayisi")
    public ResponseEntity<OkunmamisSayisiResponse> okunmamisSayisi(@AuthenticationPrincipal Jwt token) {
        return ResponseEntity.ok(new OkunmamisSayisiResponse(bildirimService.okunmamisSayisi(kisiId(token))));
    }

    // PUT /api/bildirimler/{id}/okundu -> bir bildirimi okundu yapar. Başkasınınsa 404. Gövde yok, 204.
    @PutMapping("/{id}/okundu")
    public ResponseEntity<Void> okunduYap(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        bildirimService.okunduYap(kisiId(token), id);
        return ResponseEntity.noContent().build();
    }

    // PUT /api/bildirimler/okundu -> kişinin bütün bildirimlerini okundu yapar. Gövde yok, 204.
    @PutMapping("/okundu")
    public ResponseEntity<Void> hepsiniOkunduYap(@AuthenticationPrincipal Jwt token) {
        bildirimService.hepsiniOkunduYap(kisiId(token));
        return ResponseEntity.noContent().build();
    }

    private static Long kisiId(Jwt token) {
        return Long.valueOf(token.getSubject()); // Token'ın "sub" alanı çalışanın id'si
    }

}
