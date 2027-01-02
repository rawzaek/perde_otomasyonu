package com.java.perde.uyelik.mapper;

import com.java.perde.uyelik.dto.response.ElemanResponse;
import com.java.perde.uyelik.entity.Eleman;
import org.springframework.stereotype.Component;

import java.util.Set;

/** Elemanı cevaba çevirir; oluşturmak ve kaydetmek ElemanOlusturucu'nun işidir. */
@Component
public class ElemanMapper {

    // Dükkan ve yetkiler LAZY olduğu için servisin @Transactional metodu içinden çağrılmalıdır.
    public ElemanResponse cevabaCevir(Eleman eleman) {
        return new ElemanResponse(
                eleman.getId(),
                eleman.getAd(),
                eleman.getSoyad(),
                eleman.getTelefon(),
                eleman.getEposta(),
                eleman.getDukkan().getId(),
                eleman.getDukkan().getAd(),
                Set.copyOf(eleman.getYetkiler()),
                eleman.isAktif()
        );
    }

}
