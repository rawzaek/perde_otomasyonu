package com.java.perde.bildirim.service;

import com.java.perde.bildirim.dto.response.HareketSayfasiResponse;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.uyelik.entity.Dukkan;

/** Sistem hareketleri ("kim ne yaptı") iş mantığı arayüzü. */
public interface SistemHareketiService {

    // yapanId boşsa işlemi sistem yapmış sayılır. siparis boş olabilir.
    void kaydet(Dukkan dukkan, Long yapanId, Siparis siparis, String aciklama);

    // Dükkanın hareketleri, en yeni üstte. oncekiId boşsa en yeniler, doluysa ondan eskiler gelir.
    HareketSayfasiResponse listele(Long dukkanId, Long oncekiId);

}
