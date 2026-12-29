import { YETKILER, type Yetki } from '../api/uyelik.ts'

/** Elemana verilecek yetkilerin onay kutuları. Davet kodu üretirken ve Çalışanlar sayfasında kullanılır. */
export default function YetkiSecimi(p: { baslik: string; secili: Yetki[]; degistir: (yetkiler: Yetki[]) => void }) {
  // İşaretlenen yetkiyi listeye ekler, işareti kalkanı çıkarır. Listedeki diğerlerine (ekranda görünmeyenler dahil) dokunmaz.
  const isaretle = (y: Yetki, acik: boolean) => p.degistir(acik ? [...p.secili, y] : p.secili.filter((x) => x !== y))

  return (
    <fieldset className="yetkiler">
      <legend>{p.baslik}</legend>
      {YETKILER.map((y) => (
        <label key={y.kod}>
          <input type="checkbox" checked={p.secili.includes(y.kod)} onChange={(e) => isaretle(y.kod, e.target.checked)} />
          {y.ad}
        </label>
      ))}
    </fieldset>
  )
}
