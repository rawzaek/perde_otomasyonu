package com.java.perde.bildirim.mesaj;

/**
 * Adapter deseninde "hedef arayüz" (target): uygulamanın bildiği tek gönderme yolu.
 * Mesajın Telegram'a mı konsola mı gittiğini çağıran bilmez.
 */
public interface MesajGonderici {

    void gonder(BildirimMesaji mesaj);

}
