package com.java.perde.ortak.guvenlik;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Doğrulanmış token'daki rol ve yetkileri Spring Security'nin yetkilerine çevirir.
 * rol: PATRON -> ROLE_PATRON (hasRole('PATRON') ile kontrol edilir).
 * yetkiler: SIPARIS_OLUSTURMA -> YETKI_SIPARIS_OLUSTURMA (hasAuthority('YETKI_SIPARIS_OLUSTURMA') ile kontrol edilir).
 * Uyelik sınıflarını bilmez; sadece token'daki yazıları okur.
 */
@Component
public class TokenYetkiDonusturucu implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt token) {
        List<GrantedAuthority> yetkiler = new ArrayList<>();

        String rol = token.getClaimAsString("rol");
        if (rol != null) {
            yetkiler.add(new SimpleGrantedAuthority("ROLE_" + rol));
        }

        List<String> yetkiListesi = token.getClaimAsStringList("yetkiler");
        if (yetkiListesi != null) {
            for (String yetki : yetkiListesi) {
                yetkiler.add(new SimpleGrantedAuthority("YETKI_" + yetki));
            }
        }

        return new JwtAuthenticationToken(token, yetkiler);
    }

}
