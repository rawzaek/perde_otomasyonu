package com.java.perde.uyelik.service.impl;

import com.java.perde.uyelik.dto.request.DukkanOlusturRequest;
import com.java.perde.uyelik.dto.request.KatilRequest;
import com.java.perde.uyelik.dto.request.TerziKayitRequest;
import com.java.perde.uyelik.dto.response.ElemanResponse;
import com.java.perde.uyelik.dto.response.PatronResponse;
import com.java.perde.uyelik.dto.response.TerziResponse;
import com.java.perde.uyelik.mapper.ElemanMapper;
import com.java.perde.uyelik.mapper.PatronMapper;
import com.java.perde.uyelik.mapper.TerziMapper;
import com.java.perde.uyelik.olusturucu.ElemanOlusturucu;
import com.java.perde.uyelik.olusturucu.PatronOlusturucu;
import com.java.perde.uyelik.olusturucu.TerziOlusturucu;
import com.java.perde.uyelik.service.KayitService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Kayıt işlemleri: dükkan oluşturma, davet koduyla katılma, terzi kaydı.
 * Nesneyi role ait oluşturucu kurar ve kaydeder (Factory Method deseni); servis işlemi başlatır ve cevabı hazırlar.
 */
@Service
@RequiredArgsConstructor // Lombok: final alanlar için constructor üretir; Spring bağımlılıkları buradan verir
public class KayitServiceImpl implements KayitService {

    private final PatronOlusturucu patronOlusturucu;
    private final ElemanOlusturucu elemanOlusturucu;
    private final TerziOlusturucu terziOlusturucu;
    private final PatronMapper patronMapper;
    private final ElemanMapper elemanMapper;
    private final TerziMapper terziMapper;

    @Override
    @Transactional // Metot tek bir veritabanı işlemidir: hata olursa yapılan tüm kayıtlar geri alınır
    public PatronResponse dukkanOlustur(DukkanOlusturRequest istek) {
        return patronMapper.cevabaCevir(patronOlusturucu.kaydet(istek));
    }

    @Override
    @Transactional
    public ElemanResponse elemanKatil(KatilRequest istek) {
        return elemanMapper.cevabaCevir(elemanOlusturucu.kaydet(istek));
    }

    @Override
    @Transactional
    public TerziResponse terziKayit(TerziKayitRequest istek) {
        return terziMapper.cevabaCevir(terziOlusturucu.kaydet(istek));
    }

}
