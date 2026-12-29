package com.java.perde.ortak.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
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

    // JSON bozuksa ya da geçersiz bir değer varsa (ör. olmayan bir enum adı) gövde okunamaz.
    @ExceptionHandler
    public ResponseEntity<HataCevabi> okunamayanGovde(HttpMessageNotReadableException hata){
        return hataCevabi(HttpStatus.BAD_REQUEST, "İstek gövdesi okunamadı ya da geçersiz bir değer içeriyor");
    }

    // Dosya application.properties'teki sınırı aştığında.
    @ExceptionHandler
    public ResponseEntity<HataCevabi> dosyaCokBuyuk(MaxUploadSizeExceededException hata){
        return hataCevabi(HttpStatus.CONTENT_TOO_LARGE, "Dosya çok büyük, en fazla 2 MB olabilir");
    }

    // Beklenen dosyalardan biri istekte yoksa.
    @ExceptionHandler
    public ResponseEntity<HataCevabi> eksikDosya(MissingServletRequestPartException hata){
        return hataCevabi(HttpStatus.BAD_REQUEST, "İstekte eksik dosya var: " + hata.getRequestPartName());
    }

    // İki kişi aynı kaydı aynı anda değiştirdi; ikincisinin eski bilgiyle yazmasına izin verilmedi (@Version).
    @ExceptionHandler
    public ResponseEntity<HataCevabi> ayniAndaDegisti(OptimisticLockingFailureException hata){
        return hataCevabi(HttpStatus.BAD_REQUEST, "Kayıt bu arada değişti, sayfayı yenileyip tekrar deneyin");
    }

    // @PreAuthorize kuralı sağlanmadığında fırlatılır. Aşağıdaki genel yakalayıcı bunu 500'e çevirmesin diye ayrıca yakalanır.
    @ExceptionHandler
    public ResponseEntity<HataCevabi> yetkisizIslem(AccessDeniedException hata){
        return hataCevabi(HttpStatus.FORBIDDEN, "Bu işlem için yetkiniz yok");
    }

    // Var olmayan bir adres istendiğinde.
    @ExceptionHandler
    public ResponseEntity<HataCevabi> adresBulunamadi(NoResourceFoundException hata){
        return hataCevabi(HttpStatus.NOT_FOUND, "Adres bulunamadı");
    }

    // Adres var ama yanlış HTTP metoduyla çağrılmış (ör. POST yerine GET).
    @ExceptionHandler
    public ResponseEntity<HataCevabi> metotDesteklenmiyor(HttpRequestMethodNotSupportedException hata){
        return hataCevabi(HttpStatus.METHOD_NOT_ALLOWED, "Bu adres bu HTTP metodunu desteklemiyor");
    }

    // Diğer tüm beklenmeyen hatalar. Ayrıntı dışarıya verilmez, sadece sunucu günlüğüne yazılır.
    // Adres ya da sorgu parametresi yanlış tipte geldiğinde (ör. /api/siparisler/abc ya da ?durum=YANLIS). 500 değil 400.
    @ExceptionHandler
    public ResponseEntity<HataCevabi> yanlisParametre(MethodArgumentTypeMismatchException hata){
        return hataCevabi(HttpStatus.BAD_REQUEST, "Geçersiz değer: " + hata.getName() + " = " + hata.getValue());
    }

    @ExceptionHandler
    public ResponseEntity<HataCevabi> beklenmeyenHata(Exception hata){
        log.error("Beklenmeyen hata", hata);
        return hataCevabi(HttpStatus.INTERNAL_SERVER_ERROR, "Beklenmeyen bir hata oluştu");
    }

    private ResponseEntity<HataCevabi> hataCevabi(HttpStatus durum, String mesaj){
        HataCevabi cevap = new HataCevabi(Instant.now(), durum.value(), mesaj, null);
        return ResponseEntity.status(durum).body(cevap);
    }

}
