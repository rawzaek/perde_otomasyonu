package com.java.perde.uyelik.olusturucu;

import com.java.perde.uyelik.dto.request.DukkanOlusturRequest;
import com.java.perde.uyelik.entity.Dukkan;
import com.java.perde.uyelik.entity.Patron;
import com.java.perde.uyelik.mapper.PatronMapper;
import com.java.perde.uyelik.repository.CalisanRepository;
import com.java.perde.uyelik.repository.DukkanRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Patron oluşturur: önce yeni dükkanı kaydeder, sonra patronu bu dükkana bağlar. */
@Component
public class PatronOlusturucu extends CalisanOlusturucu<DukkanOlusturRequest, Patron> {

    private final DukkanRepository dukkanRepository;
    private final PatronMapper patronMapper;

    public PatronOlusturucu(CalisanRepository calisanRepository, PasswordEncoder passwordEncoder,
                            DukkanRepository dukkanRepository, PatronMapper patronMapper) {
        super(calisanRepository, passwordEncoder);
        this.dukkanRepository = dukkanRepository;
        this.patronMapper = patronMapper;
    }

    @Override
    protected Patron calisanOlustur(DukkanOlusturRequest istek) {
        Dukkan dukkan = dukkanRepository.save(patronMapper.dukkanOlustur(istek));

        Patron patron = new Patron();
        patron.setDukkan(dukkan);
        return patron;
    }

}
