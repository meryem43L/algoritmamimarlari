package io;

import datastructure.MovementHistory;
import model.Product;
import model.StockBatch;
import model.StockMovement;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class FileManager {
    public static final String DATA_DIR = System.getProperty("stok.data",
            Files.isDirectory(Path.of(".git")) && Files.isDirectory(Path.of("../data"))
                    ? "../data" : "data");
    public static final String PRODUCTS_FILE = Path.of(DATA_DIR, "products.txt").toString();
    public static final String BATCHES_FILE = Path.of(DATA_DIR, "batches.txt").toString();
    public static final String MOVEMENTS_FILE = Path.of(DATA_DIR, "movements.txt").toString();
    private static final List<String> FILES = List.of(PRODUCTS_FILE, BATCHES_FILE, MOVEMENTS_FILE);

    public static void initializeFiles() {
        try {
            Files.createDirectories(Path.of(DATA_DIR));
            recover();
            for (String file : FILES) {
                if (Files.notExists(Path.of(file))) Files.createFile(Path.of(file));
            }
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }

    public static List<String> readLines(String file) {
        try {
            return Files.readAllLines(Path.of(file)).stream().filter(s -> !s.isBlank())
                    .collect(Collectors.toList());
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }
    public static void writeLines(String file, List<String> lines) {
        try { Files.write(Path.of(file), lines); }
        catch (IOException e) { throw new UncheckedIOException(e); }
    }
    public static void appendLine(String file, String line) {
        try { Files.write(Path.of(file), List.of(line), StandardOpenOption.CREATE, StandardOpenOption.APPEND); }
        catch (IOException e) { throw new UncheckedIOException(e); }
    }
    public static void saveProducts(List<Product> products) {
        writeLines(PRODUCTS_FILE, products.stream().map(Product::toCsvLine).collect(Collectors.toList()));
    }
    public static List<Product> loadProducts() {
        return readLines(PRODUCTS_FILE).stream().map(Product::fromCsvLine).collect(Collectors.toList());
    }
    public static void logMovement(StockMovement movement) { appendLine(MOVEMENTS_FILE, movement.toCsvLine()); }
    public static MovementHistory loadMovements() {
        MovementHistory history = new MovementHistory();
        for (String line : readLines(MOVEMENTS_FILE)) history.push(StockMovement.fromCsvLine(line));
        return history;
    }
    public static List<StockBatch> loadBatches() {
        List<StockBatch> batches = new ArrayList<>();
        for (String line : readLines(BATCHES_FILE)) {
            String[] f = line.split(",", 6);
            if (f.length != 6) throw new IllegalArgumentException("Geçersiz parti kaydı: " + line);
            batches.add(new StockBatch(Integer.parseInt(f[0]), Integer.parseInt(f[1]),
                    Integer.parseInt(f[2]), Integer.parseInt(f[3]), f[4], f[5]));
        }
        return batches;
    }

    // Publish all three files together. A restart completes an interrupted publication.
    public static void save(List<Product> products, List<StockBatch> batches, MovementHistory history) {
        List<String> stock = new ArrayList<>();
        for (StockBatch b : batches) {
            stock.add(b.getBatchId() + "," + b.getProductId() + "," + b.getInitialQuantity() + ","
                    + b.getCurrentQuantity() + "," + b.getEntryDate() + "," + b.getDescription());
        }
        List<List<String>> tables = List.of(products.stream().map(Product::toCsvLine).collect(Collectors.toList()),
                stock, history.getMovementsOldestFirst().stream().map(StockMovement::toCsvLine).collect(Collectors.toList()));
        try {
            for (int i = 0; i < FILES.size(); i++) Files.write(Path.of(FILES.get(i) + ".next"), tables.get(i));
            Files.createFile(Path.of(DATA_DIR, ".pending"));
            recover();
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }

    private static void recover() throws IOException {
        Path marker = Path.of(DATA_DIR, ".pending");
        if (!Files.exists(marker)) return;
        for (String file : FILES) {
            Path next = Path.of(file + ".next");
            if (Files.exists(next)) Files.move(next, Path.of(file), StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        }
        Files.delete(marker);
    }
}
