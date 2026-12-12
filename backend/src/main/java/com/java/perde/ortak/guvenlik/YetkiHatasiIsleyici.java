package com.java.perde.ortak.guvenlik;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Giriş yapılmış ama işlem için yetki yoksa 403 döner. */
@Component
public class YetkiHatasiIsleyici implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest istek, HttpServletResponse cevap, AccessDeniedException hata)
            throws IOException {
        GuvenlikHataYazici.yaz(cevap, 403, "Bu işlem için yetkiniz yok");
    }

}
