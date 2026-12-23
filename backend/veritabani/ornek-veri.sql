-- Örnek veri: bir dükkan, çalışanları, müşterileri, siparişleri, ödemeleri, taksitleri, giderleri ve maaşları.
-- Önce tablolar oluşmuş olmalı (uygulamayı bir kez çalıştırın ya da tablolar.sql'i çalıştırın).
-- pgAdmin'de perdeci_db > Query Tool içinde açıp çalıştırabilirsiniz. İkinci kez çalıştırılırsa hiçbir şey eklemez.
--
-- Giriş bilgileri (şifre hepsinde: 12345678)
--   patron@ornek.com   patron
--   usta@ornek.com     eleman: ölçü, teslim, sipariş görüntüleme
--   kasa@ornek.com     eleman: sipariş açma, ödeme alma, taksit uygulama ve tahsilatı

DO $$
DECLARE
    -- 12345678 şifresinin BCrypt özeti
    v_sifre   CONSTANT varchar := '$2a$10$wIqYOSFtmphPsgVclvS0W.X332gUDHWTBl03CkDH0pZ1QGEAH3EJ.';
    v_bu_ay   CONSTANT date := date_trunc('month', current_date);
    v_dukkan  bigint;
    v_patron  bigint;
    v_usta    bigint;
    v_kasa    bigint;
    v_tedarik bigint;
    v_tul     bigint;
    v_kornis  bigint;
    v_kumas   bigint;
    v_model   bigint;
    v_musteri bigint;
    v_adres   bigint;
    v_siparis bigint;
    v_kalem   bigint;
    v_plan    bigint;
    v_taksit  bigint;
    v_davet   bigint;
BEGIN
    IF EXISTS (SELECT 1 FROM calisan WHERE eposta = 'patron@ornek.com') THEN
        RAISE NOTICE 'Örnek veri zaten yüklü, bir şey eklenmedi.';
        RETURN;
    END IF;

    -- ---------------------------------------------------------------- Dükkan ve çalışanlar
    INSERT INTO dukkan (ad, telefon, adres, kapora_orani, iban, iban_sahibi, olusturulma_zamani, guncellenme_zamani)
    VALUES ('Örnek Perde', '0212 000 00 00', 'Örnek Mah. Perde Sok. No: 1', 30, 'TR330006100519786457841326', 'Örnek Perde', now(), now())
    RETURNING id INTO v_dukkan;

    -- Kişiler dört tabloya dağılır (JOINED): kullanici > calisan > patron / eleman. Hepsinde aynı id kullanılır.
    INSERT INTO kullanici (ad, soyad, telefon, olusturulma_zamani, guncellenme_zamani)
    VALUES ('Zeynep', 'Demir', '0530 000 00 01', now(), now()) RETURNING id INTO v_patron;
    INSERT INTO calisan (id, eposta, sifre_hash) VALUES (v_patron, 'patron@ornek.com', v_sifre);
    INSERT INTO patron (id, dukkan_id) VALUES (v_patron, v_dukkan);

    INSERT INTO kullanici (ad, soyad, telefon, olusturulma_zamani, guncellenme_zamani)
    VALUES ('Mehmet', 'Usta', '0530 000 00 02', now(), now()) RETURNING id INTO v_usta;
    INSERT INTO calisan (id, eposta, sifre_hash) VALUES (v_usta, 'usta@ornek.com', v_sifre);
    INSERT INTO eleman (id, dukkan_id) VALUES (v_usta, v_dukkan);
    INSERT INTO eleman_yetki (eleman_id, yetki)
    VALUES (v_usta, 'SIPARIS_GORUNTULEME'), (v_usta, 'OLCU_GIRME_DUZENLEME'), (v_usta, 'TESLIM_VE_MONTAJ');

    INSERT INTO kullanici (ad, soyad, telefon, olusturulma_zamani, guncellenme_zamani)
    VALUES ('Elif', 'Kaya', '0530 000 00 03', now(), now()) RETURNING id INTO v_kasa;
    INSERT INTO calisan (id, eposta, sifre_hash) VALUES (v_kasa, 'kasa@ornek.com', v_sifre);
    INSERT INTO eleman (id, dukkan_id) VALUES (v_kasa, v_dukkan);
    INSERT INTO eleman_yetki (eleman_id, yetki)
    VALUES (v_kasa, 'SIPARIS_OLUSTURMA'), (v_kasa, 'SIPARIS_GORUNTULEME'), (v_kasa, 'ODEME_ALMA'),
           (v_kasa, 'TAKSIT_SECENEGI_UYGULAMA'), (v_kasa, 'TAKSIT_TAHSILATI');

    -- Davet kodları: biri geçerli, biri iptal edilmiş
    INSERT INTO davet_kodu (kod, tur, dukkan_id, gecerlilik_bitisi, kullanildi, iptal_edildi, olusturulma_zamani, guncellenme_zamani)
    VALUES ('RNEKELMN', 'ELEMAN', v_dukkan, now() + INTERVAL '2 days', false, false, now(), now()) RETURNING id INTO v_davet;
    INSERT INTO davet_kodu_yetki (davet_kodu_id, yetki) VALUES (v_davet, 'SIPARIS_GORUNTULEME');
    INSERT INTO davet_kodu (kod, tur, dukkan_id, gecerlilik_bitisi, kullanildi, iptal_edildi, olusturulma_zamani, guncellenme_zamani)
    VALUES ('RNEKTERZ', 'TERZI', v_dukkan, now() + INTERVAL '2 days', false, true, now(), now());

    -- ---------------------------------------------------------------- Katalog
    INSERT INTO tedarikci (ad, telefon, dukkan_id, olusturulma_zamani, guncellenme_zamani)
    VALUES ('Bursa Tekstil', '0224 000 00 00', v_dukkan, now(), now()) RETURNING id INTO v_tedarik;
    INSERT INTO urun_turu (ad, aile, dukkan_id, olusturulma_zamani, guncellenme_zamani)
    VALUES ('Tül', 'KUMASLI', v_dukkan, now(), now()) RETURNING id INTO v_tul;
    INSERT INTO urun_turu (ad, aile, dukkan_id, olusturulma_zamani, guncellenme_zamani)
    VALUES ('Korniş', 'METRELIK', v_dukkan, now(), now()) RETURNING id INTO v_kornis;
    INSERT INTO kumas (kod, ad, fiyat, tedarikci_id, dukkan_id, olusturulma_zamani, guncellenme_zamani)
    VALUES ('TL-01', 'Keten tül', 200, v_tedarik, v_dukkan, now(), now()) RETURNING id INTO v_kumas;
    INSERT INTO kornis_modeli (kod, ad, fiyat, tedarikci_id, dukkan_id, olusturulma_zamani, guncellenme_zamani)
    VALUES ('KR-01', 'Rustik korniş', 150, v_tedarik, v_dukkan, now(), now()) RETURNING id INTO v_model;
    INSERT INTO dahili_fiyat_kalemi (ad, birim_fiyat, hesap_birimi, dukkan_id, olusturulma_zamani, guncellenme_zamani)
    VALUES ('Dikiş', 50, 'METRE', v_dukkan, now(), now());
    INSERT INTO kar_kurali (urun_turu_id, birim, tutar, dukkan_id, olusturulma_zamani, guncellenme_zamani)
    VALUES (v_tul, 'METRE', 100, v_dukkan, now(), now()), (v_kornis, 'METRE', 50, v_dukkan, now(), now());

    INSERT INTO taksit_secenegi (ad, taksit_sayisi, vade_farki_orani, aktif, dukkan_id, olusturulma_zamani, guncellenme_zamani)
    VALUES ('3 taksit, vade farksız', 3, 0, true, v_dukkan, now(), now()),
           ('6 taksit, %10 vade farkı', 6, 10, true, v_dukkan, now(), now()),
           ('12 taksit (eski kampanya)', 12, 5, false, v_dukkan, now(), now());

    -- ---------------------------------------------------------------- 1. sipariş: teslim edildi, taksitli
    -- Tül 4 m x 2,5 pile = 10 m kumaş -> alış 2000, dikiş 500, kâr 1000, toplam 3500
    INSERT INTO kullanici (ad, soyad, telefon, olusturulma_zamani, guncellenme_zamani)
    VALUES ('Ayşe', 'Yılmaz', '0532 000 00 01', now(), now()) RETURNING id INTO v_musteri;
    INSERT INTO musteri (id, meslek, dukkan_id) VALUES (v_musteri, 'Öğretmen', v_dukkan);
    INSERT INTO adres (baslik, il, ilce, mahalle, acik_adres, musteri_id, olusturulma_zamani, guncellenme_zamani)
    VALUES ('Ev', 'İstanbul', 'Kadıköy', 'Moda', 'Örnek Sok. No: 5 D: 3', v_musteri, now(), now()) RETURNING id INTO v_adres;
    INSERT INTO siparis (durum, tahmini_ucret, adres_id, dukkan_id, musteri_id, olcuyu_alan_id, olusturulma_zamani, guncellenme_zamani)
    VALUES ('TESLIM_EDILDI', 3500, v_adres, v_dukkan, v_musteri, v_usta, v_bu_ay - INTERVAL '2 months', now()) RETURNING id INTO v_siparis;
    INSERT INTO siparis_kalemi (oda_adi, alis_fiyati, iscilik_ucreti, kar_tutari, satis_fiyati, siparis_id, urun_turu_id, olusturulma_zamani, guncellenme_zamani)
    VALUES ('Salon', 2000, 500, 1000, 3500, v_siparis, v_tul, now(), now()) RETURNING id INTO v_kalem;
    INSERT INTO kumasli_kalem (id, kumas_id, kumas_metresi) VALUES (v_kalem, v_kumas, 10);
    INSERT INTO olcu (en, boy, pile_orani, cam_aciklamasi, kesin_olcu, kalem_id, olusturulma_zamani, guncellenme_zamani)
    VALUES (400, 260, 2.5, 'Balkon camı', true, v_kalem, now(), now());

    -- Kapora 1100 alındı, kalan 2400 üç taksite bölündü: ilki ödendi, ikincinin vadesi geçti
    INSERT INTO odeme (tur, yontem, durum, tutar, tahsil_tarihi, alan_calisan_id, siparis_id, olusturulma_zamani, guncellenme_zamani)
    VALUES ('KAPORA', 'NAKIT', 'ONAYLANDI', 1100, v_bu_ay - INTERVAL '2 months', v_kasa, v_siparis, now(), now());
    INSERT INTO taksit_plani (siparis_id, secenek_ad, taksit_sayisi, vade_farki_orani, siparis_tutari, anapara, vade_farki, olusturulma_zamani, guncellenme_zamani)
    VALUES (v_siparis, '3 taksit, vade farksız', 3, 0, 3500, 2400, 0, now(), now()) RETURNING id INTO v_plan;
    INSERT INTO taksit (plan_id, taksit_no, tutar, vade_tarihi, durum, olusturulma_zamani, guncellenme_zamani)
    VALUES (v_plan, 1, 800, v_bu_ay - INTERVAL '1 month', 'ODENDI', now(), now()) RETURNING id INTO v_taksit;
    INSERT INTO taksit (plan_id, taksit_no, tutar, vade_tarihi, durum, olusturulma_zamani, guncellenme_zamani)
    VALUES (v_plan, 2, 800, current_date - 1, 'BEKLIYOR', now(), now()),
           (v_plan, 3, 800, current_date + INTERVAL '1 month', 'BEKLIYOR', now(), now());
    INSERT INTO odeme (tur, yontem, durum, tutar, tahsil_tarihi, alan_calisan_id, siparis_id, taksit_id, olusturulma_zamani, guncellenme_zamani)
    VALUES ('TAKSIT', 'KART', 'ONAYLANDI', 800, v_bu_ay - INTERVAL '1 month', v_kasa, v_siparis, v_taksit, now(), now());

    -- ---------------------------------------------------------------- 2. sipariş: onay bekliyor, IBAN teyidi bekliyor
    -- Korniş 6 m -> alış 900, kâr 300, toplam 1200
    INSERT INTO kullanici (ad, soyad, telefon, olusturulma_zamani, guncellenme_zamani)
    VALUES ('Hasan', 'Çelik', '0532 000 00 02', now(), now()) RETURNING id INTO v_musteri;
    INSERT INTO musteri (id, meslek, dukkan_id) VALUES (v_musteri, NULL, v_dukkan);
    INSERT INTO adres (baslik, il, ilce, acik_adres, musteri_id, olusturulma_zamani, guncellenme_zamani)
    VALUES ('İş', 'İstanbul', 'Üsküdar', 'Örnek Cad. No: 12', v_musteri, now(), now()) RETURNING id INTO v_adres;
    INSERT INTO siparis (durum, tahmini_ucret, adres_id, dukkan_id, musteri_id, olcuyu_alan_id, olusturulma_zamani, guncellenme_zamani)
    VALUES ('ONAY_BEKLIYOR', 1200, v_adres, v_dukkan, v_musteri, v_usta, now(), now()) RETURNING id INTO v_siparis;
    INSERT INTO siparis_kalemi (oda_adi, alis_fiyati, iscilik_ucreti, kar_tutari, satis_fiyati, siparis_id, urun_turu_id, olusturulma_zamani, guncellenme_zamani)
    VALUES ('Ofis', 900, 0, 300, 1200, v_siparis, v_kornis, now(), now()) RETURNING id INTO v_kalem;
    INSERT INTO kornis_kalemi (id, kornis_modeli_id) VALUES (v_kalem, v_model);
    INSERT INTO olcu (en, kesin_olcu, kalem_id, olusturulma_zamani, guncellenme_zamani) VALUES (600, true, v_kalem, now(), now());
    INSERT INTO odeme (tur, yontem, durum, tutar, tahsil_tarihi, aciklama, alan_calisan_id, siparis_id, olusturulma_zamani, guncellenme_zamani)
    VALUES ('KAPORA', 'IBAN', 'TEYIT_BEKLIYOR', 360, NULL, 'Dekont gösterildi', v_kasa, v_siparis, now(), now());

    -- ---------------------------------------------------------------- Giderler ve maaşlar (bu ay ve önceki iki ay)
    FOR i IN 0..2 LOOP
        INSERT INTO gider (kategori, tutar, tarih, aciklama, dukkan_id, olusturulma_zamani, guncellenme_zamani)
        VALUES ('KIRA', 500, v_bu_ay - make_interval(months => i), 'Dükkan kirası', v_dukkan, now(), now()),
               ('FATURA', 120 + 15 * i, v_bu_ay - make_interval(months => i), 'Elektrik', v_dukkan, now(), now());
    END LOOP;

    -- Mehmet Usta'ya bu ay zam yapıldı: geçmiş ayların maaşı 800 kalır, bu aydan itibaren 1000
    INSERT INTO maas (eleman_id, tutar, baslangic_ayi, olusturulma_zamani, guncellenme_zamani)
    VALUES (v_usta, 800, v_bu_ay - INTERVAL '2 months', now(), now()),
           (v_usta, 1000, v_bu_ay, now(), now()),
           (v_kasa, 700, v_bu_ay - INTERVAL '2 months', now(), now());
    INSERT INTO maas_odemesi (eleman_id, tur, tutar, donem, odeme_tarihi, aciklama, olusturulma_zamani, guncellenme_zamani)
    VALUES (v_usta, 'MAAS', 800, v_bu_ay - INTERVAL '1 month', v_bu_ay - INTERVAL '1 day', NULL, now(), now()),
           (v_kasa, 'MAAS', 700, v_bu_ay - INTERVAL '1 month', v_bu_ay - INTERVAL '1 day', NULL, now(), now()),
           (v_usta, 'AVANS', 250, v_bu_ay, v_bu_ay, 'Ay başı avansı', now(), now());
END $$;
