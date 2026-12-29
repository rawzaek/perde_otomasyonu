package com.java.perde.uyelik.service;

import com.java.perde.uyelik.dto.response.ElemanResponse;
import com.java.perde.uyelik.enums.Yetki;

import java.util.List;
import java.util.Set;

/**
 * Patronun elemanlarını yönetmesi: liste, yetkiler ve giriş izni.
 * Eleman başka dükkanınsa ya da yoksa KayitBulunamadiException (404) fırlatılır.
 */
public interface ElemanService {

    // Dükkanın bütün elemanları (girişi kapatılanlar dahil), ada göre
    List<ElemanResponse> dukkaninElemanlari(Long dukkanId);

    // Elemanın yetkilerini gönderilenlerle değiştirir. Yetkiler token'a girişte yazıldığı için bir sonraki girişte geçerli olur.
    ElemanResponse yetkileriDegistir(Long dukkanId, Long elemanId, Set<Yetki> yetkiler);

    // Elemanın girişini kapatır (false) ya da yeniden açar (true). Geçmiş kayıtları silinmez.
    ElemanResponse girisIzniniDegistir(Long dukkanId, Long elemanId, boolean aktif);

}
