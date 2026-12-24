package com.java.perde.katalog.controller;

import com.java.perde.katalog.entity.KornisModeli;
import com.java.perde.katalog.service.KatalogGorseliService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Korniş fotoğrafı uç noktaları; metotlar KatalogGorseliController'dan gelir. */
@RestController
@RequestMapping("/api/katalog/kornis-modelleri/{kalemId}/gorsel")
public class KornisGorseliController extends KatalogGorseliController {

    public KornisGorseliController(KatalogGorseliService<KornisModeli> gorselService) {
        super(gorselService);
    }

}
