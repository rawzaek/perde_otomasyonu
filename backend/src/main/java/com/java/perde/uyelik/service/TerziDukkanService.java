package com.java.perde.uyelik.service;

import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Terzi;

import java.util.List;

/**
 * Terzi ile dükkan arasındaki bağlantıyı başka modüllere açar (ör. üretim), entity döner.
 * Çağıran tarafın @Transactional işlemi içinde kullanılmalıdır.
 */
public interface TerziDukkanService {

    // Terzinin bağlı olduğu dükkan. Terzi o dükkana bağlı değilse "bulunamadı" (404).
    Dukkan terzininDukkaniniGetir(Long terziId, Long dukkanId);

    // Terzinin bağlı olduğu dükkanlar, ada göre
    List<Dukkan> terzininDukkanlari(Long terziId);

    // Dükkana bağlı terziler, ada göre
    List<Terzi> dukkaninTerzileri(Long dukkanId);

}
