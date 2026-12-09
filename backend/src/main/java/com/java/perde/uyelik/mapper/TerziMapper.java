package com.java.perde.uyelik.mapper;

import com.java.perde.uyelik.dto.request.TerziKayitRequest;
import com.java.perde.uyelik.dto.response.TerziResponse;
import com.java.perde.uyelik.entity.Terzi;
import org.springframework.stereotype.Component;

/** Terzi için DTO ile entity arasında dönüşüm yapar; kaydetme ve şifreleme servisin işidir. */
@Component
public class TerziMapper {

    public Terzi terziOlustur(TerziKayitRequest istek, String sifreHash) {
        Terzi terzi = new Terzi();
        terzi.setAd(istek.ad());
        terzi.setSoyad(istek.soyad());
        terzi.setTelefon(istek.telefon());
        terzi.setEposta(istek.eposta());
        terzi.setSifreHash(sifreHash);
        return terzi;
    }

    public TerziResponse cevabaCevir(Terzi terzi) {
        return new TerziResponse(
                terzi.getId(),
                terzi.getAd(),
                terzi.getSoyad(),
                terzi.getTelefon(),
                terzi.getEposta()
        );
    }

}
