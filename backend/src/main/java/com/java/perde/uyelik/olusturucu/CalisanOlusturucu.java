package com.java.perde.uyelik.olusturucu;

import com.java.perde.ortak.exception.IsKuraliException;
import com.java.perde.uyelik.dto.request.KayitBilgileri;
import com.java.perde.uyelik.entity.Calisan;
import com.java.perde.uyelik.repository.CalisanRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Factory Method deseni: kaydın ortak adımları burada, hangi nesnenin oluşturulacağı alt sınıflardadır.
 * Yeni bir çalışan rolü gelirse yeni bir alt sınıf yazılır, bu sınıf değişmez.
 *
 * @param <I> kayıt isteğinin türü (örneğin KatilRequest)
 * @param <C> oluşturulan çalışanın türü (örneğin Eleman)
 */
public abstract class CalisanOlusturucu<I extends KayitBilgileri, C extends Calisan> {

    private final CalisanRepository calisanRepository;
    private final PasswordEncoder passwordEncoder;

    protected CalisanOlusturucu(CalisanRepository calisanRepository, PasswordEncoder passwordEncoder) {
        this.calisanRepository = calisanRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Factory method: her alt sınıf kendi nesnesini oluşturur ve yalnız o role özel alanları doldurur.
    protected abstract C calisanOlustur(I istek);

    // Her rolde aynı olan kayıt adımları. Servisin @Transactional metodu içinden çağrılmalıdır:
    // sonraki bir adımda hata olursa alt sınıfın yaptığı kayıtlar da geri alınır.
    public C kaydet(I istek) {
        epostaKontrolEt(istek.eposta());

        C calisan = calisanOlustur(istek); // Patron mu, eleman mı, terzi mi: kararı alt sınıf verir
        calisan.setAd(istek.ad());
        calisan.setSoyad(istek.soyad());
        calisan.setTelefon(istek.telefon());
        calisan.setEposta(istek.eposta());
        calisan.setSifreHash(passwordEncoder.encode(istek.sifre())); // Şifre düz değil, hash'i saklanır
        calisanRepository.save(calisan);

        return calisan;
    }

    // Patron, eleman ve terzi aynı tabloda (calisan) e-postayla ayrılır; e-posta tüm rollerde benzersizdir.
    private void epostaKontrolEt(String eposta) {
        if (calisanRepository.existsByEposta(eposta)) {
            throw new IsKuraliException("Bu e-posta adresiyle zaten bir kayıt var");
        }
    }

}
