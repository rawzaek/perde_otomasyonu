package com.java.perde.uretim.olay;

import com.java.perde.uretim.service.TerziFiyatService;
import com.java.perde.uyelik.olay.TerziDukkanaBaglandi;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Terzi bir dükkana bağlanınca ana fiyat listesini o dükkan için kopyalar.
 * Düz @EventListener: bağlanmayla aynı işlemde çalışır; ikisi birlikte kaydolur ya da birlikte geri alınır.
 */
@Component
@RequiredArgsConstructor
public class TerziBaglandiDinleyici {

    private final TerziFiyatService terziFiyatService;

    @EventListener
    public void terziBaglandi(TerziDukkanaBaglandi olay) {
        terziFiyatService.yeniDukkanaKopyala(olay.terziId(), olay.dukkanId());
    }

}
