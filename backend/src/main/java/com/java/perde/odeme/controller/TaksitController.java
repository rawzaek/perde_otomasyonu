package com.java.perde.odeme.controller;

import com.java.perde.odeme.dto.request.TaksitPlaniRequest;
import com.java.perde.odeme.dto.request.TaksitSecenegiRequest;
import com.java.perde.odeme.dto.response.OdemeOzetiResponse;
import com.java.perde.odeme.dto.response.TaksitSecenegiResponse;
import com.java.perde.odeme.dto.response.TaksitTakipResponse;
import com.java.perde.odeme.service.TaksitService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Taksit seçenekleri, taksit planı ve taksit takibi uç noktaları. Dükkan bilgisi token'dan alınır. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TaksitController {

    private final TaksitService taksitService;

    // GET /api/taksit-secenekleri -> dükkanın seçenekleri (kullanımdan kalkanlar dahil, aktif=false)
    @GetMapping("/taksit-secenekleri")
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_TAKSIT_SECENEGI_UYGULAMA')")
    public ResponseEntity<List<TaksitSecenegiResponse>> secenekler(@AuthenticationPrincipal Jwt token) {
        return ResponseEntity.ok(taksitService.secenekleriListele(dukkanId(token)));
    }

    // POST /api/taksit-secenekleri -> yeni seçenek. Seçenekleri sadece patron tanımlar.
    @PostMapping("/taksit-secenekleri")
    @PreAuthorize("hasRole('PATRON')")
    public ResponseEntity<TaksitSecenegiResponse> secenekEkle(@AuthenticationPrincipal Jwt token,
                                                              @Valid @RequestBody TaksitSecenegiRequest istek) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taksitService.secenekEkle(dukkanId(token), istek));
    }

    // PUT /api/taksit-secenekleri/{id} -> seçeneği günceller ya da kullanımdan kaldırır (aktif=false)
    @PutMapping("/taksit-secenekleri/{id}")
    @PreAuthorize("hasRole('PATRON')")
    public ResponseEntity<TaksitSecenegiResponse> secenekGuncelle(@AuthenticationPrincipal Jwt token, @PathVariable Long id,
                                                                  @Valid @RequestBody TaksitSecenegiRequest istek) {
        return ResponseEntity.ok(taksitService.secenekGuncelle(dukkanId(token), id, istek));
    }

    // POST /api/siparisler/{siparisId}/taksit-plani -> kalan tutarı taksitlendirir. 201 ve güncel ödeme özeti.
    @PostMapping("/siparisler/{siparisId}/taksit-plani")
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_TAKSIT_SECENEGI_UYGULAMA')")
    public ResponseEntity<OdemeOzetiResponse> planOlustur(@AuthenticationPrincipal Jwt token, @PathVariable Long siparisId,
                                                          @Valid @RequestBody TaksitPlaniRequest istek) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taksitService.planOlustur(dukkanId(token), siparisId, istek));
    }

    // DELETE /api/siparisler/{siparisId}/taksit-plani -> hiç taksit ödenmediyse planı kaldırır. 200 ve güncel özet.
    @DeleteMapping("/siparisler/{siparisId}/taksit-plani")
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_TAKSIT_SECENEGI_UYGULAMA')")
    public ResponseEntity<OdemeOzetiResponse> planSil(@AuthenticationPrincipal Jwt token, @PathVariable Long siparisId) {
        return ResponseEntity.ok(taksitService.planSil(dukkanId(token), siparisId));
    }

    // GET /api/taksitler -> dükkanın ödenmemiş taksitleri, vadesi en yakın olan üstte.
    // Taksitler çoğunlukla teslimden sonra ödenir; eleman teslim edilmiş siparişi açamadığı için tahsilatı buradan yapar.
    @GetMapping("/taksitler")
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_TAKSIT_TAHSILATI')")
    public ResponseEntity<List<TaksitTakipResponse>> odenmemisTaksitler(@AuthenticationPrincipal Jwt token) {
        return ResponseEntity.ok(taksitService.odenmemisTaksitler(dukkanId(token)));
    }

    private static Long dukkanId(Jwt token) {
        return ((Number) token.getClaim("dukkanId")).longValue();
    }

}
