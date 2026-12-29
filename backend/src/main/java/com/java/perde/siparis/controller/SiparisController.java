package com.java.perde.siparis.controller;

import com.java.perde.siparis.dto.request.DurumIlerletRequest;
import com.java.perde.siparis.dto.request.KalemEkleRequest;
import com.java.perde.siparis.dto.request.OlcuKaydetRequest;
import com.java.perde.siparis.dto.request.SiparisIptalRequest;
import com.java.perde.siparis.dto.request.SiparisOlusturRequest;
import com.java.perde.siparis.dto.response.SiparisDurumResponse;
import com.java.perde.siparis.dto.response.SiparisOzetResponse;
import com.java.perde.siparis.dto.response.SiparisResponse;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.siparis.service.SiparisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Sipariş uç noktaları. Dükkan bilgisi token'dan alınır. */
@RestController
@RequestMapping("/api/siparisler")
@RequiredArgsConstructor
public class SiparisController {

    private final SiparisService siparisService;

    // Siparişi görebilenler: patron, görüntüleme yetkilisi ve sipariş üzerinde iş yapabilen herkes.
    // (İlerletme ya da iptal yetkisi olan eleman siparişi açamazsa yetkisini kullanamaz.)
    public static final String SIPARIS_GOREBILIR = "hasRole('PATRON') or hasAnyAuthority('YETKI_SIPARIS_GORUNTULEME', "
            + "'YETKI_SIPARIS_OLUSTURMA', 'YETKI_OLCU_GIRME_DUZENLEME', 'YETKI_MUSTERI_FIYAT_ONAYI', "
            + "'YETKI_URUN_DURUMU_GUNCELLEME', 'YETKI_TESLIM_VE_MONTAJ', 'YETKI_SIPARIS_IPTAL', "
            + "'YETKI_RANDEVU_OLUSTURMA', 'YETKI_IS_USTLENME')";

