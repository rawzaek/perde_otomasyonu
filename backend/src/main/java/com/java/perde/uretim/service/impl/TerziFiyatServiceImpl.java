package com.java.perde.uretim.service.impl;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.uretim.dto.request.TerziFiyatKalemiRequest;
import com.java.perde.uretim.dto.response.DukkanTerzisiResponse;
import com.java.perde.uretim.dto.response.TerziFiyatKalemiResponse;
import com.java.perde.uretim.dto.response.TerziFiyatListesiResponse;
import com.java.perde.uretim.entity.TerziFiyatKalemi;
import com.java.perde.uretim.entity.TerziFiyatListesi;
import com.java.perde.uretim.mapper.TerziFiyatMapper;
import com.java.perde.uretim.repository.TerziFiyatKalemiRepository;
import com.java.perde.uretim.repository.TerziFiyatListesiRepository;
import com.java.perde.uretim.service.TerziFiyatService;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Terzi;
import com.java.perde.uyelik.service.TerziDukkanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Terzi fiyat listesi iş mantığı. Liste değiştiren her metot önce terziyi kilitler;
 * aynı terzinin aynı anda gelen istekleri sırayla işlenir.
 */
@Service
@RequiredArgsConstructor
public class TerziFiyatServiceImpl implements TerziFiyatService {

    private final TerziFiyatListesiRepository listeRepository;
    private final TerziFiyatKalemiRepository kalemRepository;
    private final TerziFiyatMapper fiyatMapper;
    // Üyelik modülünün servisi: terzi hangi dükkanlara bağlı
    private final TerziDukkanService terziDukkanService;

    @Override
    @Transactional(readOnly = true)
    public List<TerziFiyatListesiResponse> listelerim(Long terziId) {
        // Anahtar dükkan id'si; ana listeninki null (HashMap null anahtara izin verir)
        Map<Long, TerziFiyatListesi> listeler = new HashMap<>();
        for (TerziFiyatListesi liste : listeRepository.findByTerziId(terziId)) {
            listeler.put(liste.getDukkan() == null ? null : liste.getDukkan().getId(), liste);
        }
        List<TerziFiyatListesiResponse> sonuc = new ArrayList<>();
        sonuc.add(new TerziFiyatListesiResponse(null, null, fiyatMapper.kalemler(listeler.get(null))));
        for (Dukkan dukkan : terziDukkanService.terzininDukkanlari(terziId)) {
            sonuc.add(listeCevabi(dukkan, listeler.get(dukkan.getId())));
        }
        return sonuc;
    }

    @Override
    @Transactional
    public TerziFiyatKalemiResponse kalemEkle(Long terziId, Long dukkanId, TerziFiyatKalemiRequest istek) {
        Terzi terzi = terziyiKilitle(terziId);
        Dukkan dukkan = dukkanId == null ? null : terziDukkanService.terzininDukkaniniGetir(terziId, dukkanId);
        TerziFiyatListesi liste = listeBul(terziId, dukkanId).orElseGet(() -> listeAc(terzi, dukkan));
        if (kalemRepository.existsByListeIdAndAd(liste.getId(), istek.ad().trim())) {
            throw ayniAdVar();
        }
        TerziFiyatKalemi kalem = new TerziFiyatKalemi();
        kalem.setListe(liste);
        fiyatMapper.kalemeYaz(kalem, istek);
        return fiyatMapper.kalemCevabi(kalemRepository.save(kalem));
    }

    @Override
    @Transactional
    public TerziFiyatKalemiResponse kalemGuncelle(Long terziId, Long kalemId, TerziFiyatKalemiRequest istek) {
        terziyiKilitle(terziId);
        TerziFiyatKalemi kalem = kalemBul(terziId, kalemId);
        if (kalemRepository.existsByListeIdAndAdAndIdNot(kalem.getListe().getId(), istek.ad().trim(), kalemId)) {
            throw ayniAdVar();
        }
        fiyatMapper.kalemeYaz(kalem, istek); // save çağrılmaz: Hibernate işlem sonunda kendisi günceller
        return fiyatMapper.kalemCevabi(kalem);
    }

