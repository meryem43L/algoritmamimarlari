package model;

public class StockMovement {
    private final int movementId;
    private final int productId;
    private final int batchId;
    private final String type;
    private final int quantity;
    private final String date;
    private final String legacyLine;

    public StockMovement(int movementId, int productId, int batchId,
                         String type, int quantity, String date) {
        this(movementId, productId, batchId, type, quantity, date, null);
    }

    private StockMovement(int movementId, int productId, int batchId,
                          String type, int quantity, String date, String legacyLine) {
        if (movementId <= 0 || productId <= 0 || (legacyLine == null && batchId <= 0)) {
            throw new IllegalArgumentException("Kimlik numaraları pozitif olmalı.");
        }
        if (!"GIRIS".equals(type) && !"CIKIS".equals(type)) {
            throw new IllegalArgumentException("Hareket türü GIRIS veya CIKIS olmalı.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Hareket miktarı pozitif olmalı.");
        }

        this.movementId = movementId;
        this.productId = productId;
        this.batchId = batchId;
        this.type = type;
        this.quantity = quantity;
        this.legacyLine = legacyLine;
        this.date = hasBatch() ? java.time.LocalDate.parse(date).toString() : date;
    }

    public int getMovementId() { return movementId; }
    public int getProductId() { return productId; }
    public int getBatchId() { return batchId; }
    public boolean hasBatch() { return legacyLine == null; }
    public String getType() { return type; }
    public int getQuantity() { return quantity; }
    public String getDate() { return date; }

    public String toCsvLine() {
        if (!hasBatch()) return legacyLine;
        return movementId + "," + productId + "," + batchId + ","
                + type + "," + quantity + "," + date;
    }

    public static StockMovement fromCsvLine(String line) {
        String[] fields = line.split(",", 6);

        if (fields.length >= 3 &&
                ("GIRIS".equals(fields[2].trim()) || "CIKIS".equals(fields[2].trim()))) {
            if (fields.length < 5) throw new IllegalArgumentException("Eksik hareket kaydı: " + line);
            return new StockMovement(Integer.parseInt(fields[0].trim()), Integer.parseInt(fields[1].trim()),
                    0, fields[2].trim(), Integer.parseInt(fields[3].trim()), fields[4].trim(), line);
        }
        if (fields.length != 6) {
            throw new IllegalArgumentException("Hareket kaydında 6 alan olmalı.");
        }

        return new StockMovement(
                Integer.parseInt(fields[0].trim()),
                Integer.parseInt(fields[1].trim()),
                Integer.parseInt(fields[2].trim()),
                fields[3].trim(),
                Integer.parseInt(fields[4].trim()),
                fields[5].trim()
        );
    }

    @Override
    public String toString() {
        return date + " | " + type + " | Ürün " + productId
                + " | Parti " + (hasBatch() ? batchId : "bilinmiyor") + " | " + quantity + " adet";
    }
}
