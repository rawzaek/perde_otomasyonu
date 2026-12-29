package com.java.perde.uyelik.olusturucu;

import com.java.perde.uyelik.dto.request.TerziKayitRequest;
import com.java.perde.uyelik.entity.Terzi;
import com.java.perde.uyelik.repository.CalisanRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Terzi oluşturur: terzi bağımsızdır, dükkanı ve davet kodu yoktur; ortak alanlar yeterlidir. */
@Component
public class TerziOlusturucu extends CalisanOlusturucu<TerziKayitRequest, Terzi> {

    public TerziOlusturucu(CalisanRepository calisanRepository, PasswordEncoder passwordEncoder) {
        super(calisanRepository, passwordEncoder);
    }

    @Override
    protected Terzi calisanOlustur(TerziKayitRequest istek) {
        return new Terzi();
    }

}
