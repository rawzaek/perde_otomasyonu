package com.java.perde.bildirim.olay;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * İsteği gönderen, giriş yapmış çalışanın id'si. Bazı olaylar (ör. OdemeAlindi) kimin yaptığını taşımaz;
 * dinleyiciler olayı yayınlayan istekle aynı thread'de çalıştığı için kişi token'dan okunabilir.
 */
final class IslemiYapan {

    private IslemiYapan() {
    }

    // Giriş yapmış biri yoksa (ör. zamanlanmış bir iş) null: işlemi sistem yapmış sayılır
    static Long id() {
        Authentication kimlik = SecurityContextHolder.getContext().getAuthentication();
        if (kimlik != null && kimlik.getPrincipal() instanceof Jwt token) {
            return Long.valueOf(token.getSubject()); // Token'ın "sub" alanı çalışanın id'si
        }
        return null;
    }

}
