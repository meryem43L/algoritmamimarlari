package model;

public class Product {
    private int stokMiktari;
    private int id;
    private String productCode;
    private String name;
    private String category;
    private int minStockLevel;

    
    public Product(int id, String productCode, String name, String category, int minStockLevel) {
        this.id = id;
        this.productCode = productCode;
        this.name = name;
        this.category = category;
        this.minStockLevel = minStockLevel;
    }

    
    public Product(int id, String productCode, String name,
                   String category, int minStockLevel,
                   int stokMiktari) {

        this.id = id;
        this.productCode = productCode;
        this.name = name;
        this.category = category;
        this.minStockLevel = minStockLevel;
        this.stokMiktari = stokMiktari;
    }

    // Getters ve Setters

    public String getUrunKodu() {
        return productCode;
    }

    public void setUrunKodu(String productCode) {
        this.productCode = productCode;
    }

    public String getUrunAdi() {
        return name;
    }

    public void setUrunAdi(String name) {
        this.name = name;
    }

    public String getKategori() {
        return category;
    }

    public void setKategori(String category) {
        this.category = category;
    }

    public int getKritikStokSeviyesi() {
        return minStockLevel;
    }

    public void setKritikStokSeviyesi(int minStockLevel) {
        this.minStockLevel = minStockLevel;
    }

    public int getStokMiktari() {
        return stokMiktari;
    }

    public void setStokMiktari(int stokMiktari) {
        this.stokMiktari = stokMiktari;
    }

    public String toCsvLine() {
        return id + "," + productCode + "," + name + "," + category + "," + minStockLevel + "," + stokMiktari;
    }

    
    public static Product fromCsvLine(String line) {
        String[] parts = line.split(",");
        if (parts.length == 5 || parts.length == 6) {
            return new Product(
                Integer.parseInt(parts[0].trim()),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                Integer.parseInt(parts[4].trim()),
                parts.length == 6 ? Integer.parseInt(parts[5].trim()) : 0
            );
        }
        throw new IllegalArgumentException("Gecersiz urun kaydi: " + line);
    }

    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getMinStockLevel() { return minStockLevel; }
    public void setMinStockLevel(int minStockLevel) { this.minStockLevel = minStockLevel; }

    @Override
    public String toString() {
        return "[" + productCode + "] " + name + " (" + category + ") - Min Stok: " + minStockLevel + ", Stok: " + stokMiktari;
    }
}