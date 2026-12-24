package com.java.perde.odeme.controller;

import com.java.perde.odeme.dto.request.OdemeAlRequest;
import com.java.perde.odeme.dto.request.TaksitTahsilatRequest;
import com.java.perde.odeme.dto.response.OdemeOzetiResponse;
import com.java.perde.odeme.dto.response.OdemeResponse;
import com.java.perde.odeme.dto.response.TeyitBekleyenResponse;
import com.java.perde.odeme.service.OdemeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Ödeme uç noktaları. Dükkan ve çalışan bilgisi token'dan alınır. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OdemeController {

    private final OdemeService odemeService;

    // GET /api/siparisler/{siparisId}/odemeler -> borç, kalan tutar, ödemeler ve varsa taksit planı
    @GetMapping("/siparisler/{siparisId}/odemeler")
    @PreAuthorize("hasRole('PATRON') or hasAnyAuthority('YETKI_ODEME_ALMA', 'YETKI_TAKSIT_TAHSILATI', "
            + "'YETKI_TAKSIT_SECENEGI_UYGULAMA', 'YETKI_OLCU_GIRME_DUZENLEME')")
    public ResponseEntity<OdemeOzetiResponse> ozet(@AuthenticationPrincipal Jwt token, @PathVariable Long siparisId) {
        return ResponseEntity.ok(odemeService.ozet(dukkanId(token), siparisId));
    }

    // POST /api/siparisler/{siparisId}/odemeler -> ödeme alır. 201 ve güncel ödeme özeti.
    // Patron ya da ODEME_ALMA yetkili eleman. Ölçü yetkisi olan eleman evde sadece kapora alabilir (Yetki notu).
    @PostMapping("/siparisler/{siparisId}/odemeler")
    @PreAuthorize("hasRole('PATRON') or hasAnyAuthority('YETKI_ODEME_ALMA', 'YETKI_OLCU_GIRME_DUZENLEME')")
    public ResponseEntity<OdemeOzetiResponse> odemeAl(@AuthenticationPrincipal Jwt token, @PathVariable Long siparisId,
                                                      @Valid @RequestBody OdemeAlRequest istek) {
        boolean patron = "PATRON".equals(token.getClaimAsString("rol"));
        List<String> yetkiler = token.getClaimAsStringList("yetkiler"); // Patronda yok (null)
        boolean sadeceKapora = !patron && (yetkiler == null || !yetkiler.contains("ODEME_ALMA"));
        OdemeOzetiResponse cevap = odemeService.odemeAl(dukkanId(token), calisanId(token), sadeceKapora, siparisId, istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

    // POST /api/taksitler/{taksitId}/tahsilat -> taksiti tahsil eder. 201 ve güncel ödeme özeti.
    @PostMapping("/taksitler/{taksitId}/tahsilat")
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_TAKSIT_TAHSILATI')")
    public ResponseEntity<OdemeOzetiResponse> taksitTahsilEt(@AuthenticationPrincipal Jwt token,
                                                             @PathVariable Long taksitId,
                                                             @Valid @RequestBody TaksitTahsilatRequest istek) {
        OdemeOzetiResponse cevap = odemeService.taksitTahsilEt(dukkanId(token), calisanId(token), taksitId, istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

    // GET /api/odemeler/teyit-bekleyenler -> patronun teyit edeceği IBAN ödemeleri
    @GetMapping("/odemeler/teyit-bekleyenler")
    @PreAuthorize("hasRole('PATRON')")
    public ResponseEntity<List<TeyitBekleyenResponse>> teyitBekleyenler(@AuthenticationPrincipal Jwt token) {
        return ResponseEntity.ok(odemeService.teyitBekleyenler(dukkanId(token)));
    }

    // PUT /api/odemeler/{id}/onayla -> para hesaba geldi, borçtan düşülür
    @PutMapping("/odemeler/{id}/onayla")
    @PreAuthorize("hasRole('PATRON')")
    public ResponseEntity<OdemeResponse> onayla(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        return ResponseEntity.ok(odemeService.teyitEt(dukkanId(token), id, true));
    }

    // PUT /api/odemeler/{id}/reddet -> para gelmedi, borç aynen kalır
    @PutMapping("/odemeler/{id}/reddet")
    @PreAuthorize("hasRole('PATRON')")
    public ResponseEntity<OdemeResponse> reddet(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        return ResponseEntity.ok(odemeService.teyitEt(dukkanId(token), id, false));
    }

    private static Long dukkanId(Jwt token) {
        return ((Number) token.getClaim("dukkanId")).longValue();
    }

    private static Long calisanId(Jwt token) {
        return Long.valueOf(token.getSubject()); // Token'ın "sub" alanı çalışanın id'si
    }

}
