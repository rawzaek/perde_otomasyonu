package com.java.perde.uyelik.mapper;

import com.java.perde.uyelik.dto.request.AdresRequest;
import com.java.perde.uyelik.dto.request.MusteriGuncelleRequest;
import com.java.perde.uyelik.dto.request.MusteriKaydiRequest;
import com.java.perde.uyelik.dto.response.AdresResponse;
import com.java.perde.uyelik.dto.response.MusteriResponse;
import com.java.perde.uyelik.entity.Adres;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Musteri;
import org.springframework.stereotype.Component;

import java.util.List;

/** Müşteri ve adres için DTO ile entity arasında dönüşüm yapar; kaydetme servisin işidir. */
@Component
public class MusteriMapper {

    public Musteri musteriOlustur(MusteriKaydiRequest istek, Dukkan dukkan) {
        Musteri musteri = new Musteri();
        musteri.setAd(istek.ad());
        musteri.setSoyad(istek.soyad());
        musteri.setTelefon(istek.telefon());
        musteri.setMeslek(bosuNullYap(istek.meslek()));
        musteri.setDukkan(dukkan);
        return musteri;
    }

    public void musteriGuncelle(Musteri musteri, MusteriGuncelleRequest istek) {
        musteri.setAd(istek.ad());
        musteri.setSoyad(istek.soyad());
        musteri.setTelefon(istek.telefon());
        musteri.setMeslek(bosuNullYap(istek.meslek()));
    }

    public Adres adresOlustur(AdresRequest istek, Musteri musteri) {
        Adres adres = new Adres();
        adres.setMusteri(musteri);
        adres.setBaslik(bosuNullYap(istek.baslik()));
        adres.setIl(istek.il());
        adres.setIlce(istek.ilce());
        adres.setMahalle(bosuNullYap(istek.mahalle()));
        adres.setAcikAdres(istek.acikAdres());
        return adres;
    }

    // Dükkan LAZY olduğu için id dışarıdan verilir (cevap hazırlanırken dükkan yüklenmez).
    public MusteriResponse cevabaCevir(Musteri musteri, List<Adres> adresler, Long dukkanId) {
        List<AdresResponse> adresCevaplari = adresler.stream()
                .map(a -> new AdresResponse(a.getId(), a.getBaslik(), a.getIl(), a.getIlce(), a.getMahalle(), a.getAcikAdres()))
                .toList();
        return new MusteriResponse(
                musteri.getId(),
                musteri.getAd(),
                musteri.getSoyad(),
                musteri.getTelefon(),
                musteri.getMeslek(),
                gorunenAd(musteri),
                dukkanId,
                adresCevaplari,
                musteri.getTelegramSohbetId() != null
        );
    }

    // Meslek varsa "Doktor Ayşe", yoksa "Ayşe Yılmaz".
    private String gorunenAd(Musteri musteri) {
        if (musteri.getMeslek() == null) {
            return musteri.getAd() + " " + musteri.getSoyad();
        }
        return musteri.getMeslek() + " " + musteri.getAd();
    }

    // Boş ya da sadece boşluktan oluşan değer veritabanına null olarak yazılır; baştaki/sondaki boşluklar silinir.
    private String bosuNullYap(String deger) {
        if (deger == null || deger.isBlank()) {
            return null;
        }
        return deger.trim();
    }

}
