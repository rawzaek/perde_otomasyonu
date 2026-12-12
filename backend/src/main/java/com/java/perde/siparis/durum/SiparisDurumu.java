package com.java.perde.siparis.durum;

import com.java.perde.siparis.enums.SiparisDurumKodu;
import com.java.perde.uyelik.enums.Yetki;

/**
 * State deseni: siparişin sipariş düzeyindeki durumu.
 * Her durum sınıfı kendisinden sonra hangi durumun geldiğini kendisi bilir;
 * böylece "hangi durumdan hangisine geçilir" kuralı tek bir büyük if/switch yerine durumların içinde durur.
 * Veritabanında durum nesnesi değil, kod() ile verilen enum adı saklanır.
 */
public interface SiparisDurumu {

    // Bu durumun veritabanına yazılan karşılığı (ör. TALEP_ALINDI)
    SiparisDurumKodu kod();

    // Siparişin geçebileceği bir sonraki durum. Geçiş yoksa IsKuraliException (400) fırlatır.
    SiparisDurumu sonraki();

    // Bu durumdan bir sonrakine geçirmek için elemanın sahip olması gereken yetki. Patron her zaman geçirebilir.
    // Son durumda (sonraki yoksa) null döner.
    Yetki ilerletmeYetkisi();

    // Bu durumdan çıkmak için bütün kalemlerin ölçüsü (dolayısıyla fiyatı) girilmiş olmalı mı? Varsayılan hayır.
    default boolean ilerlemekIcinOlcuGerekir() {
        return false;
    }

    // Bu durumdayken ölçü girilip düzenlenebilir mi? Varsayılan evet; değiştirilemeyen durum bunu ezer (override).
    // "default": arayüzde gövdesi olan metot; sınıflar isterse kendi cevabını verir.
    default boolean olcuDegistirilebilir() {
        return true;
    }

    // Bu durumdayken siparişe kalem eklenip silinebilir mi? Varsayılan hayır: sadece izin veren durumlar evet der.
    // (Varsayılanın "hayır" olması bilinçli: Sprint 6'da eklenecek yeni durumlar yanlışlıkla izin vermesin.)
    default boolean kalemDegistirilebilir() {
        return false;
    }

}
