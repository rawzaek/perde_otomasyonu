package com.java.perde.katalog.dto.response;

/** Bir fotoğrafın türü (ör. image/jpeg) ve dosyanın kendisi. */
public record GorselIcerigi(String icerikTuru, byte[] veri) {
}
