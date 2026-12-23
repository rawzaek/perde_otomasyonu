package com.java.perde.katalog.controller;

import com.java.perde.katalog.entity.Kumas;
import com.java.perde.katalog.service.KatalogGorseliService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Kumaş fotoğrafı uç noktaları; metotlar KatalogGorseliController'dan gelir. */
@RestController
@RequestMapping("/api/katalog/kumaslar/{kalemId}/gorsel")
public class KumasGorseliController extends KatalogGorseliController {

    public KumasGorseliController(KatalogGorseliService<Kumas> gorselService) {
        super(gorselService);
    }

}
