package com.java.perde.katalog.service;

import com.java.perde.katalog.dto.response.KatalogSecimResponse;

/** Sipariş formu için fiyatsız katalog listesi. */
public interface KatalogSecimService {

    // Dükkanın ürün türleri, kumaşları, stor/jaluzi ve korniş modelleri; fiyat ve tedarikçi olmadan.
    KatalogSecimResponse secimListesi(Long dukkanId);

}
