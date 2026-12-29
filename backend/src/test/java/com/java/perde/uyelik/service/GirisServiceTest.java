package com.java.perde.uyelik.service;

import com.java.perde.ortak.exception.GecersizGirisException;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.guvenlik.TokenUretici;
import com.java.perde.uyelik.dto.request.GirisRequest;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Eleman;
import com.java.perde.uyelik.enums.Yetki;
import com.java.perde.uyelik.repository.CalisanRepository;
import com.java.perde.uyelik.service.impl.GirisServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Elemanın girişi: yetkiler token'a yazılır, girişi kapatılan eleman token alamaz. */
class GirisServiceTest {

    private static final String EPOSTA = "eleman@ornek.com";

    private final CalisanRepository calisanlar = mock(CalisanRepository.class);
    private final PasswordEncoder sifreleyici = mock(PasswordEncoder.class);
    private final TokenUretici tokenUretici = mock(TokenUretici.class);
    private final GirisServiceImpl servis = new GirisServiceImpl(calisanlar, sifreleyici, tokenUretici);
    private final Eleman eleman = new Eleman();

    @BeforeEach
    void hazirla() {
        eleman.setSifreHash("hash");
        eleman.setDukkan(new Dukkan());
        eleman.setYetkiler(Set.of(Yetki.SIPARIS_IPTAL, Yetki.ODEME_ALMA));
        when(calisanlar.findByEposta(EPOSTA)).thenReturn(Optional.of(eleman));
        when(sifreleyici.matches("dogru", "hash")).thenReturn(true);
        when(tokenUretici.uret(any(), eq("ELEMAN"), any(), any())).thenReturn("token");
    }

    @Test
    void elemaninGuncelYetkileriTokenaYazilir() {
        assertEquals("token", servis.girisYap(new GirisRequest(EPOSTA, "dogru")).token());
        verify(tokenUretici).uret(any(), eq("ELEMAN"), any(), eq(List.of("ODEME_ALMA", "SIPARIS_IPTAL")));
    }

    @Test
    void girisiKapaliElemanTokenAlamaz() {
        eleman.setAktif(false);
        assertThrows(IsKuraliException.class, () -> servis.girisYap(new GirisRequest(EPOSTA, "dogru")));
        // Şifre yanlışsa hesabın kapalı olduğu söylenmez: herkesle aynı "Hatalı giriş" cevabı
        assertThrows(GecersizGirisException.class, () -> servis.girisYap(new GirisRequest(EPOSTA, "yanlis")));
        verify(tokenUretici, never()).uret(any(), any(), any(), any());
    }

}
