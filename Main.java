import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

import model.StockBatch;

public class Main {

    private static ArrayList<Product> urunler = new ArrayList<>();
    private static StockManager stokYoneticisi = new StockManager();
    private static int partiNo = 1;

    private static JFrame pencere;
    private static CardLayout sayfalar = new CardLayout();
    private static JPanel sayfaAlani = new JPanel(sayfalar);
    private static String aktifSayfa = "urunler";
    private static JLabel baslik = new JLabel("Depo Stok Yönetimi");
    private static JLabel urunCesidiDeger = new JLabel("0");
    private static JLabel toplamStokDeger = new JLabel("0");
    private static JLabel kritikDeger = new JLabel("0");
    private static JTextField arama = new JTextField(20);

    private static DefaultTableModel model = tabloModeli("Ürün Kodu", "Ürün Adı", "Kategori", "Miktar", "Durum");
    private static DefaultTableModel hareketModel = tabloModeli("Parti No", "Ürün", "Giriş Tarihi", "İlk Miktar", "Kalan");
    private static DefaultTableModel raporModel = tabloModeli("Ürün Kodu", "Ürün Adı", "Miktar", "Kritik Seviye");
    private static JTable tablo = new JTable(model);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            pencere = new JFrame("Depo Stok Yönetim Sistemi");
            pencere.setSize(1000, 650);
            pencere.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            pencere.setLocationRelativeTo(null);
            pencere.setLayout(new BorderLayout());

            JPanel menu = new JPanel();
            menu.setBackground(new Color(1, 60, 100));
            menu.setPreferredSize(new Dimension(200, 650));
            menu.setLayout(new GridLayout(7, 1, 5, 5));

            JLabel logo = new JLabel("  DEPO YÖNETİMİ");
            logo.setForeground(Color.ORANGE);
            logo.setFont(new Font("Arial", Font.BOLD, 17));
            menu.add(logo);

            JButton btnAna = menuButonu("Ana Sayfa");
            JButton btnUrunler = menuButonu("Ürünler");
            JButton btnGiris = menuButonu("Stok Girişi");
            JButton btnCikis = menuButonu("Stok Çıkışı");
            JButton btnHareket = menuButonu("Stok Hareketleri");
            JButton btnRapor = menuButonu("Raporlar");
            menu.add(btnAna);
            menu.add(btnUrunler);
            menu.add(btnGiris);
            menu.add(btnCikis);
            menu.add(btnHareket);
            menu.add(btnRapor);

            JPanel icerik = new JPanel(new BorderLayout(15, 15));
            icerik.setBackground(new Color(245, 247, 250));
            icerik.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            baslik.setFont(new Font("Arial", Font.BOLD, 26));
            icerik.add(baslik, BorderLayout.NORTH);

            JPanel kartlar = new JPanel(new GridLayout(1, 3, 12, 12));
            kartlar.setOpaque(false);
            kartlar.add(ozetKarti("Ürün Çeşidi", urunCesidiDeger));
            kartlar.add(ozetKarti("Toplam Stok", toplamStokDeger));
            kartlar.add(ozetKarti("Kritik Stok", kritikDeger));

            tablo.setRowHeight(30);
            tablo.setFont(new Font("Arial", Font.PLAIN, 14));
            tablo.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
            tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

            JTable hareketTablo = new JTable(hareketModel);
            hareketTablo.setRowHeight(30);
            hareketTablo.setFont(new Font("Arial", Font.PLAIN, 14));
            hareketTablo.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

            JTable raporTablo = new JTable(raporModel);
            raporTablo.setRowHeight(30);
            raporTablo.setFont(new Font("Arial", Font.PLAIN, 14));
            raporTablo.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

            JPanel aramaPaneli = new JPanel(new FlowLayout(FlowLayout.LEFT));
            aramaPaneli.setOpaque(false);
            JButton araButonu = new JButton("Ara");
            JButton ekleButonu = new JButton("Ürün Ekle");
            JButton kaldirButonu = new JButton("Ürünü Kaldır"); // YENİ
            aramaPaneli.add(new JLabel("Ürün ara:"));
            aramaPaneli.add(arama);
            aramaPaneli.add(araButonu);
            aramaPaneli.add(ekleButonu);
            aramaPaneli.add(kaldirButonu); // YENİ

            JPanel urunSayfasi = new JPanel(new BorderLayout(10, 15));
            urunSayfasi.setOpaque(false);
            urunSayfasi.add(aramaPaneli, BorderLayout.NORTH);
            urunSayfasi.add(new JScrollPane(tablo), BorderLayout.CENTER);

            sayfaAlani.setOpaque(false);
            sayfaAlani.add(urunSayfasi, "urunler");
            sayfaAlani.add(new JScrollPane(hareketTablo), "hareket");
            sayfaAlani.add(new JScrollPane(raporTablo), "rapor");

            JPanel ortaAlan = new JPanel(new BorderLayout(10, 15));
            ortaAlan.setOpaque(false);
            ortaAlan.add(kartlar, BorderLayout.NORTH);
            ortaAlan.add(sayfaAlani, BorderLayout.CENTER);
            icerik.add(ortaAlan, BorderLayout.CENTER);

