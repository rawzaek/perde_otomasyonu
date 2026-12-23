package com.java.perde.katalog.service.impl;

import com.java.perde.katalog.dto.response.GorselIcerigi;
import com.java.perde.katalog.entity.KatalogGorseli;
import com.java.perde.katalog.entity.KatalogKalemi;
import com.java.perde.katalog.enums.GorselBoyutu;
import com.java.perde.katalog.repository.KatalogGorseliRepository;
import com.java.perde.katalog.service.KatalogGorseliService;
import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Locale;

/**
 * Katalog fotoğraflarının ortak iş mantığı. Adımlar burada bir kez yazılır; türe göre değişen iki parçayı
 * (kalemi bulma, boş kayıt açma) alt sınıflar doldurur (Template Method).
 * Fotoğrafı arayüz küçültür; burada gerçekten resim ve küçük olduğu denetlenir.
 */
@RequiredArgsConstructor
public abstract class KatalogGorseliServiceImpl<K extends KatalogKalemi, G extends KatalogGorseli<K>>
        implements KatalogGorseliService<K> {

    // Uzun kenarın en fazla piksel sayısı
    private static final int BUYUK_EN_FAZLA = 1200;
    private static final int KUCUK_EN_FAZLA = 400;

    private final KatalogGorseliRepository<G> gorselRepository;

    // Dükkanın kalemini getirir; yoksa ya da başka dükkanınsa "bulunamadı" hatası verir.
    protected abstract K dukkaninKaleminiGetir(Long dukkanId, Long kalemId);

    protected abstract G yeniGorsel();

    @Override
    @Transactional
    public void kaydet(Long dukkanId, Long kalemId, byte[] buyuk, byte[] kucuk) {
        K kalem = dukkaninKaleminiGetir(dukkanId, kalemId);
        String icerikTuru = resmiDenetle(buyuk, BUYUK_EN_FAZLA);
        // Tek tür sütunu olduğu için iki dosya aynı türde olmalı
        if (!icerikTuru.equals(resmiDenetle(kucuk, KUCUK_EN_FAZLA))) {
            throw new IsKuraliException("Fotoğrafın büyük ve küçük hâli aynı türde olmalı");
        }

        G gorsel = gorselRepository.kaleminGorseli(kalemId).orElseGet(this::yeniGorsel);
        gorsel.setKalem(kalem);
        gorsel.setIcerikTuru(icerikTuru);
        gorsel.setBuyuk(buyuk);
        gorsel.setKucuk(kucuk);
        gorselRepository.save(gorsel);
    }

    @Override
    @Transactional(readOnly = true)
    public GorselIcerigi getir(Long dukkanId, Long kalemId, GorselBoyutu boyut) {
        return (boyut == GorselBoyutu.BUYUK
                ? gorselRepository.buyukGorsel(dukkanId, kalemId)
                : gorselRepository.kucukGorsel(dukkanId, kalemId))
                .orElseThrow(() -> new KayitBulunamadiException("Fotoğraf bulunamadı"));
    }

    @Override
    @Transactional
    public void sil(Long dukkanId, Long kalemId) {
        dukkaninKaleminiGetir(dukkanId, kalemId); // Başka dükkanın kalemiyse burada durur
        gorselRepository.kaleminGorseli(kalemId).ifPresent(gorselRepository::delete);
    }

    /**
     * Dosyanın uzantısına ya da bildirilen türüne güvenilmez, içeriği okunur. Türünü döner (image/jpeg, image/png).
     * Piksel sayısına resim açılmadan önce bakılır; dosyası küçük ama açılınca çok büyüyen resimler belleği doldurmasın.
     */
    private String resmiDenetle(byte[] dosya, int enFazlaKenar) {
        try (ImageInputStream akis = ImageIO.createImageInputStream(new ByteArrayInputStream(dosya))) {
            Iterator<ImageReader> okuyucular = ImageIO.getImageReaders(akis);
            if (!okuyucular.hasNext()) {
                throw gecersizResim();
            }
            ImageReader okuyucu = okuyucular.next();
            try {
                String tur = okuyucu.getFormatName().toLowerCase(Locale.ROOT);
                if (!tur.equals("jpeg") && !tur.equals("png")) {
                    throw gecersizResim();
                }
                okuyucu.setInput(akis);
                if (Math.max(okuyucu.getWidth(0), okuyucu.getHeight(0)) > enFazlaKenar) {
                    throw new IsKuraliException("Fotoğraf en fazla " + enFazlaKenar + " piksel olabilir");
                }
                okuyucu.read(0); // Yarım ya da bozuk dosya burada hata verir
                return "image/" + tur;
            } finally {
                okuyucu.dispose();
            }
        } catch (IOException | IllegalArgumentException | IndexOutOfBoundsException hata) {
            throw gecersizResim();
        }
    }

    private static IsKuraliException gecersizResim() {
        return new IsKuraliException("Dosya geçerli bir JPG ya da PNG fotoğraf değil");
    }

}
