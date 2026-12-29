package com.java.perde.siparis.service;

import com.java.perde.siparis.enums.FiyatOnaySonucu;

import java.math.BigDecimal;

/** Müşterinin fiyata kendisinin verdiği cevap. Dükkandaki "Müşteri fiyatı onayladı" düğmesi SiparisService'tedir. */
public interface FiyatOnayiService {

    // sohbetId: cevabın geldiği Telegram sohbeti; siparişin müşterisine ait değilse "bulunamadı" (404).
    // fiyat: müşterinin mesajda gördüğü fiyat; siparişin şu anki fiyatı farklıysa cevap sayılmaz.
    FiyatOnaySonucu cevapla(Long dukkanId, Long siparisId, long sohbetId, BigDecimal fiyat, boolean onay);

}
