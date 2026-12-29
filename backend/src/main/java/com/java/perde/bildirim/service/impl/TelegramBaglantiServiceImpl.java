package com.java.perde.bildirim.service.impl;

import com.java.perde.bildirim.dto.response.TelegramBaglantisiResponse;
import com.java.perde.bildirim.dto.response.TelegramDurumuResponse;
import com.java.perde.bildirim.entity.TelegramBaglantiKodu;
import com.java.perde.bildirim.mesaj.TelegramBotu;
import com.java.perde.bildirim.repository.TelegramBaglantiKoduRepository;
import com.java.perde.bildirim.service.TelegramBaglantiService;
import com.java.perde.uyelik.entity.Musteri;
import com.java.perde.uyelik.service.MusteriService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

/**
 * Telegram botu kişiye telefon numarasıyla yazamaz, önce kişinin bota yazması gerekir. Bu yüzden müşteriye içinde
 * kod olan bir bağlantı gönderilir; "Başlat"a basınca Telegram bu kodu bota iletir ve müşteri tanınır.
 */
@Service
@RequiredArgsConstructor
public class TelegramBaglantiServiceImpl implements TelegramBaglantiService {

    private static final Duration GECERLILIK = Duration.ofHours(48);

    private final SecureRandom rastgele = new SecureRandom(); // Kod tahmin edilemesin diye (Random yetmez)

    private final TelegramBaglantiKoduRepository kodRepository;
    private final MusteriService musteriService;
    private final TelegramBotu telegramBotu;

    @Override
    @Transactional(readOnly = true)
    public TelegramDurumuResponse durum(Long dukkanId, Long musteriId) {
        Musteri musteri = musteriService.dukkaninMusterisiniGetir(dukkanId, musteriId);
        return new TelegramDurumuResponse(telegramBotu.hazir(), musteri.getTelegramSohbetId() != null);
    }

    @Override
    @Transactional
    public TelegramBaglantisiResponse olustur(Long dukkanId, Long musteriId) {
        Musteri musteri = musteriService.dukkaninMusterisiniGetir(dukkanId, musteriId);
        String botAdi = telegramBotu.kullaniciAdi(); // Bot açık değilse ya da ulaşılamıyorsa burada 400 döner
        kodRepository.deleteByMusteriId(musteriId);

        TelegramBaglantiKodu kod = new TelegramBaglantiKodu();
        kod.setKod(kodUret());
        kod.setMusteri(musteri);
        kod.setGecerlilikBitisi(Instant.now().plus(GECERLILIK));
        kodRepository.save(kod);
        return new TelegramBaglantisiResponse("https://t.me/" + botAdi + "?start=" + kod.getKod(),
                kod.getGecerlilikBitisi());
    }

    @Override
    @Transactional
    public void kaldir(Long dukkanId, Long musteriId) {
        Musteri musteri = musteriService.dukkaninMusterisiniGetir(dukkanId, musteriId);
        musteri.setTelegramSohbetId(null); // save çağrılmaz: Hibernate işlem sonunda kendisi günceller
        kodRepository.deleteByMusteriId(musteriId);
    }

    @Override
    @Transactional
    public Optional<String> kodlaBagla(String kod, long sohbetId) {
        Optional<TelegramBaglantiKodu> bulunan = kodRepository.findByKod(kod);
        if (bulunan.isEmpty() || Instant.now().isAfter(bulunan.get().getGecerlilikBitisi())) {
            return Optional.empty();
        }
        Musteri musteri = bulunan.get().getMusteri();
        musteri.setTelegramSohbetId(sohbetId);
        kodRepository.delete(bulunan.get()); // Tek kullanımlık
        return Optional.of(musteri.getDukkan().getAd());
    }

    // 24 rastgele bayt, adreste sorun çıkarmayan harflerle (A-Z a-z 0-9 _ -) 32 karakter olur
    private String kodUret() {
        byte[] baytlar = new byte[24];
        rastgele.nextBytes(baytlar);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(baytlar);
    }

}
