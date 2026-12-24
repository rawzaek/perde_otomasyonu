package com.java.perde.odeme.service;

import com.java.perde.odeme.dto.request.TaksitPlaniRequest;
import com.java.perde.odeme.dto.request.TaksitSecenegiRequest;
import com.java.perde.odeme.dto.response.OdemeOzetiResponse;
import com.java.perde.odeme.dto.response.TaksitSecenegiResponse;
import com.java.perde.odeme.dto.response.TaksitTakipResponse;

import java.util.List;

/** Taksit seçenekleri ve taksit planı iş mantığı arayüzü. */
public interface TaksitService {

    List<TaksitSecenegiResponse> secenekleriListele(Long dukkanId);

    TaksitSecenegiResponse secenekEkle(Long dukkanId, TaksitSecenegiRequest istek);

    // Var olan planları etkilemez: planlar oranı ve sayıyı kendi içinde tutar.
    TaksitSecenegiResponse secenekGuncelle(Long dukkanId, Long secenekId, TaksitSecenegiRequest istek);

    // Siparişin kalan tutarına vade farkını ekleyip aylık taksitlere böler.
    // Fiyat kesinleşmediyse, plan varsa, teyit bekleyen ödeme varsa ya da borç kalmadıysa 400.
    OdemeOzetiResponse planOlustur(Long dukkanId, Long siparisId, TaksitPlaniRequest istek);

    // Hiç taksit tahsil edilmediyse planı kaldırır (yanlış seçenek uygulandıysa).
    OdemeOzetiResponse planSil(Long dukkanId, Long siparisId);

    // Dükkanın ödenmemiş bütün taksitleri, vadesi en yakın olan üstte
    List<TaksitTakipResponse> odenmemisTaksitler(Long dukkanId);

}
