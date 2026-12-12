package com.java.perde.uyelik.service;

import com.java.perde.uyelik.dto.request.DukkanOlusturRequest;
import com.java.perde.uyelik.dto.request.KatilRequest;
import com.java.perde.uyelik.dto.request.TerziKayitRequest;
import com.java.perde.uyelik.dto.response.ElemanResponse;
import com.java.perde.uyelik.dto.response.PatronResponse;
import com.java.perde.uyelik.dto.response.TerziResponse;

/** Kayıt işlemlerinin iş mantığı arayüzü. */
public interface KayitService {

    // Yeni dükkan ve ilk patronunu oluşturur. E-posta kayıtlıysa IsKuraliException fırlatır.
    PatronResponse dukkanOlustur(DukkanOlusturRequest istek);

    // Davet koduyla eleman oluşturur; kod geçersiz, süresi dolmuş, kullanılmış ya da e-posta kayıtlıysa IsKuraliException fırlatır.
    ElemanResponse elemanKatil(KatilRequest istek);

    // Kodsuz, bağımsız terzi hesabı oluşturur. E-posta kayıtlıysa IsKuraliException fırlatır.
    TerziResponse terziKayit(TerziKayitRequest istek);

}
