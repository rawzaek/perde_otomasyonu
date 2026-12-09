package com.java.perde.uyelik.controller;

import com.java.perde.uyelik.dto.request.GirisRequest;
import com.java.perde.uyelik.dto.response.GirisResponse;
import com.java.perde.uyelik.service.GirisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Giriş uç noktası: isteği alır, servise iletir, token'ı döner. */
@RestController
@RequestMapping("/api/giris")
@RequiredArgsConstructor
public class GirisController {

    private final GirisService girisService;

    // POST /api/giris -> başarılıysa 200 ve token, yanlış bilgide 401
    @PostMapping
    public GirisResponse girisYap(@Valid @RequestBody GirisRequest istek) {
        return girisService.girisYap(istek);
    }

}
