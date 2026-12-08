package com.java.perde.ortak.guvenlik;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * İmzalı JWT üretir. Token içeriği: sub (çalışan id), rol, dukkanId, iat, exp.
 * E-posta ve şifre token'a girmez. Uyelik sınıflarını bilmez, değerleri hazır alır.
 */
@Component
public class TokenUretici {

    private final JwtEncoder jwtEncoder;
    private final long sureSaniye;

    public TokenUretici(JwtEncoder jwtEncoder, @Value("${jwt.sure-saniye}") long sureSaniye) {
        this.jwtEncoder = jwtEncoder;
        this.sureSaniye = sureSaniye;
    }

    public String uret(Long calisanId, String rol, Long dukkanId) {
        Instant simdi = Instant.now();
        JwtClaimsSet icerik = JwtClaimsSet.builder()
                .subject(String.valueOf(calisanId))
                .claim("rol", rol)
                .claim("dukkanId", dukkanId)
                .issuedAt(simdi)
                .expiresAt(simdi.plusSeconds(sureSaniye))
                .build();
        JwsHeader baslik = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(baslik, icerik)).getTokenValue();
    }

    public long getSureSaniye() {
        return sureSaniye;
    }

}
