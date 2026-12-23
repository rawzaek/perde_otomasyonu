package com.java.perde.katalog.controller;

import com.java.perde.katalog.dto.response.GorselIcerigi;
import com.java.perde.katalog.enums.GorselBoyutu;
import com.java.perde.katalog.service.KatalogGorseliService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Katalog fotoğraflarının ortak uç noktaları; adresi alt sınıflar verir. Yükleme ve silme yalnız patrona açık;
 * dükkan bilgisi token'dan alınır.
 */
@RequiredArgsConstructor
public abstract class KatalogGorseliController {

    private final KatalogGorseliService<?> gorselService;

    // PUT .../gorsel -> fotoğrafı ekler ya da değiştirir. Dosyalar multipart/form-data ile gelir. Başarılıysa 204 döner.
    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PATRON')")
    public ResponseEntity<Void> kaydet(@AuthenticationPrincipal Jwt token,
                                       @PathVariable Long kalemId,
                                       @RequestPart MultipartFile buyuk,
                                       @RequestPart MultipartFile kucuk) throws IOException {
        gorselService.kaydet(dukkanId(token), kalemId, buyuk.getBytes(), kucuk.getBytes());
        return ResponseEntity.noContent().build();
    }

    // GET .../gorsel?boyut=KUCUK -> fotoğrafın kendisi. Sipariş formunda kumaş ya da model seçen eleman da görür
    // (kural KatalogSecimController ile aynıdır).
    @GetMapping
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_SIPARIS_OLUSTURMA') or hasAuthority('YETKI_OLCU_GIRME_DUZENLEME')")
    public ResponseEntity<byte[]> getir(@AuthenticationPrincipal Jwt token,
                                        @PathVariable Long kalemId,
                                        @RequestParam(defaultValue = "KUCUK") GorselBoyutu boyut) {
        GorselIcerigi gorsel = gorselService.getir(dukkanId(token), kalemId, boyut);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(gorsel.icerikTuru())).body(gorsel.veri());
    }

    // DELETE .../gorsel -> fotoğrafı siler; kalem kalır. 204 döner.
    @DeleteMapping
    @PreAuthorize("hasRole('PATRON')")
    public ResponseEntity<Void> sil(@AuthenticationPrincipal Jwt token, @PathVariable Long kalemId) {
        gorselService.sil(dukkanId(token), kalemId);
        return ResponseEntity.noContent().build();
    }

    private static Long dukkanId(Jwt token) {
        return ((Number) token.getClaim("dukkanId")).longValue();
    }

}
