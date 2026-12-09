package com.java.perde.uyelik.service;

import com.java.perde.uyelik.dto.request.MusteriKaydiRequest;
import com.java.perde.uyelik.dto.response.MusteriResponse;

/** Müşteri iş mantığı arayüzü. */
public interface MusteriService {

    // Müşteriyi ve adreslerini verilen dükkana kaydeder.
    MusteriResponse olustur(Long dukkanId, MusteriKaydiRequest istek);

}
