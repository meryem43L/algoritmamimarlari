import java.util.ArrayList;

public class ProductManger {

    // Ürünleri tutmak için ArrayList
    private ArrayList<Product> urunler;

    // Constructor (Yapıcı Metot)
    public ProductManager() {
        urunler = new ArrayList<>();
    }

    // 1. Ürün ekleme
    public void urunEkle(Product urun) {

        if (urun == null) {
            System.out.println("Geçersiz ürün!");
            return;
        }

        for (Product p : urunler) {

            if (p.getId() == urun.getId()) {
                System.out.println("Bu ID ile kayıtlı ürün var!");
                return;
            }

            if (p.getUrunKodu().equalsIgnoreCase(urun.getUrunKodu())) {
                System.out.println("Bu ürün kodu zaten kayıtlı!");
                return;
            }
        }

        urunler.add(urun);
        System.out.println("Ürün başarıyla eklendi.");
    }

    // 2. Ürünleri listeleme
    public void urunleriListele() {

        if (urunler.isEmpty()) {
            System.out.println("Kayıtlı ürün bulunamadı.");
            return;
        }

        System.out.println("--- ÜRÜN LİSTESİ ---");

        for (Product urun : urunler) {
            System.out.println(urun);
        }
    }

    // 3. ID ile ürün arama
    public Product urunBul(int id) {

        for (Product urun : urunler) {

            if (urun.getId() == id) {
                return urun;
            }
        }

        return null;
    }

    // 4. Ürün kodu ile arama
    public Product urunKoduIleBul(String urunKodu) {

        for (Product urun : urunler) {

            if (urun.getUrunKodu().equalsIgnoreCase(urunKodu)) {
                return urun;
            }
        }

        return null;
    }

    // 5. Ürün silme
    public void urunSil(int id) {

        Product urun = urunBul(id);

        if (urun != null) {
            urunler.remove(urun);
            System.out.println("Ürün başarıyla silindi.");
        } else {
            System.out.println("Ürün bulunamadı.");
        }
    }

    // 6. Ürün güncelleme
    public void urunGuncelle(int id, String yeniAd,
                             String yeniKategori,
                             int yeniKritikStokSeviyesi,
                             int yeniStokMiktari) {

        Product urun = urunBul(id);

        if (urun != null) {

            urun.setUrunAdi(yeniAd);
            urun.setKategori(yeniKategori);
            urun.setKritikStokSeviyesi(yeniKritikStokSeviyesi);
            urun.setStokMiktari(yeniStokMiktari);

            System.out.println("Ürün başarıyla güncellendi.");

        } else {
            System.out.println("Ürün bulunamadı.");
        }
    }

    // 7. Toplam ürün sayısı
    public int toplamUrunSayisi() {
        return urunler.size();
    }

    // 8. Toplam stok miktarı
    public int toplamStokMiktari() {

        int toplam = 0;

        for (Product urun : urunler) {
            toplam += urun.getStokMiktari();
        }

        return toplam;
    }

    // 9. Kritik stok kontrolü
    public void kritikStokKontrol() {

        for (Product urun : urunler) {

            if (urun.getStokMiktari() <= urun.getKritikStokSeviyesi()) {

                System.out.println(
                    "UYARI: " + urun.getUrunAdi() +
                    " kritik stok seviyesinde!"
                );
            }
        }
    }

    // 10. Ürün listesinin boş olup olmadığını kontrol etme
    public boolean urunListesiBosMu() {
        return urunler.isEmpty();
    }

    // 11. Bütün ürünleri temizleme
    public void urunleriTemizle() {
        urunler.clear();
        System.out.println("Bütün ürünler silindi.");
    }
}