public class Product {

    private int id;
    private String urunKodu;
    private String urunAdi;
    private String kategori;
    private int kritikStokSeviyesi;
    private int stokMiktari;

    //Yapıcı Metot
    public Product(int id, String urunKodu, String urunAdi,
                   String kategori, int kritikStokSeviyesi,
                   int stokMiktari) {

        this.id = id;
        this.urunKodu = urunKodu;
        this.urunAdi = urunAdi;
        this.kategori = kategori;
        this.kritikStokSeviyesi = kritikStokSeviyesi;
        this.stokMiktari = stokMiktari;
    }

    // Getters ve Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUrunKodu() {
        return urunKodu;
    }

    public void setUrunKodu(String urunKodu) {
        this.urunKodu = urunKodu;
    }

    public String getUrunAdi() {
        return urunAdi;
    }

    public void setUrunAdi(String urunAdi) {
        this.urunAdi = urunAdi;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public int getKritikStokSeviyesi() {
        return kritikStokSeviyesi;
    }

    public void setKritikStokSeviyesi(int kritikStokSeviyesi) {
        this.kritikStokSeviyesi = kritikStokSeviyesi;
    }

    public int getStokMiktari() {
        return stokMiktari;
    }

    public void setStokMiktari(int stokMiktari) {
        this.stokMiktari = stokMiktari;
    }

    public String toString() {
        return "Ürün ID: " + id +
                ", Ürün Kodu: " + urunKodu +
                ", Ürün Adı: " + urunAdi +
                ", Kategori: " + kategori +
                ", Kritik Stok Seviyesi: " + kritikStokSeviyesi +
                ", Stok Miktarı: " + stokMiktari;
    }
}