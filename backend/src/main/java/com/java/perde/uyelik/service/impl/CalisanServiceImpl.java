package com.java.perde.uyelik.service.impl;

import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.uyelik.dto.response.BenResponse;
import com.java.perde.uyelik.entity.Calisan;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Eleman;
import com.java.perde.uyelik.entity.Patron;
import com.java.perde.uyelik.entity.Terzi;
import com.java.perde.uyelik.enums.Yetki;
import com.java.perde.uyelik.repository.CalisanRepository;
import com.java.perde.uyelik.service.CalisanService;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Çalışan işlemleri. */
@Service
@RequiredArgsConstructor
public class CalisanServiceImpl implements CalisanService {

    private final CalisanRepository calisanRepository;

    @Override
    @Transactional(readOnly = true) // Dükkan ve yetkiler LAZY: işlem içinde okunur
    public BenResponse benimBilgilerim(Long calisanId) {
        Calisan calisan = calisanGetir(calisanId);
        // Rol ve dükkan, çalışanın sınıfından belirlenir (giriş servisindeki gibi)
        String rol;
        Dukkan dukkan;
        List<String> yetkiler;
        if (calisan instanceof Patron patron) {
            rol = "PATRON";
            dukkan = patron.getDukkan();
            yetkiler = List.of(); // Patron her şeyi yapabilir; yetki listesi tutulmaz
        } else if (calisan instanceof Eleman eleman) {
            rol = "ELEMAN";
            dukkan = eleman.getDukkan();
            yetkiler = eleman.getYetkiler().stream().map(Yetki::name).sorted().toList();
        } else if (calisan instanceof Terzi) {
            rol = "TERZI";
            dukkan = null; // Terzi birden çok dükkanla çalışabilir; dükkanları terzi panelinde listelenecek
            yetkiler = List.of();
        } else {
            throw new IllegalStateException("Bilinmeyen çalışan türü: " + calisan.getClass().getSimpleName());
        }
        return new BenResponse(
                calisan.getId(),
                calisan.getAd(),
                calisan.getSoyad(),
                calisan.getEposta(),
                rol,
                dukkan == null ? null : dukkan.getId(),
                dukkan == null ? null : dukkan.getAd(),
                yetkiler
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Calisan calisanGetir(Long calisanId) {
        return calisanRepository.findById(calisanId)
                .orElseThrow(() -> new KayitBulunamadiException("Çalışan bulunamadı"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Patron> dukkaninPatronlari(Long dukkanId) {
        return calisanRepository.dukkaninPatronlari(dukkanId);
    }

    @Override
    @Transactional(readOnly = true)
    public Calisan dukkaninCalisaniniGetir(Long dukkanId, Long calisanId) {
        // unproxy: LAZY bağlantıdan gelmiş vekil nesnenin asıl sınıfı (Patron/Eleman) görülsün; yoksa instanceof şaşar
        Calisan calisan = Hibernate.unproxy(calisanGetir(calisanId), Calisan.class);
        Dukkan dukkan = null;
        if (calisan instanceof Patron patron) {
            dukkan = patron.getDukkan();
        } else if (calisan instanceof Eleman eleman) {
            dukkan = eleman.getDukkan();
        }
        if (dukkan == null || !dukkan.getId().equals(dukkanId)) {
            throw new KayitBulunamadiException("Çalışan bulunamadı");
        }
        return calisan;
    }

}
