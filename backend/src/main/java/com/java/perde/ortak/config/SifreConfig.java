package com.java.perde.ortak.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Şifre hash'leme ayarı (BCrypt). SecurityConfig'ten bağımsız tutuldu. */
@Configuration // Ayar sınıfı; içindeki @Bean metotları uygulama açılırken çalışır
public class SifreConfig {

    @Bean // Dönen nesne Spring'e eklenir, ihtiyaç duyan sınıfa (örn. servis) otomatik verilir
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