            pencere.add(menu, BorderLayout.WEST);
            pencere.add(icerik, BorderLayout.CENTER);

            btnAna.addActionListener(e -> sayfaGoster("urunler", "Depo Stok Yönetimi"));
            btnUrunler.addActionListener(e -> sayfaGoster("urunler", "Ürünler"));
            btnGiris.addActionListener(e -> stokGirisi());
            btnCikis.addActionListener(e -> stokCikisi());
            btnHareket.addActionListener(e -> sayfaGoster("hareket", "Stok Hareketleri"));
            btnRapor.addActionListener(e -> sayfaGoster("rapor", "Raporlar: Kritik Stoktaki Ürünler"));
            araButonu.addActionListener(e -> urunAra());
            arama.addActionListener(e -> urunAra());
            ekleButonu.addActionListener(e -> urunEkle());
            kaldirButonu.addActionListener(e -> urunKaldir()); // YENİ

            yenile();
            pencere.setVisible(true);
        });
    }

    private static void urunAra() {
        yenile();
        if (!arama.getText().trim().isEmpty() && model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(pencere, "Bu ürün mevcut değil.");
        }
    }

    private static void urunEkle() {
        JTextField kod = new JTextField();
        JTextField ad = new JTextField();
        JTextField kategori = new JTextField();
        JTextField kritik = new JTextField("10");
        Object[] form = {"Ürün Kodu:", kod, "Ürün Adı:", ad, "Kategori:", kategori, "Kritik Seviye:", kritik};

        int sonuc = JOptionPane.showConfirmDialog(pencere, form, "Ürün Ekle", JOptionPane.OK_CANCEL_OPTION);
        if (sonuc != JOptionPane.OK_OPTION) {
            return;
        }

        String kodYazi = kod.getText().trim();
        String adYazi = ad.getText().trim();
        String kategoriYazi = kategori.getText().trim();
        if (kodYazi.isEmpty() || adYazi.isEmpty() || kategoriYazi.isEmpty()) {
            JOptionPane.showMessageDialog(pencere, "Kod, ad ve kategori boş olamaz.");
            return;
        }

        for (Product p : urunler) {
            if (p.getUrunKodu().equalsIgnoreCase(kodYazi)) {
                JOptionPane.showMessageDialog(pencere, "Bu ürün kodu zaten var.");
                return;
            }
        }

        try {
            int kritikSeviye = Integer.parseInt(kritik.getText().trim());
            if (kritikSeviye < 0) {
                JOptionPane.showMessageDialog(pencere, "Kritik seviye negatif olamaz.");
                return;
            }

            urunler.add(new Product(urunler.size() + 1, kodYazi, adYazi, kategoriYazi, kritikSeviye, 0));
            arama.setText("");
            aktifSayfa = "urunler";
            sayfalar.show(sayfaAlani, "urunler");
            yenile();

            for (int i = 0; i < model.getRowCount(); i++) {
                if (model.getValueAt(i, 0).equals(kodYazi)) {
                    tablo.setRowSelectionInterval(i, i);
                    break;
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(pencere, "Kritik seviye tam sayı olmalı.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(pencere, e.getMessage());
        }
    }

    // YENİ: tabloda seçili ürünü listeden kaldırır
    private static void urunKaldir() {
        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            JOptionPane.showMessageDialog(pencere, "Ürün seçilmedi.");
            return;
        }

        String kod = (String) model.getValueAt(satir, 0);
        for (Product p : urunler) {
            if (p.getUrunKodu().equals(kod)) {
                urunler.remove(p);
                break;
            }
        }
        yenile();
    }

    private static void stokGirisi() {
        Product urun = seciliUrun();
        if (urun == null) {
            return;
        }

        JTextField miktar = new JTextField();
        JTextField tarih = new JTextField(LocalDate.now().toString());
        Object[] form = {"Miktar:", miktar, "Giriş Tarihi (YYYY-AA-GG):", tarih};

        int sonuc = JOptionPane.showConfirmDialog(pencere, form, "Stok Girişi: " + urun.getUrunAdi(),
                JOptionPane.OK_CANCEL_OPTION);
        if (sonuc != JOptionPane.OK_OPTION) {
            return;
        }

        String tarihYazi = tarih.getText().trim();
        try {
            int adet = Integer.parseInt(miktar.getText().trim());
            if (adet <= 0) {
                JOptionPane.showMessageDialog(pencere, "Miktar sıfırdan büyük olmalı.");
                return;
            }
            if (tarihYazi.isEmpty()) {
                JOptionPane.showMessageDialog(pencere, "Tarih boş olamaz.");
                return;
            }

            LocalDate.parse(tarihYazi);

            StockBatch parti = new StockBatch(partiNo, urun.getId(), adet, tarihYazi);
            stokYoneticisi.addBatch(parti);
            partiNo++;
            urun.setStokMiktari(stokYoneticisi.getTotalStock(urun.getId()));
            yenile();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(pencere, "Miktar tam sayı olmalı.");
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(pencere, "Tarihi YYYY-AA-GG formatında girin.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(pencere, e.getMessage());
        }
    }

    private static void stokCikisi() {
        Product urun = seciliUrun();
        if (urun == null) {
            return;
        }

        String yazi = JOptionPane.showInputDialog(pencere, "Çıkış miktarı (" + urun.getUrunAdi() + "):",
                "Stok Çıkışı", JOptionPane.QUESTION_MESSAGE);
        if (yazi == null) {
            return;
        }

        try {
            int adet = Integer.parseInt(yazi.trim());
            if (adet <= 0) {
                JOptionPane.showMessageDialog(pencere, "Miktar sıfırdan büyük olmalı.");
                return;
            }

            if (stokYoneticisi.removeStock(urun.getId(), adet)) {
                urun.setStokMiktari(stokYoneticisi.getTotalStock(urun.getId()));
                yenile();
            } else {
                JOptionPane.showMessageDialog(pencere, "Geçersiz miktar veya yetersiz stok.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(pencere, "Miktar tam sayı olmalı.");
        }
    }

    private static Product seciliUrun() {
        if (!aktifSayfa.equals("urunler")) {
            sayfaGoster("urunler", "Ürünler");
            JOptionPane.showMessageDialog(pencere, "Önce Ürünler tablosundan bir ürün seçin.");
            return null;
        }

        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            JOptionPane.showMessageDialog(pencere, "Önce Ürünler tablosundan bir ürün seçin.");
            return null;
        }

        String kod = (String) model.getValueAt(satir, 0);
        for (Product p : urunler) {
            if (p.getUrunKodu().equals(kod)) {
                return p;
            }
        }
        return null;
    }

    private static void yenile() {
        String aranan = arama.getText().trim().toLowerCase();
        int eskiSatir = tablo.getSelectedRow();
        String seciliKod = null;
        if (eskiSatir != -1) {
            seciliKod = (String) model.getValueAt(eskiSatir, 0);
        }

        model.setRowCount(0);
        raporModel.setRowCount(0);
        int toplam = 0;
        int kritikSayisi = 0;

        for (Product p : urunler) {
            toplam += p.getStokMiktari();
            boolean kritik = p.getStokMiktari() <= p.getKritikStokSeviyesi();
            if (kritik) {
                kritikSayisi++;
                raporModel.addRow(new Object[]{p.getUrunKodu(), p.getUrunAdi(),
                        p.getStokMiktari(), p.getKritikStokSeviyesi()});
            }

            String urunAd = p.getUrunAdi().trim().toLowerCase();
            String urunKod = p.getUrunKodu().trim().toLowerCase();
            if (aranan.isEmpty() || urunAd.equals(aranan) || urunKod.equals(aranan)) {
                model.addRow(new Object[]{p.getUrunKodu(), p.getUrunAdi(), p.getKategori(),
                        p.getStokMiktari(), kritik ? "KRİTİK" : "Normal"});
            }
        }

        if (seciliKod != null) {
            for (int i = 0; i < model.getRowCount(); i++) {
                if (model.getValueAt(i, 0).equals(seciliKod)) {
                    tablo.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }

        hareketModel.setRowCount(0);
        for (StockBatch b : stokYoneticisi.getBatchesSortedByDate()) {
            hareketModel.addRow(new Object[]{b.getBatchId(), urunAdi(b.getProductId()),
                    b.getEntryDate(), b.getInitialQuantity(), b.getCurrentQuantity()});
        }

        urunCesidiDeger.setText(String.valueOf(urunler.size()));
        toplamStokDeger.setText(String.valueOf(toplam));
        kritikDeger.setText(String.valueOf(kritikSayisi));
    }

    private static String urunAdi(int urunId) {
        for (Product p : urunler) {
            if (p.getId() == urunId) {
                return p.getUrunAdi();
            }
        }
        return "?";
    }

    private static void sayfaGoster(String ad, String yeniBaslik) {
        aktifSayfa = ad;
        sayfalar.show(sayfaAlani, ad);
        baslik.setText(yeniBaslik);
        yenile();
    }

    private static DefaultTableModel tabloModeli(String... sutunlar) {
        return new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }
        };
    }

    private static JButton menuButonu(String metin) {
        JButton buton = new JButton(metin);
        buton.setForeground(Color.WHITE);
        buton.setBackground(new Color(178, 1, 84));
        buton.setFocusPainted(false);
        return buton;
    }

    private static JPanel ozetKarti(String yazi, JLabel deger) {
        JPanel kart = new JPanel(new GridLayout(2, 1, 5, 5));
        kart.setBackground(Color.WHITE);
        kart.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 232)),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel etiket = new JLabel(yazi);
        etiket.setForeground(new Color(90, 100, 115));
        deger.setFont(new Font("Arial", Font.BOLD, 24));

        kart.add(etiket);
        kart.add(deger);
        return kart;
    }
}