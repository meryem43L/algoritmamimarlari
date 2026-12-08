import model.StockBatch;
import java.util.Map;

public class StockManagerTest {

    public static void main(String[] args) {

        StockManager manager = new StockManager();

        System.out.println("===== STOK GIRISI TESTI =====");
 
        manager.addBatch(new StockBatch(104, 1, 4, 4, "2026-10-25", "silme testi"));
        
        
        manager.addBatch(new StockBatch(
            101, 1, 5, 5, "2026-10-10", "Ilk parti"
        ));

        manager.addBatch(new StockBatch(
            102, 1, 8, 8, "2026-10-15", "Ikinci parti"
        ));

        manager.addBatch(new StockBatch(
            103, 1, 10, 10, "2026-10-20", "Ucuncu parti"
        ));

        System.out.println("Parti sayisi: "
                + manager.getBatches().size());

        System.out.println("Toplam stok: "
                + manager.getTotalStock(1));


        System.out.println("\n===== FIFO TESTI =====");

        boolean result = manager.removeStock(1, 7);

        System.out.println("Cikis basarili mi? " + result);

        System.out.println("Toplam kalan stok: "
                + manager.getTotalStock(1));


        System.out.println("\n===== YETERSIZ STOK TESTI =====");

        boolean insufficient = manager.removeStock(1, 24);

        System.out.println("Cikis basarili mi? " + insufficient);

        System.out.println("Toplam stok: "
                + manager.getTotalStock(1));


        System.out.println("\n===== PARTI GUNCELLEME TESTI =====");

        boolean update = manager.updateBatchQuantity(103, 9);

        System.out.println("Guncelleme basarili mi? " + update);


        System.out.println("\n===== PARTI SILME TESTI =====");

        boolean delete = manager.deleteBatch(104);

        System.out.println("Silme basarili mi? " + delete);


        System.out.println("\n===== TARIHE GORE SIRALAMA =====");

        for (StockBatch batch :
                manager.getBatchesSortedByDate()) {

            System.out.println(
                batch.getBatchId() + " - "
                + batch.getEntryDate()
            );
        }


        System.out.println("\n===== URUNE GORE ARAMA =====");

        System.out.println(
            "1 numarali urunun parti sayisi: "
            + manager.getBatchesByProduct(1).size()
        );
        
        
        System.out.println("\n===== HAREKET DETAYI TESTI =====");

        StockManager detailManager = new StockManager();

        detailManager.addBatch(new StockBatch(
            101, 1, 5, 5, "2026-10-10", "Ilk parti"
        ));

        detailManager.addBatch(new StockBatch(
            102, 1, 8, 8, "2026-10-15", "Ikinci parti"
        ));

        Map<Integer, Integer> details =
            detailManager.removeStockWithDetails(1, 7);

        System.out.println("Stok cikisi detaylari: " + details);

        System.out.println("Kalan toplam stok: "
            + detailManager.getTotalStock(1));
    }
   
}
