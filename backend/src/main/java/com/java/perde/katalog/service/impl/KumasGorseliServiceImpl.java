package com.java.perde.katalog.service.impl;

import com.java.perde.katalog.entity.Kumas;
import com.java.perde.katalog.entity.KumasGorseli;
import com.java.perde.katalog.repository.KumasGorseliRepository;
import com.java.perde.katalog.service.KumasService;
import org.springframework.stereotype.Service;

/** Kumaş fotoğrafı iş mantığı; ortak adımlar KatalogGorseliServiceImpl'dedir. */
@Service
public class KumasGorseliServiceImpl extends KatalogGorseliServiceImpl<Kumas, KumasGorseli> {

    private final KumasService kumasService;

    public KumasGorseliServiceImpl(KumasGorseliRepository gorselRepository, KumasService kumasService) {
        super(gorselRepository);
        this.kumasService = kumasService;
    }

    @Override
    protected Kumas dukkaninKaleminiGetir(Long dukkanId, Long kalemId) {
        return kumasService.dukkaninKumasiniGetir(dukkanId, kalemId);
    }

    @Override
    protected KumasGorseli yeniGorsel() {
        return new KumasGorseli();
    }

}
