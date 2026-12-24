package com.java.perde.uyelik.controller;

import com.java.perde.uyelik.dto.request.AdresRequest;
import com.java.perde.uyelik.dto.request.MusteriGuncelleRequest;
import com.java.perde.uyelik.dto.request.MusteriKaydiRequest;
import com.java.perde.uyelik.dto.response.MusteriResponse;
import com.java.perde.uyelik.service.MusteriService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Müşteri uç noktaları. Dükkan bilgisi istekten değil, giriş yapanın token'ından alınır. */
@RestController
@RequestMapping("/api/musteri")
@RequiredArgsConstructor
public class MusteriController {

    private final MusteriService musteriService;

    // GET /api/musteri?ad=ayşe&meslek=öğretmen -> dükkanın müşterileri, adresleriyle (sipariş açarken seçmek için).
    // ad: ad ya da soyad içinde arar, meslek: meslek içinde; ikisi de isteğe bağlı.
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_SIPARIS_OLUSTURMA')")
    @GetMapping
    public ResponseEntity<List<MusteriResponse>> listele(@AuthenticationPrincipal Jwt token,
                                                        @RequestParam(required = false) String ad,
                                                        @RequestParam(required = false) String meslek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(musteriService.listele(dukkanId, ad, meslek));
    }

    // GET /api/musteri/{id} -> tek müşteri, adresleriyle. Başka dükkanınsa 404.
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_SIPARIS_OLUSTURMA')")
    @GetMapping("/{id}")
    public ResponseEntity<MusteriResponse> detay(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(musteriService.detay(dukkanId, id));
    }

    // POST /api/musteri -> müşteri ve adres(ler)ini kaydeder. Başarılıysa 201 döner.
    // Patron ya da SIPARIS_OLUSTURMA yetkisi olan eleman yapabilir; terzi yapamaz (403).
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_SIPARIS_OLUSTURMA')")
    @PostMapping
    public ResponseEntity<MusteriResponse> olustur(@AuthenticationPrincipal Jwt token,
                                                    @Valid @RequestBody MusteriKaydiRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        MusteriResponse cevap = musteriService.olustur(dukkanId, istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

    // PUT /api/musteri/{id} -> ad, soyad, telefon ve mesleği günceller. Başka dükkanınsa 404. Yetki kayıtla aynı.
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_SIPARIS_OLUSTURMA')")
    @PutMapping("/{id}")
    public ResponseEntity<MusteriResponse> guncelle(@AuthenticationPrincipal Jwt token, @PathVariable Long id,
                                                    @Valid @RequestBody MusteriGuncelleRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(musteriService.guncelle(dukkanId, id, istek));
    }

    // POST /api/musteri/{id}/adresler -> müşteriye yeni adres ekler. 201 ve müşterinin güncel hali.
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_SIPARIS_OLUSTURMA')")
    @PostMapping("/{id}/adresler")
    public ResponseEntity<MusteriResponse> adresEkle(@AuthenticationPrincipal Jwt token, @PathVariable Long id,
                                                     @Valid @RequestBody AdresRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.status(HttpStatus.CREATED).body(musteriService.adresEkle(dukkanId, id, istek));
    }

}
