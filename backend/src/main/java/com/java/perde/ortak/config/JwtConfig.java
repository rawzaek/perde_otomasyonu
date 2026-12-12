package com.java.perde.ortak.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/*
 * JWT ayarı (HS256). Anahtar JWT_ANAHTAR ortam değişkeninden gelir.
 * Token'ı imzalayan JwtEncoder ile doğrulayan JwtDecoder aynı anahtarı kullanır.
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

    // Gelen token'ın imzasını ve süresini (exp) kontrol eder. Güvenlik ayarı bu bean'i kullanır.
    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtAnahtari) {
        return NimbusJwtDecoder.withSecretKey(jwtAnahtari).macAlgorithm(MacAlgorithm.HS256).build();
    }

}
