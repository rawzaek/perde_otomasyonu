package com.java.perde.ortak;

/**
 * Prototype deseni: kendi kopyasını üretebilen nesne. Nesnenin neyinin nasıl kopyalanacağını
 * çağıran değil, nesnenin kendisi bilir. (Java'nın Cloneable'ı yerine: o sığ kopya çıkarır ve id'yi de kopyalar.)
 */
public interface Kopyalanabilir<T> {

    // Asıl nesneden bağımsız, henüz kaydedilmemiş yeni bir kopya
    T kopyala();

}
