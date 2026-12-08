package com.java.perde.ortak.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * JWT imzalama ayarı (HS256). Anahtar JWT_ANAHTAR ortam değişkeninden gelir.
 * Anahtar bean'i ayrı tutuldu: token doğrulayan JwtDecoder da aynı anahtarı kullanacak.
 */
@Configuration
public class JwtConfig {

    @Bean
    public SecretKey jwtAnahtari(@Value("${jwt.anahtar}") String anahtar) { // @Value: değeri properties'ten okur
        byte[] bayt = anahtar.getBytes(StandardCharsets.UTF_8);
        if (bayt.length < 32) {
            throw new IllegalStateException("JWT_ANAHTAR en az 32 karakter olmalı");
        }
        return new SecretKeySpec(bayt, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtAnahtari) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtAnahtari));
    }

}
