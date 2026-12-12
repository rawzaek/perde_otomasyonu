package com.java.perde.uyelik.controller;

import com.java.perde.uyelik.dto.request.DukkanOlusturRequest;
import com.java.perde.uyelik.dto.request.KatilRequest;
import com.java.perde.uyelik.dto.request.TerziKayitRequest;
import com.java.perde.uyelik.dto.response.ElemanResponse;
import com.java.perde.uyelik.dto.response.PatronResponse;
import com.java.perde.uyelik.dto.response.TerziResponse;
import com.java.perde.uyelik.service.KayitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Kayıt uç noktaları: isteği alır, servise iletir, cevabı döner. */
@RestController // Metotların döndürdüğü nesneler JSON olarak cevaba yazılır
@RequestMapping("/api/kayit") // Bu sınıftaki adresler /api/kayit ile başlar
@RequiredArgsConstructor
public class KayitController {

    private final KayitService kayitService;

    // POST /api/kayit/dukkan -> "Dükkan oluştur". Başarılıysa 201 döner.
    // @RequestBody: gelen JSON'u nesneye çevirir. @Valid: DTO'daki kuralları çalıştırır.
    @PostMapping("/dukkan")
    public ResponseEntity<PatronResponse> dukkanOlustur(@Valid @RequestBody DukkanOlusturRequest istek) {
        PatronResponse cevap = kayitService.dukkanOlustur(istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

    // POST /api/kayit/katil -> "Kod gir": davet koduyla eleman olarak katılır.
    @PostMapping("/katil")
    public ResponseEntity<ElemanResponse> katil(@Valid @RequestBody KatilRequest istek) {
        ElemanResponse cevap = kayitService.elemanKatil(istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

    // POST /api/kayit/terzi -> "Terzi olarak kaydol": kodsuz, bağımsız hesap.
    @PostMapping("/terzi")
    public ResponseEntity<TerziResponse> terziKayit(@Valid @RequestBody TerziKayitRequest istek) {
        TerziResponse cevap = kayitService.terziKayit(istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

}
