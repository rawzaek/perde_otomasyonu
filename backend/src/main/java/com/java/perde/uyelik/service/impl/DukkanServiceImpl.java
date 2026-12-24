package com.java.perde.uyelik.service.impl;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.uyelik.dto.request.DukkanAyarlariRequest;
import com.java.perde.uyelik.dto.response.DukkanAyarlariResponse;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.repository.DukkanRepository;
import com.java.perde.uyelik.service.DukkanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigInteger;
import java.util.Locale;

/** Dükkan ayarları iş mantığı. */
@Service
@RequiredArgsConstructor
public class DukkanServiceImpl implements DukkanService {

    private final DukkanRepository dukkanRepository;

    @Override
    @Transactional(readOnly = true)
    public DukkanAyarlariResponse ayarlariGetir(Long dukkanId) {
        return cevabaCevir(dukkanBul(dukkanId));
    }

    @Override
    @Transactional
    public DukkanAyarlariResponse ayarlariGuncelle(Long dukkanId, DukkanAyarlariRequest istek) {
        Dukkan dukkan = dukkanBul(dukkanId);
        dukkan.setAd(istek.ad().trim());
        dukkan.setTelefon(bosuNullYap(istek.telefon()));
        dukkan.setAdres(bosuNullYap(istek.adres()));
        dukkan.setKaporaOrani(istek.kaporaOrani());
        dukkan.setIban(ibanDuzenle(istek.iban()));
        dukkan.setIbanSahibi(bosuNullYap(istek.ibanSahibi()));
        // save çağrılmaz: işlem içinde yüklenen kayıt değişince Hibernate işlem sonunda kendisi günceller
        return cevabaCevir(dukkan);
    }

    private Dukkan dukkanBul(Long dukkanId) {
        return dukkanRepository.findById(dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Dükkan bulunamadı"));
    }

    // Boşlukları siler, biçimi ve kontrol rakamlarını denetler: tek rakamı yanlış yazılan IBAN kaydedilmez.
    private static String ibanDuzenle(String deger) {
        if (deger == null || deger.isBlank()) {
            return null;
        }
        String iban = deger.replaceAll("\\s", "").toUpperCase(Locale.ROOT);
        if (!iban.matches("TR[0-9]{24}")) {
            throw new IsKuraliException("IBAN, TR ile başlamalı ve ardından 24 rakam gelmeli");
        }
        // IBAN standardı (mod 97): ilk 4 karakter sona alınır, T=29 ve R=27 yazılır, 97'ye bölümünden kalan 1 olmalı
        String sayi = iban.substring(4) + "2927" + iban.substring(2, 4);
        if (new BigInteger(sayi).mod(BigInteger.valueOf(97)).intValue() != 1) {
            throw new IsKuraliException("IBAN hatalı, rakamları kontrol edin");
        }
        return iban;
    }

    private static String bosuNullYap(String deger) {
        return deger == null || deger.isBlank() ? null : deger.trim();
    }

    private static DukkanAyarlariResponse cevabaCevir(Dukkan dukkan) {
        return new DukkanAyarlariResponse(
                dukkan.getId(),
                dukkan.getAd(),
                dukkan.getTelefon(),
                dukkan.getAdres(),
                dukkan.getKaporaOrani(),
                dukkan.getIban(),
                dukkan.getIbanSahibi()
        );
    }

}
