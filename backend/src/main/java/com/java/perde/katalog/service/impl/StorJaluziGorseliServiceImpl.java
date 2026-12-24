package com.java.perde.katalog.service.impl;

import com.java.perde.katalog.entity.StorJaluziGorseli;
import com.java.perde.katalog.entity.StorJaluziModeli;
import com.java.perde.katalog.repository.StorJaluziGorseliRepository;
import com.java.perde.katalog.service.StorJaluziModeliService;
import org.springframework.stereotype.Service;

/** Stor/jaluzi fotoğrafı iş mantığı; ortak adımlar KatalogGorseliServiceImpl'dedir. */
@Service
public class StorJaluziGorseliServiceImpl extends KatalogGorseliServiceImpl<StorJaluziModeli, StorJaluziGorseli> {

    private final StorJaluziModeliService storJaluziModeliService;

    public StorJaluziGorseliServiceImpl(StorJaluziGorseliRepository gorselRepository, StorJaluziModeliService storJaluziModeliService) {
        super(gorselRepository);
        this.storJaluziModeliService = storJaluziModeliService;
    }

    @Override
    protected StorJaluziModeli dukkaninKaleminiGetir(Long dukkanId, Long kalemId) {
        return storJaluziModeliService.dukkaninStorJaluziModeliniGetir(dukkanId, kalemId);
    }

    @Override
    protected StorJaluziGorseli yeniGorsel() {
        return new StorJaluziGorseli();
    }

}
