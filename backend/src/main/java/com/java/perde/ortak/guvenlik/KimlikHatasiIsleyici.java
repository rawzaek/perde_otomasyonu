package com.java.perde.ortak.guvenlik;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Token yok, geçersiz ya da süresi dolmuşsa 401 döner. */
@Component
public class KimlikHatasiIsleyici implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest istek, HttpServletResponse cevap, AuthenticationException hata)
            throws IOException {
        GuvenlikHataYazici.yaz(cevap, 401, "Geçersiz veya eksik token");
    }

}
