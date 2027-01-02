package com.java.perde.uyelik.mapper;

import com.java.perde.uyelik.dto.response.TerziResponse;
import com.java.perde.uyelik.entity.Terzi;
import org.springframework.stereotype.Component;

/** Terziyi cevaba çevirir; oluşturmak ve kaydetmek TerziOlusturucu'nun işidir. */
@Component
public class TerziMapper {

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
