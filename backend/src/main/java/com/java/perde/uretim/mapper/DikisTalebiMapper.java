package com.java.perde.uretim.mapper;

import com.java.perde.katalog.enums.UrunAilesi;
import com.java.perde.siparis.dto.response.SiparisResponse;
import com.java.perde.uretim.dto.response.DikisIsiResponse;
import com.java.perde.uretim.dto.response.DikisTalebiResponse;
import com.java.perde.uretim.entity.DikisTalebi;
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

    // guncelFiyat: terzinin bu dükkandaki dikiş fiyatı (yoksa null); iş alınmışsa sabitlenen fiyat kullanılır
    public DikisIsiResponse terziCevabi(DikisTalebi talep, SiparisResponse siparis, BigDecimal guncelFiyat) {
        BigDecimal birimFiyat = talep.getKabulEden() == null ? guncelFiyat : talep.getBirimFiyat();
        Dukkan dukkan = talep.getSiparis().getDukkan();
        return new DikisIsiResponse(
                talep.getId(),
                talep.getDurum(),
                dukkan.getId(),
                dukkan.getAd(),
                talep.getSiparis().getMusteri().getAd(),
                talep.getKumasMetresi(),
                birimFiyat,
                birimFiyat == null ? null : talep.ucretHesapla(birimFiyat),
                talep.getOlusturulmaZamani(),
                talep.getKabulZamani(),
                talep.getTamamlanmaZamani(),
                urunler(siparis)
        );
    }

    // Sadece kumaşlı ürünler dikilir; fiyat bilgisi terziye verilmez
    private static List<DikisIsiResponse.DikilecekUrun> urunler(SiparisResponse siparis) {
        return siparis.kalemler().stream()
                .filter(k -> k.aile() == UrunAilesi.KUMASLI)
                .map(k -> new DikisIsiResponse.DikilecekUrun(k.id(), k.odaAdi(), k.urunTuruAd(), k.katalogKalemiAd(),
                        k.kumasMetresi(), k.olculer().stream()
                                .map(o -> new DikisIsiResponse.DikisOlcusu(o.id(), o.en(), o.boy(), o.pileOrani(), o.camAciklamasi()))
                                .toList()))
                .toList();
    }

    private static String adSoyad(Terzi terzi) {
        return terzi.getAd() + " " + terzi.getSoyad();
    }

}
