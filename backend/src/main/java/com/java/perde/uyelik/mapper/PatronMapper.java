package com.java.perde.uyelik.mapper;

import com.java.perde.uyelik.dto.request.DukkanOlusturRequest;
import com.java.perde.uyelik.dto.response.PatronResponse;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Patron;
import org.springframework.stereotype.Component;

/**
 * DTO ile entity arasında dönüşüm yapar; patronu oluşturmak ve kaydetmek PatronOlusturucu'nun işidir.
 */
@Component // Spring bu sınıftan bir nesne üretir, ihtiyaç duyan sınıfa verir
public class PatronMapper {

    public Dukkan dukkanOlustur(DukkanOlusturRequest istek) {
        Dukkan dukkan = new Dukkan();
        dukkan.setAd(istek.dukkanAd());
        return dukkan;
    }

    // Dükkan LAZY olduğu için servisin @Transactional metodu içinden çağrılmalıdır.
    public PatronResponse cevabaCevir(Patron patron) {
        return new PatronResponse(
                patron.getId(),
                patron.getAd(),
                patron.getSoyad(),
                patron.getTelefon(),
                patron.getEposta(),
                patron.getDukkan().getId(),
                patron.getDukkan().getAd()
        );
    }

}
