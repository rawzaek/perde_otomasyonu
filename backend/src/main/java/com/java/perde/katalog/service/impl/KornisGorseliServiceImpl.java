package com.java.perde.katalog.service.impl;

import com.java.perde.katalog.entity.KornisGorseli;
import com.java.perde.katalog.entity.KornisModeli;
import com.java.perde.katalog.repository.KornisGorseliRepository;
import com.java.perde.katalog.service.KornisModeliService;
import org.springframework.stereotype.Service;

/** Korniş fotoğrafı iş mantığı; ortak adımlar KatalogGorseliServiceImpl'dedir. */
@Service
public class KornisGorseliServiceImpl extends KatalogGorseliServiceImpl<KornisModeli, KornisGorseli> {

    private final KornisModeliService kornisModeliService;

    public KornisGorseliServiceImpl(KornisGorseliRepository gorselRepository, KornisModeliService kornisModeliService) {
        super(gorselRepository);
        this.kornisModeliService = kornisModeliService;
    }

    @Override
    protected KornisModeli dukkaninKaleminiGetir(Long dukkanId, Long kalemId) {
        return kornisModeliService.dukkaninKornisModeliniGetir(dukkanId, kalemId);
    }

    @Override
    protected KornisGorseli yeniGorsel() {
        return new KornisGorseli();
    }

}
