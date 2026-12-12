package com.java.perde.uyelik.service;

import com.java.perde.uyelik.dto.response.BenResponse;
import com.java.perde.uyelik.entity.Calisan;

/** Çalışan işlemleri arayüzü. */
public interface CalisanService {

    // Giriş yapan çalışanın bilgileri (GET /api/ben). Rol, çalışanın sınıfından belirlenir.
    BenResponse benimBilgilerim(Long calisanId);

    // --- Modüller arası kullanım: başka modüllerin servisleri (ör. sipariş) çağırır, entity döner.
    // Çağıran tarafın @Transactional işlemi içinde kullanılmalıdır (LAZY alanlar ancak orada okunur).
    // Çalışan yoksa "bulunamadı" (404).
    Calisan calisanGetir(Long calisanId);

}
