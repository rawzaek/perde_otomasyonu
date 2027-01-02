package com.java.perde.uyelik.dto.request;

/**
 * Bütün kayıt isteklerinde ortak olan bilgiler. Kayıt istekleri bu arayüzü uygular;
 * böylece CalisanOlusturucu hangi rolün kaydı olduğunu bilmeden ortak alanları okuyabilir.
 */
public interface KayitBilgileri {

    String ad();

    String soyad();

    String telefon();

    String eposta();

    String sifre();

}
