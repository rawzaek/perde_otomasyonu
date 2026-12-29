package com.java.perde.bildirim.mesaj;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Telegram'ın getUpdates cevabındaki bir kayıt. Yalnız kullandığımız alanlar yazıldı, alan adları Telegram'ındır. */
record TelegramGuncellemesi(@JsonProperty("update_id") long id, Mesaj message) {

    // message, kişi yazı dışında bir şey yaptıysa boş olabilir (ör. botu engelledi)
    record Mesaj(String text, Sohbet chat) {
    }

    // type: kişiyle birebir sohbette "private", grupta "group"
    record Sohbet(long id, String type) {
    }

}
