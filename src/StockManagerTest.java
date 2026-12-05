
public class StockManagerTest {
    public static void main(String[]args) {
    	
    	StockManager manager = new StockManager();
    	 
    	   manager.addBatch(new StockBatch(
    			   101, 1, 5, 5, "2026-10-10", "ilk parti"));
    	
    	        manager.addBatch(new StockBatch( 
    	           102, 1, 8, 8, "2026-10-15", "ikinci parti"));
    	           
    	              manager.addBatch(new StockBatch(
    	            103, 1, 10, 10, "2026-10-20", "therd batch"));
    	
    	boolean result = manager.removeStock(1, 7);
    	  
    	
    	
    	      System.out.println("Cikis basarili mi? " + result);
    	      System.out.println("Toplam kalan stok: " + manager.getTotalStock(1));
    	
    	                   for (StockBatch batch : manager.getBatches()) {
    	                	   System.out.println("parti " + batch.getBatchId() + "kalan miktar:" + batch.getCurrentQuantity());
    	                   }
    	      System.out.println("\n Yetersiz stok testi: ");
    	      boolean insufficientResult = manager.removeStock(1, 24);
    	      System.out.println("cikis basarili mi? " + insufficientResult);
    	      System.out.println("Toplam kalan stok: " + manager.getTotalStock(1));
    }
    
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	}
