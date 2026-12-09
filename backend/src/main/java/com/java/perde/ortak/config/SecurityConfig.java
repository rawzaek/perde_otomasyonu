package com.java.perde.ortak.config;

import com.java.perde.ortak.guvenlik.KimlikHatasiIsleyici;
import com.java.perde.ortak.guvenlik.TokenYetkiDonusturucu;
import com.java.perde.ortak.guvenlik.YetkiHatasiIsleyici;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/*
 * Güvenlik ayarı: kayıt ve giriş herkese açık, geri kalan her adres geçerli JWT ister.
 * Rol ve yetki kontrolü controller metotlarında @PreAuthorize ile yapılır.
 */
@Configuration
@EnableMethodSecurity // @PreAuthorize gibi metot üstündeki yetki kurallarını çalıştırır
@RequiredArgsConstructor
public class SecurityConfig {

    private final KimlikHatasiIsleyici kimlikHatasiIsleyici; // 401 cevabını yazar
    private final YetkiHatasiIsleyici yetkiHatasiIsleyici;   // 403 cevabını yazar
    private final TokenYetkiDonusturucu tokenYetkiDonusturucu; // Token'daki rol ve yetkileri Spring Security'ye tanıtır

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF, tarayıcı oturumlarına karşı bir korumadır. Oturum tutmadığımız için kapalı.
                .csrf(csrf -> csrf.disable())
                // Stateless: sunucu oturum tutmaz, mobil uygulama her istekte token gönderir.
                .sessionManagement(oturum -> oturum.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(istek -> istek
                        // /error: Spring'in dahili hata adresi; kapalı olursa hata cevapları da 401'e dönüşür.
                        .requestMatchers("/api/kayit/**", "/api/giris", "/error").permitAll()
                        .anyRequest().authenticated())
                // Gelen "Authorization: Bearer <token>" başlığını JwtDecoder ile doğrular.
                .oauth2ResourceServer(rs -> rs
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(tokenYetkiDonusturucu))
                        .authenticationEntryPoint(kimlikHatasiIsleyici) // token geçersizse
                        .accessDeniedHandler(yetkiHatasiIsleyici))
                // Token hiç gönderilmediğinde de aynı işleyiciler kullanılır.
                .exceptionHandling(hata -> hata
                        .authenticationEntryPoint(kimlikHatasiIsleyici)
                        .accessDeniedHandler(yetkiHatasiIsleyici));

        return http.build();
    }

}
