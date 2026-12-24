package com.java.perde.uyelik.service.impl;

import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.uyelik.dto.request.AdresRequest;
import com.java.perde.uyelik.dto.request.MusteriGuncelleRequest;
import com.java.perde.uyelik.dto.request.MusteriKaydiRequest;
import com.java.perde.uyelik.dto.response.MusteriResponse;
import com.java.perde.uyelik.entity.Adres;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Musteri;
import com.java.perde.uyelik.mapper.MusteriMapper;
import com.java.perde.uyelik.repository.AdresRepository;
import com.java.perde.uyelik.repository.DukkanRepository;
import com.java.perde.uyelik.repository.MusteriRepository;
import com.java.perde.uyelik.service.MusteriService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Müşteri iş mantığı. Müşteri ve adresleri tek işlemde kaydedilir: biri başarısız olursa hiçbiri kaydedilmez. */
@Service
@RequiredArgsConstructor
public class MusteriServiceImpl implements MusteriService {

    private final MusteriRepository musteriRepository;
    private final AdresRepository adresRepository;
    private final DukkanRepository dukkanRepository;
    private final MusteriMapper musteriMapper;

    private static final Locale TURKCE = Locale.forLanguageTag("tr");

    @Override
    @Transactional
    public MusteriResponse olustur(Long dukkanId, MusteriKaydiRequest istek) {
        Dukkan dukkan = dukkanRepository.getReferenceById(dukkanId);
        Musteri musteri = musteriRepository.save(musteriMapper.musteriOlustur(istek, dukkan));

        List<Adres> adresler = istek.adresler().stream()
                .map(a -> musteriMapper.adresOlustur(a, musteri))
                .toList();
        adresRepository.saveAll(adresler);

        return musteriMapper.cevabaCevir(musteri, adresler, dukkanId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MusteriResponse> listele(Long dukkanId, String ad, String meslek) {
        String adArama = aramaMetni(ad);
        String meslekArama = aramaMetni(meslek);

        // Adresler tek sorguda okunur ve müşteri id'sine göre gruplanır: müşteri id -> adresleri
        Map<Long, List<Adres>> adreslerMusteriBasina = new HashMap<>();
        for (Adres adres : adresRepository.findByMusteriDukkanIdOrderById(dukkanId)) {
            adreslerMusteriBasina.computeIfAbsent(adres.getMusteri().getId(), k -> new ArrayList<>()).add(adres);
        }

        // Tek dükkanın müşterileri az olduğu için süzme Java'da yapılır
        List<MusteriResponse> sonuc = new ArrayList<>();
        for (Musteri musteri : musteriRepository.findByDukkanIdOrderByAdAscSoyadAsc(dukkanId)) {
            String adSoyad = (musteri.getAd() + " " + musteri.getSoyad()).toLowerCase(TURKCE);
            String musteriMeslegi = musteri.getMeslek() == null ? "" : musteri.getMeslek().toLowerCase(TURKCE);
            if (adArama != null && !adSoyad.contains(adArama)) {
                continue;
            }
            if (meslekArama != null && !musteriMeslegi.contains(meslekArama)) {
                continue;
            }
            List<Adres> adresler = adreslerMusteriBasina.getOrDefault(musteri.getId(), List.of());
            sonuc.add(musteriMapper.cevabaCevir(musteri, adresler, dukkanId));
        }
        return sonuc;
    }

    @Override
    @Transactional(readOnly = true) // Adresler LAZY: işlem içinde okunur
    public MusteriResponse detay(Long dukkanId, Long musteriId) {
        Musteri musteri = dukkaninMusterisiniGetir(dukkanId, musteriId); // Yoksa ya da başka dükkanınsa 404
        return musteriMapper.cevabaCevir(musteri, adresRepository.findByMusteriIdOrderById(musteriId), dukkanId);
    }

    @Override
    @Transactional
    public MusteriResponse guncelle(Long dukkanId, Long musteriId, MusteriGuncelleRequest istek) {
        Musteri musteri = dukkaninMusterisiniGetir(dukkanId, musteriId);
        musteriMapper.musteriGuncelle(musteri, istek); // save çağrılmaz: Hibernate işlem sonunda kendisi günceller
        return musteriMapper.cevabaCevir(musteri, adresRepository.findByMusteriIdOrderById(musteriId), dukkanId);
    }

    @Override
    @Transactional
    public MusteriResponse adresEkle(Long dukkanId, Long musteriId, AdresRequest istek) {
        Musteri musteri = dukkaninMusterisiniGetir(dukkanId, musteriId);
        adresRepository.save(musteriMapper.adresOlustur(istek, musteri));
        return musteriMapper.cevabaCevir(musteri, adresRepository.findByMusteriIdOrderById(musteriId), dukkanId);
    }

    // Boş arama = süzme yok. Türkçe kurallarıyla küçük harf ("AYŞE" ile "ayşe", "İpek" ile "ipek" eşleşsin diye).
    private static String aramaMetni(String deger) {
        return deger == null || deger.isBlank() ? null : deger.trim().toLowerCase(TURKCE);
    }

    @Override
    @Transactional(readOnly = true)
    public Musteri dukkaninMusterisiniGetir(Long dukkanId, Long musteriId) {
        return musteriRepository.findByIdAndDukkanId(musteriId, dukkanId)
                .orElseThrow(() -> new KayitBulunamadiException("Müşteri bulunamadı"));
    }

    @Override
    @Transactional(readOnly = true)
    public Adres musterininAdresiniGetir(Long musteriId, Long adresId) {
        return adresRepository.findByIdAndMusteriId(adresId, musteriId)
                .orElseThrow(() -> new KayitBulunamadiException("Adres bulunamadı"));
    }

}
