package com.java.perde.odeme.dto.request;

import com.java.perde.odeme.enums.OdemeYontemi;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Taksit tahsilatı. Tutar istekte yok: taksitin kendi tutarı tahsil edilir. */
public record TaksitTahsilatRequest(

        @NotNull(message = "Ödeme yöntemi boş olamaz")
        OdemeYontemi yontem,

        @Size(max = 200, message = "Açıklama en fazla 200 karakter olabilir")
        String aciklama

) {
}
