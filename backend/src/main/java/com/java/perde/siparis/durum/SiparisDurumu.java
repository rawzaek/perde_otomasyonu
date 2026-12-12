package com.java.perde.siparis.durum;

import com.java.perde.siparis.enums.SiparisDurumKodu;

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

}
