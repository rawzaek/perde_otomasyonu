package com.java.perde.uyelik.service;

import com.java.perde.uyelik.dto.request.DavetKoduOlusturRequest;
import com.java.perde.uyelik.dto.response.DavetKoduResponse;

/** Davet kodu iş mantığı arayüzü. */
public interface DavetKoduService {

    // Verilen dükkan için davet kodu üretir. Terzi koduna yetki verilirse IsKuraliException fırlatır.
    DavetKoduResponse olustur(Long dukkanId, DavetKoduOlusturRequest istek);

}
