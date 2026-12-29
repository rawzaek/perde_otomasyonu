package com.java.perde.uyelik.mapper;

import com.java.perde.uyelik.dto.request.KatilRequest;
import com.java.perde.uyelik.dto.response.ElemanResponse;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Eleman;
import com.java.perde.uyelik.enums.Yetki;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/** Eleman için DTO ile entity arasında dönüşüm yapar; kaydetme ve şifreleme servisin işidir. */
@Component
public class ElemanMapper {

    // Yetkiler davet kodundan kopyalanır; koddaki liste sonradan değişse de eleman etkilenmez.
    public Eleman elemanOlustur(KatilRequest istek, Dukkan dukkan, String sifreHash, Set<Yetki> yetkiler) {
        Eleman eleman = new Eleman();
        eleman.setAd(istek.ad());
        eleman.setSoyad(istek.soyad());
        eleman.setTelefon(istek.telefon());
        eleman.setEposta(istek.eposta());
        eleman.setSifreHash(sifreHash);
        eleman.setDukkan(dukkan);
        eleman.setYetkiler(new HashSet<>(yetkiler));
        return eleman;
    }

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
