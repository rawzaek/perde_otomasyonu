package com.java.perde.bildirim.mesaj;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Telegram'ın getUpdates cevabındaki bir kayıt. Yalnız kullandığımız alanlar yazıldı, alan adları Telegram'ındır. */
record TelegramGuncellemesi(@JsonProperty("update_id") long id, Mesaj message,
                            @JsonProperty("callback_query") ButonBasimi butonBasimi) {

    // message, kişi yazı dışında bir şey yaptıysa boş olabilir (ör. botu engelledi)
    record Mesaj(@JsonProperty("message_id") long id, String text, Sohbet chat) {
    }

    // Kişi mesajın altındaki butona bastı. data: butona bizim yazdığımız bilgi, message: butonun durduğu mesaj
    record ButonBasimi(String id, String data, Mesaj message) {
    }

    // type: kişiyle birebir sohbette "private", grupta "group"
    record Sohbet(long id, String type) {
    }

}
