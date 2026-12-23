package com.java.perde.odeme.service;

import com.java.perde.odeme.dto.request.OdemeAlRequest;
import com.java.perde.odeme.dto.request.TaksitTahsilatRequest;
import com.java.perde.odeme.dto.response.OdemeOzetiResponse;
import com.java.perde.odeme.dto.response.OdemeResponse;
import com.java.perde.odeme.dto.response.TeyitBekleyenResponse;

import java.util.List;

/** Ödeme iş mantığı arayüzü. */
public interface OdemeService {

    // Siparişin borcu, ödemeleri ve varsa taksit planı. Sipariş bu dükkanın değilse 404.
    OdemeOzetiResponse ozet(Long dukkanId, Long siparisId);

    // Kapora ya da ödeme kaydeder. Kalan tutardan fazlası alınamaz (400).
    // sadeceKapora: çalışanın ödeme alma yetkisi yok, sadece evde ölçü alırken kapora alabilir (başka tür 403).
    OdemeOzetiResponse odemeAl(Long dukkanId, Long calisanId, boolean sadeceKapora, Long siparisId, OdemeAlRequest istek);

    // Taksitin tamamını tahsil eder. Taksit ödenmişse ya da teyit bekliyorsa 400.
    OdemeOzetiResponse taksitTahsilEt(Long dukkanId, Long calisanId, Long taksitId, TaksitTahsilatRequest istek);

    // Patronun teyidini bekleyen IBAN ödemeleri, en eski üstte
    List<TeyitBekleyenResponse> teyitBekleyenler(Long dukkanId);

    // IBAN ödemesinin sonucu. onay=true: para geldi, borçtan düşer. onay=false: gelmedi, taksitse yeniden ödenebilir olur.
    OdemeResponse teyitEt(Long dukkanId, Long odemeId, boolean onay);

}
