package com.java.perde.finans.controller;

import com.java.perde.finans.dto.request.GiderRequest;
import com.java.perde.finans.dto.request.MaasOdemesiRequest;
import com.java.perde.finans.dto.request.MaasRequest;
import com.java.perde.finans.dto.response.FinansRaporuResponse;
import com.java.perde.finans.dto.response.GiderResponse;
import com.java.perde.finans.dto.response.MaasDurumuResponse;
import com.java.perde.finans.service.FinansService;
import com.java.perde.ortak.zaman.Tarih;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.List;

/** Gider, maaş ve finans raporu uç noktaları. Hepsi sadece patrona açık; dükkan bilgisi token'dan alınır. */
@RestController
@RequestMapping("/api/finans")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATRON')")
public class FinansController {

    private final FinansService finansService;

    // GET /api/finans/giderler?ay=2026-12 -> o ayın giderleri. ay verilmezse içinde bulunulan ay.
    @GetMapping("/giderler")
    public ResponseEntity<List<GiderResponse>> giderler(@AuthenticationPrincipal Jwt token,
                                                        @RequestParam(required = false) YearMonth ay) {
        return ResponseEntity.ok(finansService.giderleriListele(dukkanId(token), ayYoksaBuAy(ay)));
    }

    // POST /api/finans/giderler -> gider ekler
    @PostMapping("/giderler")
    public ResponseEntity<GiderResponse> giderEkle(@AuthenticationPrincipal Jwt token,
                                                   @Valid @RequestBody GiderRequest istek) {
        return ResponseEntity.status(HttpStatus.CREATED).body(finansService.giderEkle(dukkanId(token), istek));
    }

    // PUT /api/finans/giderler/{id} -> gideri günceller
    @PutMapping("/giderler/{id}")
    public ResponseEntity<GiderResponse> giderGuncelle(@AuthenticationPrincipal Jwt token, @PathVariable Long id,
                                                       @Valid @RequestBody GiderRequest istek) {
        return ResponseEntity.ok(finansService.giderGuncelle(dukkanId(token), id, istek));
    }

    // DELETE /api/finans/giderler/{id} -> gideri siler. 204: başarılı, gövde yok.
    @DeleteMapping("/giderler/{id}")
    public ResponseEntity<Void> giderSil(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        finansService.giderSil(dukkanId(token), id);
        return ResponseEntity.noContent().build();
    }

    // GET /api/finans/maaslar?ay=2026-12 -> elemanların o aydaki maaşı, ödenen ve kalan
    @GetMapping("/maaslar")
    public ResponseEntity<List<MaasDurumuResponse>> maaslar(@AuthenticationPrincipal Jwt token,
                                                            @RequestParam(required = false) YearMonth ay) {
        return ResponseEntity.ok(finansService.maaslariListele(dukkanId(token), ayYoksaBuAy(ay)));
    }

    // PUT /api/finans/maaslar/{elemanId} -> maaşı belirler (verilen aydan itibaren geçerli)
    @PutMapping("/maaslar/{elemanId}")
    public ResponseEntity<Void> maasBelirle(@AuthenticationPrincipal Jwt token, @PathVariable Long elemanId,
                                            @Valid @RequestBody MaasRequest istek) {
        finansService.maasBelirle(dukkanId(token), elemanId, istek);
        return ResponseEntity.noContent().build();
    }

    // POST /api/finans/maaslar/{elemanId}/odemeler -> maaş ya da avans öder
    @PostMapping("/maaslar/{elemanId}/odemeler")
    public ResponseEntity<Void> maasOde(@AuthenticationPrincipal Jwt token, @PathVariable Long elemanId,
                                        @Valid @RequestBody MaasOdemesiRequest istek) {
        finansService.maasOde(dukkanId(token), elemanId, istek);
        return ResponseEntity.noContent().build();
    }

    // DELETE /api/finans/maas-odemeleri/{id} -> yanlış girilen ödemeyi siler
    @DeleteMapping("/maas-odemeleri/{id}")
    public ResponseEntity<Void> maasOdemesiSil(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        finansService.maasOdemesiSil(dukkanId(token), id);
        return ResponseEntity.noContent().build();
    }

    // GET /api/finans/rapor?ay=2026-12 -> ayın tahsilat, gider, maaş ve net tutarı + son 6 ay
    @GetMapping("/rapor")
    public ResponseEntity<FinansRaporuResponse> rapor(@AuthenticationPrincipal Jwt token,
                                                      @RequestParam(required = false) YearMonth ay) {
        return ResponseEntity.ok(finansService.aylikRapor(dukkanId(token), ayYoksaBuAy(ay)));
    }

    private static YearMonth ayYoksaBuAy(YearMonth ay) {
        return ay == null ? Tarih.buAy() : ay;
    }

    private static Long dukkanId(Jwt token) {
        return ((Number) token.getClaim("dukkanId")).longValue();
    }

}
