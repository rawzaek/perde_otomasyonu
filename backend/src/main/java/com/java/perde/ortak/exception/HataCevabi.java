package com.java.perde.ortak.exception;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.Map;

@Getter
@AllArgsConstructor
public class HataCevabi {

    private final Instant zaman;
    private final int durum;
    private final String mesaj;
    private final Map<String,String> alanHatalari;

}
