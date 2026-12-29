package com.java.perde.siparis.controller;

import com.java.perde.siparis.dto.request.GidenRequest;
import com.java.perde.siparis.dto.request.RandevuRequest;
import com.java.perde.siparis.dto.response.SahaIsiResponse;
import com.java.perde.siparis.enums.SahaIsiTuru;
import com.java.perde.siparis.service.SahaIsiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Ölçüye ve montaja ne zaman, kimin gideceği. {tur}: OLCU ya da MONTAJ; sipariş o an o işi beklemiyorsa 400.
 * Bilgi sipariş detayında (sahaIsleri) ve listesinde (sahaIsi) okunur, ayrı bir GET yoktur.
 */
@RestController
@RequestMapping("/api/siparisler/{siparisId}/saha-isleri/{tur}")
@RequiredArgsConstructor
public class SahaIsiController {

    private static final String RANDEVU_VEREBILIR = "hasRole('PATRON') or hasAuthority('YETKI_RANDEVU_OLUSTURMA')";

    private final SahaIsiService sahaIsiService;

    // PUT .../randevu -> { "zaman": "2026-12-30T11:00:00Z" } randevuyu yazar ya da değiştirir. Geçmiş zaman 400.
    @PutMapping("/randevu")
    @PreAuthorize(RANDEVU_VEREBILIR)
    public ResponseEntity<SahaIsiResponse> randevuVer(@AuthenticationPrincipal Jwt token, @PathVariable Long siparisId,
                                                      @PathVariable SahaIsiTuru tur, @Valid @RequestBody RandevuRequest istek) {
        return ResponseEntity.ok(sahaIsiService.randevuVer(dukkanId(token), siparisId, tur, istek.zaman()));
    }

    // DELETE .../randevu -> randevuyu kaldırır, giden kişi durur
    @DeleteMapping("/randevu")
    @PreAuthorize(RANDEVU_VEREBILIR)
    public ResponseEntity<SahaIsiResponse> randevuKaldir(@AuthenticationPrincipal Jwt token, @PathVariable Long siparisId,
                                                         @PathVariable SahaIsiTuru tur) {
        return ResponseEntity.ok(sahaIsiService.randevuVer(dukkanId(token), siparisId, tur, null));
    }

    // PUT .../ustlen -> "ben gidiyorum". Gövde yok. İşi başkası aldıysa 400.
    @PutMapping("/ustlen")
    @PreAuthorize("hasAuthority('YETKI_IS_USTLENME')")
    public ResponseEntity<SahaIsiResponse> ustlen(@AuthenticationPrincipal Jwt token, @PathVariable Long siparisId,
                                                  @PathVariable SahaIsiTuru tur) {
        return ResponseEntity.ok(sahaIsiService.ustlen(dukkanId(token), calisanId(token), siparisId, tur));
    }

    // PUT .../giden -> { "calisanId": 5 } patron gidecek kişiyi seçer ya da değiştirir; kendisi de olabilir
    @PutMapping("/giden")
    @PreAuthorize("hasRole('PATRON')")
    public ResponseEntity<SahaIsiResponse> gideniSec(@AuthenticationPrincipal Jwt token, @PathVariable Long siparisId,
                                                     @PathVariable SahaIsiTuru tur, @Valid @RequestBody GidenRequest istek) {
        return ResponseEntity.ok(sahaIsiService.gideniSec(dukkanId(token), siparisId, tur, istek.calisanId()));
    }

    // DELETE .../giden -> giden kişi işi bırakır ya da patron onu işten alır; başkası 403.
    // Yetki şartı yok: yetkisi sonradan alınan eleman da üstündeki işi bırakabilmeli.
    @DeleteMapping("/giden")
    @PreAuthorize("hasAnyRole('PATRON', 'ELEMAN')")
    public ResponseEntity<SahaIsiResponse> birak(@AuthenticationPrincipal Jwt token, @PathVariable Long siparisId,
                                                 @PathVariable SahaIsiTuru tur) {
        boolean patron = "PATRON".equals(token.getClaimAsString("rol"));
        return ResponseEntity.ok(sahaIsiService.birak(dukkanId(token), calisanId(token), patron, siparisId, tur));
    }

    private static Long dukkanId(Jwt token) {
        return ((Number) token.getClaim("dukkanId")).longValue();
    }

    private static Long calisanId(Jwt token) {
        return Long.valueOf(token.getSubject()); // Token'ın "sub" alanı çalışanın id'si
    }

}
