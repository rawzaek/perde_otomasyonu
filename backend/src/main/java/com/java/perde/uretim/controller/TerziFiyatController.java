package com.java.perde.uretim.controller;

import com.java.perde.uretim.dto.request.TerziFiyatKalemiRequest;
import com.java.perde.uretim.dto.response.DukkanTerzisiResponse;
import com.java.perde.uretim.dto.response.TerziFiyatKalemiResponse;
import com.java.perde.uretim.dto.response.TerziFiyatListesiResponse;
import com.java.perde.uretim.service.TerziFiyatService;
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

import java.util.List;

/** Terzi fiyat listesi uç noktaları. Terzinin ve dükkanın kimliği token'dan alınır. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TerziFiyatController {

    private final TerziFiyatService terziFiyatService;

    // GET /api/terzi/fiyat-listeleri -> ilk sırada ana liste (dukkanId boş), sonra bağlı olunan dükkanlarınki
    @GetMapping("/terzi/fiyat-listeleri")
    @PreAuthorize("hasRole('TERZI')")
    public ResponseEntity<List<TerziFiyatListesiResponse>> listelerim(@AuthenticationPrincipal Jwt token) {
        return ResponseEntity.ok(terziFiyatService.listelerim(terziId(token)));
    }

    // POST /api/terzi/fiyat-kalemleri?dukkanId=3 -> dükkanın listesine iş ekler; dukkanId verilmezse ana listeye
    @PostMapping("/terzi/fiyat-kalemleri")
    @PreAuthorize("hasRole('TERZI')")
    public ResponseEntity<TerziFiyatKalemiResponse> kalemEkle(@AuthenticationPrincipal Jwt token,
                                                              @RequestParam(required = false) Long dukkanId,
                                                              @Valid @RequestBody TerziFiyatKalemiRequest istek) {
        return ResponseEntity.status(HttpStatus.CREATED).body(terziFiyatService.kalemEkle(terziId(token), dukkanId, istek));
    }

    // PUT /api/terzi/fiyat-kalemleri/{id} -> işi günceller (hangi listedeyse sadece orada)
    @PutMapping("/terzi/fiyat-kalemleri/{id}")
    @PreAuthorize("hasRole('TERZI')")
    public ResponseEntity<TerziFiyatKalemiResponse> kalemGuncelle(@AuthenticationPrincipal Jwt token, @PathVariable Long id,
                                                                  @Valid @RequestBody TerziFiyatKalemiRequest istek) {
        return ResponseEntity.ok(terziFiyatService.kalemGuncelle(terziId(token), id, istek));
    }

    // DELETE /api/terzi/fiyat-kalemleri/{id} -> işi siler. 204: başarılı, gövde yok.
    @DeleteMapping("/terzi/fiyat-kalemleri/{id}")
    @PreAuthorize("hasRole('TERZI')")
    public ResponseEntity<Void> kalemSil(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        terziFiyatService.kalemSil(terziId(token), id);
        return ResponseEntity.noContent().build();
    }

    // POST /api/terzi/dukkanlar/{dukkanId}/fiyat-listesi/kopyala -> ana listedeki eksik işleri dükkana ekler. Gövde yok.
    @PostMapping("/terzi/dukkanlar/{dukkanId}/fiyat-listesi/kopyala")
    @PreAuthorize("hasRole('TERZI')")
    public ResponseEntity<TerziFiyatListesiResponse> kopyala(@AuthenticationPrincipal Jwt token, @PathVariable Long dukkanId) {
        return ResponseEntity.ok(terziFiyatService.anaListedenKopyala(terziId(token), dukkanId));
    }

    // GET /api/dukkan/terziler -> patronun dükkanına bağlı terziler ve bu dükkana özel fiyatları (sadece görme)
    @GetMapping("/dukkan/terziler")
    @PreAuthorize("hasRole('PATRON')")
    public ResponseEntity<List<DukkanTerzisiResponse>> dukkaninTerzileri(@AuthenticationPrincipal Jwt token) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        return ResponseEntity.ok(terziFiyatService.dukkaninTerzileri(dukkanId));
    }

    private static Long terziId(Jwt token) {
        return Long.valueOf(token.getSubject()); // Token'ın "sub" alanı çalışanın id'si
    }

}
