package com.java.perde.uretim.olay;

import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.olay.SiparisDurumuDegisti;
import com.java.perde.uretim.service.DikisTalebiService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Sipariş iptal edilince bitmemiş dikiş talebini de iptal eder. Düz @EventListener: iptalle aynı işlemde çalışır;
 * sipariş iptal olup dikiş talebinin açık kalması mümkün olmaz.
 */
@Component
@RequiredArgsConstructor
public class SiparisIptalDinleyici {

    private final DikisTalebiService dikisTalebiService;

    @EventListener
    public void siparisDurumuDegisti(SiparisDurumuDegisti olay) {
        if (olay.yeniDurum() == SiparisDurumKodu.IPTAL_EDILDI) {
            dikisTalebiService.siparisIptalEdildi(olay.siparisId());
        }
    }

}
