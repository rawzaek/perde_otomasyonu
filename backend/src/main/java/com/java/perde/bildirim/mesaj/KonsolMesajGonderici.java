package com.java.perde.bildirim.mesaj;

import lombok.extern.slf4j.Slf4j;

/** Bot ayarlı değilken kullanılan yedek: Telegram'a gidecek mesajı konsola yazar. */
@Slf4j
public class KonsolMesajGonderici implements MesajGonderici {

    @Override
    public void gonder(BildirimMesaji mesaj) {
        StringBuilder butonlar = new StringBuilder(); // Ör. " [Onaylıyorum] [Onaylamıyorum]"
        for (BildirimMesaji.Buton buton : mesaj.butonlar()) {
            butonlar.append(" [").append(buton.yazi()).append("]");
        }
        log.info("[Telegram yedeği] {} kişisine: {}{}", mesaj.aliciAdi(), mesaj.metin(), butonlar);
    }

}
