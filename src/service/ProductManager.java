package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Product;

public class ProductManager {
    private final List<Product> urunler = new ArrayList<>();

    public boolean urunEkle(Product urun) {
        if (urun == null || urunBul(urun.getId()) != null
                || urunKoduIleBul(urun.getUrunKodu()) != null) {
            return false;
        }
        urunler.add(urun);
        return true;
    }

    public List<Product> getProducts() { return Collections.unmodifiableList(urunler); }
    public void urunleriListele() { urunler.forEach(System.out::println); }
    public Product urunBul(int id) {
        for (Product urun : urunler) if (urun.getId() == id) return urun;
        return null;
    }
    public Product urunKoduIleBul(String kod) {
        for (Product urun : urunler) if (urun.getUrunKodu().equalsIgnoreCase(kod)) return urun;
        return null;
    }
    public void urunSil(int id) { urunler.remove(urunBul(id)); }
    public void urunGuncelle(int id, String ad, String kategori, int esik, int miktar) {
        Product urun = urunBul(id);
        if (urun != null) {
            urun.setUrunAdi(ad);
            urun.setKategori(kategori);
            urun.setKritikStokSeviyesi(esik);
            urun.setStokMiktari(miktar);
        }
    }
    public int toplamUrunSayisi() { return urunler.size(); }
    public int toplamStokMiktari() {
        return urunler.stream().mapToInt(Product::getStokMiktari).reduce(0, Math::addExact);
    }
    public void kritikStokKontrol() {
        for (Product urun : urunler) {
            if (urun.getStokMiktari() <= urun.getKritikStokSeviyesi())
                System.out.println("Kritik stok: " + urun);
        }
    }
    public boolean urunListesiBosMu() { return urunler.isEmpty(); }
    public void urunleriTemizle() { urunler.clear(); }
}
