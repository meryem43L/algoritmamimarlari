import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.LinkedHashMap;
import model.StockBatch;

public class StockManager {
   private List<StockBatch> batches = new ArrayList<>();
   
//adds new stock batch
   public void addBatch(StockBatch batch) {
	   if (batch==null) {
		   throw new IllegalArgumentException( 
				   
				   "Stok partisi bos olamaz."
			 );
	   }	     
	   
		if (batch.getBatchId() <= 0 || batch.getProductId() <= 0) { 
			
			   throw new IllegalArgumentException("Ilk miktar sifirdan buyuk olmali.");
		}
		if (batch.getCurrentQuantity() < 0 || batch.getCurrentQuantity() > batch.getInitialQuantity()) {
			 
			   throw new IllegalArgumentException("Mevcut miktar gecersiz.");
		}
		
		    try {
		    	LocalDate.parse(batch.getEntryDate());
		    }   catch (DateTimeParseException | NullPointerException e) {
		    	
		    	throw new IllegalArgumentException("Giris tarihi YYYY-MM-dd formatında olmali.");
		    	}
		
   for (StockBatch existing : batches)   {
			 
		if (existing.getBatchId() == batch.getBatchId()) {
			
			    throw new IllegalArgumentException("Parti numarasi zaten mevcut.");
		}	 
	 }
		    
		    batches.add(batch);
}
   
//Bir urunun toplam stok miktarini hesaplama 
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
    	
            return !
            		removeStockWithDetails(productId, quantity).isEmpty();
            }
            
 //cikis detaylarını tutmak icin         
    public Map<Integer, Integer> removeStockWithDetails(int productId, int quantity) {
    	
    	Map<Integer, Integer> deductions = new LinkedHashMap<>();
    	   
    	   if (productId <= 0 || quantity <= 0) {
    		   return deductions;
    	   }
    	      if (getTotalStock(productId) < quantity) {
    	    	  return deductions;
    	      }
    	List<StockBatch> productBatches = new ArrayList<>();
    	 
    	for (StockBatch batch : batches) {
    		if (batch.getProductId() == productId && batch.getCurrentQuantity() > 0) {
    			productBatches.add(batch);
    		}
    	}
    	
    	productBatches.sort(Comparator.comparing(StockBatch::getEntryDate).thenComparingInt(StockBatch::getBatchId));
    	
    	   int remaining = quantity;
    	   
    	   for (StockBatch batch : productBatches) {
    		   if (remaining == 0) {
    			   break;
    		   }
    		  int available = batch.getCurrentQuantity();
    		  int deducted = Math.min(available, remaining);
    		  
    		  batch.setCurrentQuantity(available - deducted);
    		  
    		  deductions.put(batch.getBatchId(),deducted);
    		  
    		           remaining -= deducted;
    		   
    		   
    		   
    	   }
    	return deductions;
    }
           
 
  //Stok partisi miktar guncelleme  
    public boolean updateBatchQuantity (int batchId, int newQuantity) {
    	      
    	      for (StockBatch batch : batches) {
    	    	  
    	    	    if (batch.getBatchId() == batchId) {
    	    	    	 
    	    	    	if (newQuantity < 0 || newQuantity > batch.getInitialQuantity()) {
    	    	    	 return false;
    	    	    	}
    	    	    	   if (batch.getCurrentQuantity() != batch.getInitialQuantity()) {
    	    	    		   return false;
    	    	    	   }
    	    	    	batch.setCurrentQuantity(newQuantity);
    	    	    	return true;
    	    	    			
    	    	    }
    	    	  
    	      }
    	      
    	return false;
    	
    	
    }
    
  //hatali partiyi silme 
    public boolean deleteBatch(int batchId) {
    	
    	    for (StockBatch batch : batches) {
    	    	 
    	    	 if (batch.getBatchId() == batchId) {
    	    		 
    	    		 if (batch.getCurrentQuantity() != batch.getInitialQuantity()) {
    	    			 return false;
    	    		 }
    	    		 
    	    		 batches.remove(batch);
    	    		 return true;
    	    		 
    	    	 }
    	    }
    	
    	return false;
    	
 }
  //tarihe göre siralam
    public List<StockBatch> getBatchesSortedByDate(){
    	
    	List<StockBatch> sorted = new ArrayList<>(batches);
    	sorted.sort(Comparator.comparing(StockBatch::getEntryDate).thenComparingInt(StockBatch::getBatchId));
    	
    	return sorted;
    }
    
 //urune gore parti arama
    public List<StockBatch> getBatchesByProduct(int productId) {
    	
    	List<StockBatch> result = new ArrayList<>();
    	   
    	  for (StockBatch batch : batches) {
    		  
    		   if (batch.getProductId() == productId) {
    			    result.add(batch);
    		   }
    	  }
    	
    	return result;
    	
    }
    
 
 //stok partilerini liste olarak verir
    public List<StockBatch> getBatches(){
    	return new ArrayList<>(batches);
    }
   
}
