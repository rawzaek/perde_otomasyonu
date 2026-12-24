package com.java.perde.uretim.durum;

import com.java.perde.uretim.enums.DikisTalebiDurumKodu;

/**
 * State deseni: dikiş talebinin durumu. Her işlemin o durumda yapılıp yapılamayacağını ve hangi duruma
 * geçileceğini durum sınıfı söyler; yapılamıyorsa IsKuraliException (400) fırlatır.
 */
public interface DikisTalebiDurumu {

    DikisTalebiDurumKodu kod();

    // Terzi işi alır
    DikisTalebiDurumu kabulEt();

    // İşi alan terzi dikişi bitirir
    DikisTalebiDurumu tamamla();

    // Patron talebi geri çeker
    DikisTalebiDurumu geriCek();

    // Sipariş iptal edildi. Hata vermez: bitmemiş talep iptal olur, bitmiş talep olduğu gibi kalır.
    DikisTalebiDurumu siparisIptalEdildi();

}
