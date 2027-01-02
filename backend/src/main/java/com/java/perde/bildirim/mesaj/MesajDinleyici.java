package com.java.perde.bildirim.mesaj;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Bildirim veritabanına kesin olarak yazıldıktan (commit) sonra mesajı gönderir.
 * @Async: gönderim ayrı bir iş parçacığında yapılır; Telegram yavaşsa ekrandaki kullanıcı beklemez.
 */
@Component
@RequiredArgsConstructor
public class MesajDinleyici {

    private final MesajGonderici mesajGonderici;

    @Async
    @TransactionalEventListener
    public void bildirimKaydedildi(BildirimMesaji mesaj) {
        mesajGonderici.gonder(mesaj);
    }

}
