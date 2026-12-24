package com.java.perde.odeme.mapper;

import com.java.perde.odeme.dto.response.OdemeResponse;
import com.java.perde.odeme.dto.response.TaksitPlaniResponse;
import com.java.perde.odeme.dto.response.TaksitResponse;
import com.java.perde.odeme.dto.response.TaksitSecenegiResponse;
import com.java.perde.odeme.dto.response.TaksitTakipResponse;
import com.java.perde.odeme.dto.response.TeyitBekleyenResponse;
import com.java.perde.odeme.entity.Odeme;
import com.java.perde.odeme.entity.Taksit;
import com.java.perde.odeme.entity.TaksitPlani;
import com.java.perde.odeme.entity.TaksitSecenegi;
import com.java.perde.odeme.enums.TaksitDurumu;
import com.java.perde.ortak.zaman.Tarih;
import com.java.perde.uyelik.entity.Kullanici;
import com.java.perde.uyelik.entity.Musteri;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Ödeme ve taksit entity'lerini cevaplara çevirir. LAZY alanlar için servisin işlemi içinde çağrılmalıdır. */
@Component
public class OdemeMapper {

    public OdemeResponse odemeCevabi(Odeme odeme) {
        return new OdemeResponse(
                odeme.getId(),
                odeme.getSiparis().getId(),
                odeme.getTutar(),
                odeme.getYontem(),
                odeme.getTur(),
                odeme.getDurum(),
                odeme.getTaksit() == null ? null : odeme.getTaksit().getTaksitNo(),
                adSoyad(odeme.getAlanCalisan()),
                odeme.getTahsilTarihi(),
                odeme.getAciklama(),
                odeme.getOlusturulmaZamani()
        );
    }

    public TeyitBekleyenResponse teyitBekleyenCevabi(Odeme odeme) {
        Musteri musteri = odeme.getSiparis().getMusteri();
        return new TeyitBekleyenResponse(odemeCevabi(odeme), adSoyad(musteri), musteri.getTelefon());
    }

    public TaksitResponse taksitCevabi(Taksit taksit) {
        boolean gecikti = taksit.getDurum() == TaksitDurumu.BEKLIYOR && taksit.getVadeTarihi().isBefore(Tarih.bugun());
        return new TaksitResponse(taksit.getId(), taksit.getTaksitNo(), taksit.getTutar(),
                taksit.getVadeTarihi(), taksit.getDurum(), gecikti);
    }

    public TaksitTakipResponse takipCevabi(Taksit taksit, BigDecimal kalanBorc) {
        Musteri musteri = taksit.getPlan().getSiparis().getMusteri();
        return new TaksitTakipResponse(taksitCevabi(taksit), taksit.getPlan().getTaksitSayisi(),
                taksit.getPlan().getSiparis().getId(), adSoyad(musteri), musteri.getTelefon(), kalanBorc);
    }

    public TaksitPlaniResponse planCevabi(TaksitPlani plan, List<Taksit> taksitler, BigDecimal guncelUcret) {
        // compareTo: 100.0 ile 100.00 eşit sayılır (equals saymaz)
        boolean fiyatDegisti = guncelUcret == null || plan.getSiparisTutari().compareTo(guncelUcret) != 0;
        return new TaksitPlaniResponse(plan.getId(), plan.getSecenekAd(), plan.getTaksitSayisi(),
                plan.getVadeFarkiOrani(), plan.getAnapara(), plan.getVadeFarki(), fiyatDegisti,
                taksitler.stream().map(this::taksitCevabi).toList());
    }

    public TaksitSecenegiResponse secenekCevabi(TaksitSecenegi secenek) {
        return new TaksitSecenegiResponse(secenek.getId(), secenek.getAd(), secenek.getTaksitSayisi(),
                secenek.getVadeFarkiOrani(), secenek.isAktif());
    }

    private static String adSoyad(Kullanici kisi) {
        return kisi.getAd() + " " + kisi.getSoyad();
    }

}
