package model;

/** Bir ürüne ait tek bir stok partisi (belirli bir tarihte depoya giren mal). */
public class StockBatch {

    private final int batchId;
    private final int productId;
    private final int initialQuantity;
    private int currentQuantity;
    private final String entryDate; // YYYY-AA-GG biçiminde

    public StockBatch(int batchId, int productId, int initialQuantity, String entryDate) {
        this.batchId = batchId;
        this.productId = productId;
        this.initialQuantity = initialQuantity;
        this.currentQuantity = initialQuantity; // yeni parti henüz kullanılmamıştır
        this.entryDate = entryDate;
    }

    public int getBatchId() {
        return batchId;
    }

    public int getProductId() {
        return productId;
    }

    public int getInitialQuantity() {
        return initialQuantity;
    }

    public int getCurrentQuantity() {
        return currentQuantity;
    }

    public void setCurrentQuantity(int currentQuantity) {
        this.currentQuantity = currentQuantity;
    }

    public String getEntryDate() {
        return entryDate;
    }
}