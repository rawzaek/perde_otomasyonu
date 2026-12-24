package com.java.perde.siparis.service;

import java.util.Optional;

/**
 * Sipariş bir sonraki duruma geçmeden önce sorulan kontrol. Başka modüller uygular (ör. üretim: dikiş bitti mi);
 * sipariş modülü kimin uyguladığını bilmez, Spring bulduğu bütün kontrolleri verir.
 */
public interface IlerletmeKontrolu {

    // Siparişin ilerlemesine engel varsa kullanıcıya gösterilecek sebep, yoksa boş
    Optional<String> engel(Long siparisId);

}
