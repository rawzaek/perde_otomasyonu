package com.java.perde.uyelik.mapper;

import com.java.perde.uyelik.dto.response.DavetKoduResponse;
import com.java.perde.uyelik.entity.DavetKodu;
import org.springframework.stereotype.Component;

import java.util.Set;

/** DavetKodu entity'sini cevaba çevirir. */
@Component
public class DavetKoduMapper {

    public DavetKoduResponse cevabaCevir(DavetKodu davetKodu) {
        return new DavetKoduResponse(
                davetKodu.getKod(),
                davetKodu.getTur(),
                Set.copyOf(davetKodu.getYetkiler()),
                davetKodu.getGecerlilikBitisi()
        );
    }

}
