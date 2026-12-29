package com.java.perde.uretim.controller;

import com.java.perde.siparis.controller.SiparisController;
import com.java.perde.uretim.dto.request.DikisTalebiRequest;
import com.java.perde.uretim.dto.response.DikisIsiResponse;
import com.java.perde.uretim.dto.response.DikisTalebiResponse;
import com.java.perde.uretim.service.DikisTalebiService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Dikiş talebi uç noktaları: patron gönderir ve geri çeker, terzi kabul eder ve tamamlar. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DikisTalebiController {

    private final DikisTalebiService dikisTalebiService;

    // POST /api/siparisler/{siparisId}/dikis-talebi -> { "terziIdler": [4, 7] } talebi seçilen terzilere gönderir. 201.
    @PostMapping("/siparisler/{siparisId}/dikis-talebi")
    @PreAuthorize("hasRole('PATRON')")
    public ResponseEntity<DikisTalebiResponse> gonder(@AuthenticationPrincipal Jwt token, @PathVariable Long siparisId,
                                                      @Valid @RequestBody DikisTalebiRequest istek) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(dikisTalebiService.gonder(dukkanId(token), siparisId, istek));
    }

    // GET /api/siparisler/{siparisId}/dikis-talebi -> siparişin geçerli talebi; yoksa 204 (gövde yok).
    // Siparişi gören herkes görür: ürünü ilerletecek eleman dikişin bitip bitmediğini bilmeli. Ücret sadece patrona gelir.
    @GetMapping("/siparisler/{siparisId}/dikis-talebi")
    @PreAuthorize(SiparisController.SIPARIS_GOREBILIR)
    public ResponseEntity<DikisTalebiResponse> siparisinTalebi(@AuthenticationPrincipal Jwt token,
                                                               @PathVariable Long siparisId) {
        boolean patron = "PATRON".equals(token.getClaimAsString("rol"));
        return dikisTalebiService.siparisinTalebi(dukkanId(token), siparisId, patron)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    // DELETE /api/siparisler/{siparisId}/dikis-talebi -> kabul edilmemiş talebi geri çeker. 204.
    @DeleteMapping("/siparisler/{siparisId}/dikis-talebi")
    @PreAuthorize("hasRole('PATRON')")
    public ResponseEntity<Void> geriCek(@AuthenticationPrincipal Jwt token, @PathVariable Long siparisId) {
        dikisTalebiService.geriCek(dukkanId(token), siparisId);
        return ResponseEntity.noContent().build();
    }

    // GET /api/terzi/dikis-isleri -> terzinin alabileceği ve aldığı işler
    @GetMapping("/terzi/dikis-isleri")
    @PreAuthorize("hasRole('TERZI')")
    public ResponseEntity<List<DikisIsiResponse>> isler(@AuthenticationPrincipal Jwt token) {
        return ResponseEntity.ok(dikisTalebiService.terzininIsleri(terziId(token)));
    }

    // PUT /api/terzi/dikis-isleri/{id}/kabul -> işi alır, ücret sabitlenir. Gövde yok.
    @PutMapping("/terzi/dikis-isleri/{id}/kabul")
    @PreAuthorize("hasRole('TERZI')")
    public ResponseEntity<DikisIsiResponse> kabulEt(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        return ResponseEntity.ok(dikisTalebiService.kabulEt(terziId(token), id));
    }

    // PUT /api/terzi/dikis-isleri/{id}/tamamla -> dikiş bitti. Gövde yok.
    @PutMapping("/terzi/dikis-isleri/{id}/tamamla")
    @PreAuthorize("hasRole('TERZI')")
    public ResponseEntity<DikisIsiResponse> tamamla(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        return ResponseEntity.ok(dikisTalebiService.tamamla(terziId(token), id));
    }

    private static Long dukkanId(Jwt token) {
        return ((Number) token.getClaim("dukkanId")).longValue();
    }

    private static Long terziId(Jwt token) {
        return Long.valueOf(token.getSubject()); // Token'ın "sub" alanı çalışanın id'si
    }

}
