package com.java.perde.ortak.config;

import com.java.perde.ortak.guvenlik.KimlikHatasiIsleyici;
import com.java.perde.ortak.guvenlik.TokenYetkiDonusturucu;
import com.java.perde.ortak.guvenlik.YetkiHatasiIsleyici;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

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
                // CORS: arayüz başka bir adresten (ör. localhost:5173) istek attığında tarayıcı izin sorar.
                // Ayarı aşağıdaki corsConfigurationSource bean'inden alır.
                .cors(Customizer.withDefaults())
                // CSRF, tarayıcı oturumlarına karşı bir korumadır. Oturum tutmadığımız için kapalı.
                .csrf(csrf -> csrf.disable())
                // Stateless: sunucu oturum tutmaz, arayüz her istekte token gönderir.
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

    // Hangi adreslerden gelen tarayıcı isteklerine izin verileceği. Adresler application.properties'teki
    // cors.izinli-adresler satırından okunur (virgülle ayrılmış liste); değiştirmek için Java'ya dokunmak gerekmez.
    // Tarayıcı asıl istekten önce OPTIONS ile "izin var mı?" diye sorar; bu ayar o soruya cevap verir.
    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${cors.izinli-adresler}") List<String> izinliAdresler) {
        CorsConfiguration ayar = new CorsConfiguration();
        ayar.setAllowedOrigins(izinliAdresler);
        ayar.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        ayar.setAllowedHeaders(List.of("Authorization", "Content-Type")); // Token Authorization başlığında gider
        ayar.setMaxAge(3600L); // Tarayıcı izin cevabını 1 saat hatırlar, her istekte tekrar sormaz

        UrlBasedCorsConfigurationSource kaynak = new UrlBasedCorsConfigurationSource();
        kaynak.registerCorsConfiguration("/api/**", ayar);
        return kaynak;
    }

}