    // GET /api/siparisler -> dükkanın siparişleri, en yeni üstte.
    // İsteğe bağlı: ?durum=OLCU_BEKLIYOR, ?musteri=ayşe (ad-soyad içinde arar), ?teslimEdilenler=true (sadece patron).
    // Kimler görebilir: SIPARIS_GOREBILIR. Yanlış durum değeri 400.
    @GetMapping
    @PreAuthorize(SIPARIS_GOREBILIR)
    public ResponseEntity<List<SiparisOzetResponse>> listele(@AuthenticationPrincipal Jwt token,
                                                             @RequestParam(required = false) SiparisDurumKodu durum,
                                                             @RequestParam(required = false) String musteri,
                                                             @RequestParam(defaultValue = "false") boolean teslimEdilenler) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        boolean patron = "PATRON".equals(token.getClaimAsString("rol"));
        return ResponseEntity.ok(siparisService.listele(dukkanId, patron, durum, musteri, teslimEdilenler));
    }

    // GET /api/siparisler/{id} -> sipariş, kalemler ve her kalemin ölçüleri. Yetki listeyle aynı.
    @GetMapping("/{id}")
    @PreAuthorize(SIPARIS_GOREBILIR)
    public ResponseEntity<SiparisResponse> detay(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        boolean patron = "PATRON".equals(token.getClaimAsString("rol"));
        return ResponseEntity.ok(siparisService.detay(dukkanId, patron, id));
    }

    // POST /api/siparisler -> siparişi kalemleri ve tahmini ölçüleriyle oluşturur, tahmini ücreti hesaplar. 201 döner.
    // Patron ya da SIPARIS_OLUSTURMA yetkisi olan eleman (müşteri kaydındaki kuralla aynı).
    // Alış fiyatı, işçilik ve kâr sadece patrona gösterilir; eleman satış fiyatını ve tahmini ücreti görür.
    @PostMapping
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_SIPARIS_OLUSTURMA')")
    public ResponseEntity<SiparisResponse> olustur(@AuthenticationPrincipal Jwt token,
                                                   @Valid @RequestBody SiparisOlusturRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        boolean patron = "PATRON".equals(token.getClaimAsString("rol"));
        SiparisResponse cevap = siparisService.olustur(dukkanId, istek, patron);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

    // PUT /api/siparisler/{id}/kalemler/{kalemId}/olculer -> kalemin ölçülerini evde alınanlarla değiştirir,
    // fiyatı yeniden hesaplar. Aynı istek hem ilk giriş hem düzenleme. Patron ya da OLCU_GIRME_DUZENLEME yetkili eleman.
    // Ölçüye giden belliyse sadece o (ve patron) girer. Belli değilse ilk giren "işi alan" olur;
    // başka eleman sonradan düzenlemeye çalışırsa 403. Teslim edilmişse 400.
    @PutMapping("/{id}/kalemler/{kalemId}/olculer")
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_OLCU_GIRME_DUZENLEME')")
    public ResponseEntity<SiparisResponse> olculeriKaydet(@AuthenticationPrincipal Jwt token,
                                                          @PathVariable Long id,
                                                          @PathVariable Long kalemId,
                                                          @Valid @RequestBody OlcuKaydetRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        Long calisanId = Long.valueOf(token.getSubject()); // Token'ın "sub" alanı çalışanın id'si
        boolean patron = "PATRON".equals(token.getClaimAsString("rol"));
        return ResponseEntity.ok(siparisService.olculeriKaydet(dukkanId, calisanId, patron, id, kalemId, istek));
    }

    // POST /api/siparisler/{id}/kalemler -> siparişe kalem ekler (ör. evde yeni oda çıktı). 201 ve güncel sipariş.
    // Sadece Talep Alındı / Ölçü Bekliyor (400). İşi alan belliyse sadece o ve patron (403).
    @PostMapping("/{id}/kalemler")
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_SIPARIS_OLUSTURMA') or hasAuthority('YETKI_OLCU_GIRME_DUZENLEME')")
    public ResponseEntity<SiparisResponse> kalemEkle(@AuthenticationPrincipal Jwt token,
                                                     @PathVariable Long id,
                                                     @Valid @RequestBody KalemEkleRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        Long calisanId = Long.valueOf(token.getSubject());
        boolean patron = "PATRON".equals(token.getClaimAsString("rol"));
        SiparisResponse cevap = siparisService.kalemEkle(dukkanId, calisanId, patron, id, istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(cevap);
    }

    // DELETE /api/siparisler/{id}/kalemler/{kalemId} -> kalemi ve ölçülerini siler. 200 ve güncel sipariş.
    // Son kalem silinemez (400). Durum ve kişi kuralları kalem eklemeyle aynı.
    @DeleteMapping("/{id}/kalemler/{kalemId}")
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_SIPARIS_OLUSTURMA') or hasAuthority('YETKI_OLCU_GIRME_DUZENLEME')")
    public ResponseEntity<SiparisResponse> kalemSil(@AuthenticationPrincipal Jwt token,
                                                    @PathVariable Long id,
                                                    @PathVariable Long kalemId) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        Long calisanId = Long.valueOf(token.getSubject());
        boolean patron = "PATRON".equals(token.getClaimAsString("rol"));
        return ResponseEntity.ok(siparisService.kalemSil(dukkanId, calisanId, patron, id, kalemId));
    }

    // PUT /api/siparisler/{id}/durum/ilerlet -> siparişi bir sonraki duruma geçirir.
    // Gövde: {"beklenenDurum": "HAZIRLANIYOR", "teslimSekli": "MONTAJ"}. teslimSekli sadece Hazırlanıyor'dan çıkarken gerekir.
    // beklenenDurum ekranda görünen durumdur; sipariş bu arada değiştiyse 400.
    // Sipariş yoksa ya da başka dükkanınsa 404, son durumdaysa ya da ölçüsü eksik kalem varsa 400.
    // Kapıda kaba kontrol: patron ya da ilerletmeyle ilgili yetkilerden biri olan eleman.
    // Hangi yetkinin gerektiğine siparişin şu anki durumu karar verir (serviste kontrol edilir, yoksa 403).
    @PutMapping("/{id}/durum/ilerlet")
    @PreAuthorize("hasRole('PATRON') or hasAnyAuthority('YETKI_SIPARIS_OLUSTURMA', 'YETKI_OLCU_GIRME_DUZENLEME', "
            + "'YETKI_MUSTERI_FIYAT_ONAYI', 'YETKI_URUN_DURUMU_GUNCELLEME', 'YETKI_TESLIM_VE_MONTAJ')")
    public ResponseEntity<SiparisDurumResponse> durumIlerlet(@AuthenticationPrincipal Jwt token,
                                                              @PathVariable Long id,
                                                              @Valid @RequestBody DurumIlerletRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        Long calisanId = Long.valueOf(token.getSubject()); // Durumu değiştiren kişi (olayda taşınır)
        boolean patron = "PATRON".equals(token.getClaimAsString("rol"));
        List<String> tokenYetkileri = token.getClaimAsStringList("yetkiler"); // Patronda yok (null)
        Set<String> yetkiler = tokenYetkileri == null ? Set.of() : new HashSet<>(tokenYetkileri);
        return ResponseEntity.ok(siparisService.durumIlerlet(dukkanId, calisanId, patron, yetkiler, id, istek));
    }

    // PUT /api/siparisler/{id}/durum/iptal -> siparişi iptal eder. Gövde: {"gerekce": "Müşteri vazgeçti"} (zorunlu).
    // Patron ya da SIPARIS_IPTAL yetkili eleman. Teslim edilmiş ya da zaten iptal edilmişse 400.
    @PutMapping("/{id}/durum/iptal")
    @PreAuthorize("hasRole('PATRON') or hasAuthority('YETKI_SIPARIS_IPTAL')")
    public ResponseEntity<SiparisDurumResponse> iptalEt(@AuthenticationPrincipal Jwt token,
                                                         @PathVariable Long id,
                                                         @Valid @RequestBody SiparisIptalRequest istek) {
        Long dukkanId = ((Number) token.getClaim("dukkanId")).longValue();
        Long calisanId = Long.valueOf(token.getSubject());
        return ResponseEntity.ok(siparisService.iptalEt(dukkanId, calisanId, id, istek));
    }

}
