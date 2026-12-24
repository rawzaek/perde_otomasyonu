package com.java.perde.uretim.service;

import com.java.perde.uretim.dto.request.TerziFiyatKalemiRequest;
import com.java.perde.uretim.dto.response.DukkanTerzisiResponse;
import com.java.perde.uretim.dto.response.TerziFiyatKalemiResponse;
import com.java.perde.uretim.dto.response.TerziFiyatListesiResponse;

import java.util.List;

/** Terzi fiyat listesi iş mantığı arayüzü. */
public interface TerziFiyatService {

    // İlk sırada ana liste, sonra terzinin bağlı olduğu her dükkanın listesi. Fiyat girilmemiş liste boş gelir.
    List<TerziFiyatListesiResponse> listelerim(Long terziId);

    // dukkanId boşsa ana listeye, doluysa o dükkanın listesine ekler. Terzi o dükkana bağlı değilse 404, ad varsa 400.
    TerziFiyatKalemiResponse kalemEkle(Long terziId, Long dukkanId, TerziFiyatKalemiRequest istek);

    TerziFiyatKalemiResponse kalemGuncelle(Long terziId, Long kalemId, TerziFiyatKalemiRequest istek);

    void kalemSil(Long terziId, Long kalemId);

    // Ana listedeki, dükkan listesinde bulunmayan işleri dükkana ekler; dükkanın var olan fiyatları değişmez.
    TerziFiyatListesiResponse anaListedenKopyala(Long terziId, Long dukkanId);

    // Terzi dükkana yeni bağlandığında çağrılır. Ana liste yoksa bir şey yapmaz.
    void yeniDukkanaKopyala(Long terziId, Long dukkanId);

    // Patron için: dükkana bağlı terziler ve bu dükkana özel fiyatları
    List<DukkanTerzisiResponse> dukkaninTerzileri(Long dukkanId);

}
