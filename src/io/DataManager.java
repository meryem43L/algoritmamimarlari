package io;

import datastructure.MovementHistory;
import model.*;
import service.*;
import java.time.LocalDate;
import java.util.*;

public class DataManager {
    private final ProductManager products = new ProductManager();
    private final StockManager stock = new StockManager();
    private final MovementHistory history;
    private int lastMovementId;
    private boolean hasLegacyHistory;

    public DataManager() {
        FileManager.initializeFiles();
        for (Product p : FileManager.loadProducts()) {
            if (!products.urunEkle(p)) throw new IllegalStateException("Tekrarlanan ürün: " + p.getId());
        }
        history = FileManager.loadMovements();
        List<StockBatch> batches = FileManager.loadBatches();
        for (StockMovement m : history.getMovementsOldestFirst()) {
            lastMovementId = Math.max(lastMovementId, m.getMovementId());
            if (!m.hasBatch()) hasLegacyHistory = true;
        }
        if (batches.isEmpty()) batches = restoreBatches();
        for (StockBatch b : batches) {
            requireProduct(b.getProductId());
            stock.addBatch(b);
        }
        for (Product p : getProducts()) {
            if (stock.getBatchesByProduct(p.getId()).isEmpty() && p.getStokMiktari() > 0) {
                throw new IllegalStateException("Açılış stoku için parti bilgisi eksik: " + p.getUrunKodu());
            }
            p.setStokMiktari(stock.getTotalStock(p.getId()));
        }
    }

    private List<StockBatch> restoreBatches() {
        Map<Integer, StockBatch> result = new LinkedHashMap<>();
        for (StockMovement m : history.getMovementsOldestFirst()) {
            if (!m.hasBatch()) continue;
            int id = m.getBatchId();
            StockBatch batch = result.get(id);
            if ("GIRIS".equals(m.getType()) && batch == null) {
                result.put(id, new StockBatch(id, m.getProductId(), m.getQuantity(),
                        m.getQuantity(), m.getDate(), ""));
            } else if ("CIKIS".equals(m.getType()) && batch != null
                    && batch.getProductId() == m.getProductId() && batch.getCurrentQuantity() >= m.getQuantity()) {
                batch.setCurrentQuantity(batch.getCurrentQuantity() - m.getQuantity());
            } else {
                throw new IllegalStateException("Hareketlerden parti oluşturulamadı: " + m);
            }
        }
        return new ArrayList<>(result.values());
    }

    public List<Product> getProducts() { return products.getProducts(); }
    public MovementHistory getMovementHistory() { return history; }
    public boolean hasLegacyHistory() { return hasLegacyHistory; }
    public Product find(String code) { return products.urunKoduIleBul(code); }
    public void showCriticalStock() { products.kritikStokKontrol(); }

    private Product requireProduct(int id) {
        Product p = products.urunBul(id);
        if (p == null) throw new IllegalArgumentException("Ürün bulunamadı.");
        return p;
    }
    private String field(String value) {
        if (value == null || value.isBlank() || value.matches("(?s).*[,\\r\\n].*"))
            throw new IllegalArgumentException("Alan dolu olmalı, virgül veya satır sonu içeremez.");
        return value.trim();
    }
    public void addProduct(int id, String code, String name, String category, int threshold) {
        if (id <= 0 || threshold < 0) throw new IllegalArgumentException("ID pozitif, eşik sıfır veya üzeri olmalı.");
        if (!products.urunEkle(new Product(id, field(code), field(name), field(category), threshold, 0)))
            throw new IllegalArgumentException("ID veya ürün kodu zaten kayıtlı.");
        save();
    }
    public void updateProduct(int id, String name, String category, int threshold) {
        Product p = requireProduct(id);
        if (threshold < 0) throw new IllegalArgumentException("Eşik negatif olamaz.");
        products.urunGuncelle(id, field(name), field(category), threshold, p.getStokMiktari());
        save();
    }
    public void deleteProduct(int id) {
        requireProduct(id);
        if (!stock.getBatchesByProduct(id).isEmpty())
            throw new IllegalArgumentException("Parti geçmişi bulunan ürün silinemez.");
        products.urunSil(id);
        save();
    }
    public void receive(int productId, int batchId, int quantity, LocalDate date) {
        Product p = requireProduct(productId);
        int total = Math.addExact(p.getStokMiktari(), quantity);
        StockMovement movement = new StockMovement(Math.incrementExact(lastMovementId), productId,
                batchId, "GIRIS", quantity, date.toString());
        stock.addBatch(new StockBatch(batchId, productId, quantity, quantity, movement.getDate(), ""));
        p.setStokMiktari(total);
        history.push(movement);
        lastMovementId++;
        save();
    }
    public void issue(int productId, int quantity) {
        Product p = requireProduct(productId);
        String date = LocalDate.now().toString();
        Math.addExact(lastMovementId, stock.getBatchesByProduct(productId).size());
        Map<Integer, Integer> details = stock.removeStockWithDetails(productId, quantity);
        if (details.isEmpty()) throw new IllegalArgumentException("Miktar pozitif ve mevcut stok içinde olmalı.");
        for (Map.Entry<Integer, Integer> part : details.entrySet()) {
            history.push(new StockMovement(++lastMovementId, productId, part.getKey(), "CIKIS", part.getValue(), date));
        }
        p.setStokMiktari(stock.getTotalStock(productId));
        save();
    }
    private void save() { FileManager.save(getProducts(), stock.getBatches(), history); }
}
