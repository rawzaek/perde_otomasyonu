package com.java.perde.katalog.mapper;

import com.java.perde.katalog.dto.request.TedarikciRequest;
import com.java.perde.katalog.dto.response.TedarikciResponse;
import com.java.perde.katalog.entity.Tedarikci;
import com.java.perde.uyelik.entity.Dukkan;
import org.springframework.stereotype.Component;

/** Tedarikçi için DTO ile entity arasında dönüşüm yapar; kaydetme servisin işidir. */
@Component
public class TedarikciMapper {

    public Tedarikci olustur(TedarikciRequest istek, Dukkan dukkan) {
        Tedarikci tedarikci = new Tedarikci();
        tedarikci.setDukkan(dukkan);
        tedarikci.setAd(istek.ad().trim());
        tedarikci.setTelefon(istek.telefon().trim());
        return tedarikci;
    }

    public TedarikciResponse cevabaCevir(Tedarikci tedarikci) {
        return new TedarikciResponse(tedarikci.getId(), tedarikci.getAd(), tedarikci.getTelefon());
    }

}
