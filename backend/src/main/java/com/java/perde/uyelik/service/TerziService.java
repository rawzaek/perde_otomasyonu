package com.java.perde.uyelik.service;

import com.java.perde.uyelik.dto.request.DukkanaBaglanRequest;
import com.java.perde.uyelik.dto.response.DukkanaBaglanmaResponse;

/** Terzi iş mantığı arayüzü. */
public interface TerziService {

    // Terziyi, terzi koduyla belirtilen dükkana bağlar. Kod geçersizse ya da terzi zaten bağlıysa IsKuraliException fırlatır.
    DukkanaBaglanmaResponse dukkanaBaglan(Long terziId, DukkanaBaglanRequest istek);

}
