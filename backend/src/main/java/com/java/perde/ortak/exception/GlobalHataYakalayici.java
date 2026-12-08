package com.java.perde.ortak.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalHataYakalayici {

    @ExceptionHandler
    public ResponseEntity<HataCevabi> kayitBulunmadi(KayitBulunamadiException hata){
        String mesaj = hata.getMessage();
        HataCevabi cevabi = new HataCevabi(Instant.now(), HttpStatus.NOT_FOUND.value(),mesaj,null);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(cevabi);

    }

    @ExceptionHandler
    public ResponseEntity<HataCevabi> isKuralleri(IsKuraliException hata){
        String mesaj = hata.getMessage();
        HataCevabi cevabi = new HataCevabi(Instant.now(), HttpStatus.BAD_REQUEST.value(),mesaj,null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(cevabi);
    }

    @ExceptionHandler
    public ResponseEntity<HataCevabi> validHatalari (MethodArgumentNotValidException hata){
        Map<String,String> hatalar = new HashMap<String,String>();
        List<FieldError> fieldErrors = hata.getBindingResult().getFieldErrors();
        for( FieldError ad : fieldErrors){
            hatalar.put(ad.getField(),ad.getDefaultMessage());
        }
        HataCevabi cevap = new HataCevabi(Instant.now(),HttpStatus.BAD_REQUEST.value(),"Doğrulama hatası",hatalar);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(cevap);
    }

    @ExceptionHandler
    public ResponseEntity<HataCevabi> gecersizGiris(GecersizGirisException hata){
        HataCevabi cevap = new HataCevabi(Instant.now(), HttpStatus.UNAUTHORIZED.value(), hata.getMessage(), null);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(cevap);
    }

}
