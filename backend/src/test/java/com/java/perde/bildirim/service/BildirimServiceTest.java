package com.java.perde.bildirim.service;

import com.java.perde.bildirim.entity.Bildirim;
import com.java.perde.bildirim.repository.BildirimRepository;
import com.java.perde.bildirim.service.impl.BildirimServiceImpl;
import com.java.perde.ortak.exception.KayitBulunamadiException;
import com.java.perde.siparis.entity.Siparis;
import com.java.perde.siparis.enums.SiparisDurumKodu;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Bildirim listesi: kim hangi siparişi açabilir, başkasının bildirimi okundu yapılabilir mi? */
class BildirimServiceTest {

    private final BildirimRepository repository = mock(BildirimRepository.class);
    private final BildirimService servis = new BildirimServiceImpl(repository, mock(ApplicationEventPublisher.class));

    @Test
    void acilamayanSipariseBaglantiVerilmez() {
        bildirimlerOlsun(SiparisDurumKodu.TESLIM_EDILDI, 1);

        assertEquals(42L, siparisId("PATRON"));
        assertNull(siparisId("ELEMAN")); // Eleman teslim edilmiş siparişi göremez
        assertNull(siparisId("TERZI"));  // Terzinin sipariş sayfası yok

        bildirimlerOlsun(SiparisDurumKodu.HAZIRLANIYOR, 1);
        assertEquals(42L, siparisId("ELEMAN"));
    }

    @Test
    void sayfaDolduysaDevamiVardir() {
        bildirimlerOlsun(SiparisDurumKodu.HAZIRLANIYOR, 19);
        assertFalse(servis.listele(1L, "PATRON", null).devamiVar());

        bildirimlerOlsun(SiparisDurumKodu.HAZIRLANIYOR, 20);
        assertTrue(servis.listele(1L, "PATRON", null).devamiVar());
    }

    @Test
    void baskasininBildirimiOkunduYapilamaz() {
        Bildirim bildirim = new Bildirim();
        when(repository.findByIdAndAliciId(9L, 1L)).thenReturn(Optional.of(bildirim));

        servis.okunduYap(1L, 9L);

        assertTrue(bildirim.isOkundu());
        assertThrows(KayitBulunamadiException.class, () -> servis.okunduYap(2L, 9L));
    }

    private Long siparisId(String rol) {
        return servis.listele(1L, rol, null).bildirimler().get(0).siparisId();
    }

    private void bildirimlerOlsun(SiparisDurumKodu durum, int adet) {
        Siparis siparis = new Siparis();
        ReflectionTestUtils.setField(siparis, "id", 42L); // id'yi normalde veritabanı verir
        siparis.setDurum(durum);
        Bildirim bildirim = new Bildirim();
        bildirim.setSiparis(siparis);
        when(repository.findByAliciIdAndIdLessThanOrderByIdDesc(eq(1L), anyLong(), any()))
                .thenReturn(Collections.nCopies(adet, bildirim));
    }

}
