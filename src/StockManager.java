import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class StockManager {
   private List<StockBatch> batches = new ArrayList<>();
   
//adds new stock batch
   public void addBatch(StockBatch batch) {
	   if (batch==null) {
		   throw new IllegalArgumentException( 
				   
				   "Stok partisi bos olamaz."
			 );
	   }	     
	   
		batches.add(batch);  
		
	 }
   
//Bir urunun toplam stok miktarini hesaplar 
    public int getTotalStock(int productId) {
    	int total = 0;
    	
    	for (StockBatch batch : batches) {
    		if (batch.getProductId() == productId) {
    			total += batch.getCurrentQuantity();
    		}
    	}
               return total ;
    }
   
 //FIFO mantigiyla stok cikisi
    public boolean removeStock(int productId, int quantity) {
    	
            if (quantity <= 0) {
            	return false;
            }
 //once toplam stok yeterli mi kontrol et
            if (getTotalStock(productId) < quantity) {
            	return false;
            }
   
 //yalnizcca istenen urunun stok partilerini al
        List<StockBatch> productBatches = new ArrayList<>();
              for (StockBatch batch : batches) {
            	  if (batch.getProductId() == productId && batch.getCurrentQuantity() > 0) {
            		  productBatches.add(batch);
            	  }
              }
 //en eski giris tarihi once gelir
         productBatches.sort(Comparator.comparing(StockBatch::getEntryDate) .thenComparingInt(StockBatch::getBatchId));
            int remaining = quantity;
               for (StockBatch batch: productBatches) {
                	 if (remaining == 0) {
                		 break;
                	 }
            int available = batch.getCurrentQuantity();    	 
            int deducted = Math.min(available, remaining); 
            
       batch.setCurrentQuantity(available - deducted);     
                remaining -= deducted;
            
                }
                     return true;
    }
   
 //stok partilerini liste olarak verir
    public List<StockBatch> getBatches(){
    	return new ArrayList<>(batches);
    }
   
}
