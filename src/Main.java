import io.DataManager;
import io.FileManager;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.concurrent.CountDownLatch;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;

public class Main {
    private static String ask(Scanner input, String label) {
        System.out.print(label + ": ");
        return input.nextLine().trim();
    }
    private static int number(Scanner input, String label) {
        return Integer.parseInt(ask(input, label));
    }
    public static void main(String[] args) throws Exception {
        boolean console = args.length > 0 && "--console".equals(args[0]);
        try {
            run(console);
        } catch (Exception failure) {
            if (console) throw failure;
            SwingUtilities.invokeAndWait(() -> JOptionPane.showMessageDialog(null,
                    failure.getMessage(), "Başlatma hatası", JOptionPane.ERROR_MESSAGE));
        }
    }
    private static void run(boolean console) throws Exception {
        Path dir = Files.createDirectories(Path.of(FileManager.DATA_DIR));
        try (FileChannel channel = FileChannel.open(dir.resolve(".lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             FileLock lock = channel.tryLock(); Scanner input = new Scanner(System.in)) {
            if (lock == null) {
                throw new IllegalStateException("Bu veri klasörü başka bir oturumda açık.");
            }
            DataManager data = new DataManager();
            if (!console) {
                CountDownLatch closed = new CountDownLatch(1);
                SwingUtilities.invokeAndWait(() -> {
                    JFrame frame = new JFrame("Depo Stok Yönetim Sistemi");
                    frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                    frame.setContentPane(new InventoryPanel(data));
                    frame.addWindowListener(new WindowAdapter() {
                        @Override public void windowClosed(WindowEvent event) { closed.countDown(); }
                    });
                    frame.setSize(1050, 650);
                    frame.setLocationRelativeTo(null);
                    frame.setVisible(true);
                });
                closed.await();
                return;
            }
            System.out.println("Yüklenen ürün sayısı: " + data.getProducts().size());
            System.out.println("Yüklenen hareket sayısı: " + data.getMovementHistory().getSize());
            while (true) {
                System.out.println("1 Ürünler | 2 Ürün ekle | 3 Stok girişi | 4 FIFO çıkışı | 5 Hareketler");
                System.out.println("6 Kritik stok | 7 Kod ile ara | 8 Ürün güncelle | 9 Ürün sil | 0 Çıkış");
                if (!input.hasNextLine()) return;
                try {
                    switch (input.nextLine().trim()) {
                        case "0" -> { return; }
                        case "1" -> data.getProducts().forEach(p -> System.out.println(p.getId() + " " + p));
                        case "2" -> data.addProduct(number(input, "Ürün ID"), ask(input, "Kod"),
                                ask(input, "Ad"), ask(input, "Kategori"), number(input, "Kritik stok seviyesi"));
                        case "3" -> data.receive(number(input, "Ürün ID"), number(input, "Parti ID"),
                                number(input, "Miktar"), LocalDate.parse(ask(input, "Giriş tarihi (YYYY-MM-DD)")));
                        case "4" -> data.issue(number(input, "Ürün ID"), number(input, "Miktar"));
                        case "5" -> data.getMovementHistory().getMovementsNewestFirst().forEach(System.out::println);
                        case "6" -> data.showCriticalStock();
                        case "7" -> {
                            var product = data.find(ask(input, "Ürün kodu"));
                            System.out.println(product == null ? "Ürün bulunamadı." : product);
                        }
                        case "8" -> data.updateProduct(number(input, "Ürün ID"), ask(input, "Ad"),
                                ask(input, "Kategori"), number(input, "Kritik stok seviyesi"));
                        case "9" -> data.deleteProduct(number(input, "Ürün ID"));
                        default -> System.out.println("Geçersiz seçim.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Tam sayı girin.");
                } catch (DateTimeParseException e) {
                    System.out.println("Geçerli bir tarih girin (YYYY-MM-DD).");
                } catch (IllegalArgumentException | ArithmeticException e) {
                    System.out.println(e.getMessage());
                } catch (java.util.NoSuchElementException e) {
                    return;
                }
            }
        }
    }
}
