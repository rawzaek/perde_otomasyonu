package com.java.perde.siparis.enums;

import com.java.perde.uyelik.enums.Yetki;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Müşterinin evine gidilerek yapılan iş. Gidecek elemanda o işin yetkisi de olmalı, yoksa gittiği yerde işlem yapamaz. */
@Getter
@RequiredArgsConstructor
public enum SahaIsiTuru {
    OLCU("ölçü", Yetki.OLCU_GIRME_DUZENLEME),
    MONTAJ("montaj", Yetki.TESLIM_VE_MONTAJ);

    private final String ad;
    private final Yetki gerekenYetki;
}
