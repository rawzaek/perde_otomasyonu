package com.java.perde.katalog.controller;

import com.java.perde.katalog.entity.StorJaluziModeli;
import com.java.perde.katalog.service.KatalogGorseliService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Stor/jaluzi fotoğrafı uç noktaları; metotlar KatalogGorseliController'dan gelir. */
@RestController
@RequestMapping("/api/katalog/stor-jaluzi-modelleri/{kalemId}/gorsel")
public class StorJaluziGorseliController extends KatalogGorseliController {

    public StorJaluziGorseliController(KatalogGorseliService<StorJaluziModeli> gorselService) {
        super(gorselService);
    }

}
