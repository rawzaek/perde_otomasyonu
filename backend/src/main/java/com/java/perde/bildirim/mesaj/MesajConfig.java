package com.java.perde.bildirim.mesaj;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Mesajların nereye gideceğini seçer: bot token'ı varsa Telegram, yoksa konsol. */
@Slf4j
@Configuration
@EnableScheduling // TelegramBaglantiDinleyici'deki @Scheduled'ın çalışması için gerekli
@EnableAsync // MesajDinleyici'deki @Async'in çalışması için gerekli
public class MesajConfig {

    @Bean
    public MesajGonderici mesajGonderici(@Value("${telegram.bot-token:}") String botToken) { // ":" sonrası boş: ayar yoksa hata vermez
        if (botToken.isBlank()) {
            log.info("Telegram botu ayarlı değil, mesajlar konsola yazılacak");
            return new KonsolMesajGonderici();
        }
        log.info("Telegram botu ayarlı, mesajlar Telegram'a gönderilecek");
        return new TelegramMesajAdapter(new TelegramIstemcisi(botToken.strip()));
    }

}
