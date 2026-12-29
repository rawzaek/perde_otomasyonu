package com.java.perde.uretim.mapper;

import com.java.perde.siparis.dto.response.SiparisKalemiResponse;
import com.java.perde.siparis.dto.response.SiparisResponse;
import com.java.perde.uretim.dto.response.DikisIsiResponse;
import com.java.perde.uretim.dto.response.DikisTalebiResponse;
import com.java.perde.uretim.entity.DikisTalebi;
import com.java.perde.uretim.ucret.TerziUcretHesabi;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Terzi;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;

/** Dikiş talebini cevaplara çevirir. LAZY alanlar için servisin işlemi içinde çağrılmalıdır. */
@Component
public class DikisTalebiMapper {

    public DikisTalebiResponse dukkanCevabi(DikisTalebi talep, boolean ucretGorunur) {
        return new DikisTalebiResponse(
                talep.getId(),
                talep.getSiparis().getId(),
                talep.getDurum(),
                talep.getTerziler().stream().map(DikisTalebiMapper::adSoyad).sorted().toList(),
                talep.getKabulEden() == null ? null : adSoyad(talep.getKabulEden()),
                talep.getKumasMetresi(),
                ucretGorunur ? talep.getUcret() : null,
                talep.getOlusturulmaZamani(),
                talep.getKabulZamani(),
                talep.getTamamlanmaZamani()
        );
    }

    // hesap: iş alındıysa sabitlenen ücret, alınmadıysa terzinin şu anki fiyatlarıyla hesaplanan
    public DikisIsiResponse terziCevabi(DikisTalebi talep, SiparisResponse siparis, TerziUcretHesabi hesap) {
        Dukkan dukkan = talep.getSiparis().getDukkan();
        return new DikisIsiResponse(
                talep.getId(),
                talep.getDurum(),
                siparis.tadilat(),
                dukkan.getId(),
                dukkan.getAd(),
                talep.getSiparis().getMusteri().getAd(),
                talep.getKumasMetresi(),
                hesap.birimFiyat(),
                hesap.ucret(),
                hesap.eksikFiyatlar(),
                talep.getOlusturulmaZamani(),
                talep.getKabulZamani(),
                talep.getTamamlanmaZamani(),
                urunler(siparis)
        );
    }

    // Sadece terzinin işi olan ürünler; dükkanın müşteriye verdiği fiyat terziye gösterilmez
    private static List<DikisIsiResponse.DikilecekUrun> urunler(SiparisResponse siparis) {
        return siparis.kalemler().stream()
                .filter(SiparisKalemiResponse::terziyeGider)
                .map(k -> new DikisIsiResponse.DikilecekUrun(k.id(), k.odaAdi(), k.urunTuruAd(), k.katalogKalemiAd(),
                        k.kumasMetresi(), k.olculer().stream()
                                .map(o -> new DikisIsiResponse.DikisOlcusu(o.id(), o.en(), o.boy(), o.pileOrani(), o.camAciklamasi()))
                                .toList(),
                        k.tadilat() == null ? null : k.tadilat().aciklama(),
                        k.tadilat() == null ? List.<DikisIsiResponse.TadilatIsi>of() : k.tadilat().islemler().stream()
                                .map(i -> new DikisIsiResponse.TadilatIsi(i.id(), i.ad(), i.adet(), i.yeniOlcu()))
                                .toList()))
                .toList();
    }

    private static String adSoyad(Terzi terzi) {
        return terzi.getAd() + " " + terzi.getSoyad();
    }

}