    @Override
    @Transactional
    public void kalemSil(Long terziId, Long kalemId) {
        terziyiKilitle(terziId);
        kalemRepository.delete(kalemBul(terziId, kalemId));
    }

    @Override
    @Transactional
    public TerziFiyatListesiResponse anaListedenKopyala(Long terziId, Long dukkanId) {
        terziyiKilitle(terziId);
        Dukkan dukkan = terziDukkanService.terzininDukkaniniGetir(terziId, dukkanId);
        TerziFiyatListesi ana = listeBul(terziId, null)
                .filter(l -> !l.getKalemler().isEmpty())
                .orElseThrow(() -> new IsKuraliException("Ana fiyat listeniz boş, önce ona fiyat ekleyin"));
        return listeCevabi(dukkan, dukkanaKopyala(ana, dukkan));
    }

    @Override
    @Transactional
    public void yeniDukkanaKopyala(Long terziId, Long dukkanId) {
        terziyiKilitle(terziId);
        Dukkan dukkan = terziDukkanService.terzininDukkaniniGetir(terziId, dukkanId);
        listeBul(terziId, null).ifPresent(ana -> dukkanaKopyala(ana, dukkan));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DukkanTerzisiResponse> dukkaninTerzileri(Long dukkanId) {
        Map<Long, TerziFiyatListesi> listeler = new HashMap<>(); // terziId -> bu dükkana özel liste
        for (TerziFiyatListesi liste : listeRepository.findByDukkanId(dukkanId)) {
            listeler.put(liste.getTerzi().getId(), liste);
        }
        return terziDukkanService.dukkaninTerzileri(dukkanId).stream()
                .map(t -> new DukkanTerzisiResponse(t.getId(), t.getAd() + " " + t.getSoyad(), t.getTelefon(),
                        fiyatMapper.kalemler(listeler.get(t.getId()))))
                .toList();
    }

    // ------------------------------------------------------------------ Yardımcılar

    // Dükkanın listesi yoksa ana listenin kopyası olur (Prototype); varsa sadece eksik işler eklenir.
    private TerziFiyatListesi dukkanaKopyala(TerziFiyatListesi ana, Dukkan dukkan) {
        TerziFiyatListesi liste = listeBul(ana.getTerzi().getId(), dukkan.getId()).orElse(null);
        if (liste == null) {
            liste = ana.kopyala();
            liste.setDukkan(dukkan);
            listeRepository.save(liste); // İçindeki kalemler de birlikte kaydedilir
        } else {
            // save çağrılmaz: kayıtlı listede save, birleştirme (merge) yapar ve yeni kalemleri bozar
            liste.eksikleriEkle(ana);
        }
        listeRepository.flush(); // Yeni kalemlerin id'si cevapta görünsün
        return liste;
    }

    private TerziFiyatListesi listeAc(Terzi terzi, Dukkan dukkan) {
        TerziFiyatListesi liste = new TerziFiyatListesi();
        liste.setTerzi(terzi);
        liste.setDukkan(dukkan);
        return listeRepository.save(liste);
    }

    private Optional<TerziFiyatListesi> listeBul(Long terziId, Long dukkanId) {
        return dukkanId == null
                ? listeRepository.findByTerziIdAndDukkanIsNull(terziId)
                : listeRepository.findByTerziIdAndDukkanId(terziId, dukkanId);
    }

    private Terzi terziyiKilitle(Long terziId) {
        return listeRepository.terziyiKilitle(terziId)
                .orElseThrow(() -> new KayitBulunamadiException("Terzi bulunamadı"));
    }

    private TerziFiyatKalemi kalemBul(Long terziId, Long kalemId) {
        return kalemRepository.findByIdAndListeTerziId(kalemId, terziId)
                .orElseThrow(() -> new KayitBulunamadiException("Fiyat bulunamadı"));
    }

    private TerziFiyatListesiResponse listeCevabi(Dukkan dukkan, TerziFiyatListesi liste) {
        return new TerziFiyatListesiResponse(dukkan.getId(), dukkan.getAd(), fiyatMapper.kalemler(liste));
    }

    private static IsKuraliException ayniAdVar() {
        return new IsKuraliException("Bu listede aynı adla bir iş zaten var");
    }

}
