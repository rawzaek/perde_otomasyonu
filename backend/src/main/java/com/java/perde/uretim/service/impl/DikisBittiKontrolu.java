package com.java.perde.uretim.service.impl;

import com.java.perde.siparis.service.IlerletmeKontrolu;
import com.java.perde.uretim.repository.DikisTalebiRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Terziye gönderilmiş sipariş, terzi "Tamamlandı" demeden ilerleyemez. Hiç gönderilmemiş siparişe karışmaz. */
@Component
@RequiredArgsConstructor
public class DikisBittiKontrolu implements IlerletmeKontrolu {

    private final DikisTalebiRepository talepRepository;

    @Override
    public Optional<String> engel(Long siparisId) {
        return talepRepository.bitmemisTalep(siparisId).map(t -> "Dikiş bitmeden sipariş ilerletilemez");
    }

}
