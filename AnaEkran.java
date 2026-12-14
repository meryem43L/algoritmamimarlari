import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import model.StockBatch;

public class AnaEkran extends JFrame {

    private ArrayList<Product> urunler = new ArrayList<>();
    private StockManager stokYoneticisi = new StockManager();
    private int partiNo = 1;

    private JTextField txtKod = new JTextField();
    private JTextField txtAd = new JTextField();
    private JTextField txtKategori = new JTextField();
    private JTextField txtKritik = new JTextField();
    private JTextField txtMiktar = new JTextField();
    private JTextField txtTarih = new JTextField(LocalDate.now().toString());

    private DefaultTableModel model = new DefaultTableModel(
            new String[] {"ID", "Kod", "Ad", "Kategori", "Stok", "Durum"}, 0) {
        public boolean isCellEditable(int satir, int sutun) {
            return false;
        }
    };
    private JTable tablo = new JTable(model);

    public AnaEkran() {
        setTitle("Stok Yönetim Sistemi");
        setSize(800, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Üst kısım: giriş alanları
        JPanel ust = new JPanel(new GridLayout(3, 4, 5, 5));
        ust.add(new JLabel("Ürün Kodu:"));
        ust.add(txtKod);
        ust.add(new JLabel("Ürün Adı:"));
        ust.add(txtAd);
        ust.add(new JLabel("Kategori:"));
        ust.add(txtKategori);
        ust.add(new JLabel("Kritik Seviye:"));
        ust.add(txtKritik);
        ust.add(new JLabel("Miktar:"));
        ust.add(txtMiktar);
        ust.add(new JLabel("Tarih (YYYY-AA-GG):"));
        ust.add(txtTarih);

        // Alt kısım: butonlar
        JButton btnEkle = new JButton("Ürün Ekle");
        JButton btnGiris = new JButton("Stok Girişi");
        JButton btnCikis = new JButton("Stok Çıkışı");
        JButton btnParti = new JButton("Partileri Göster");

        btnEkle.addActionListener(e -> urunEkle());
        btnGiris.addActionListener(e -> stokGirisi());
        btnCikis.addActionListener(e -> stokCikisi());
        btnParti.addActionListener(e -> partileriGoster());

        JPanel alt = new JPanel();
        alt.add(btnEkle);
        alt.add(btnGiris);
        alt.add(btnCikis);
        alt.add(btnParti);

        add(ust, BorderLayout.NORTH);
        add(new JScrollPane(tablo), BorderLayout.CENTER);
        add(alt, BorderLayout.SOUTH);
    }

    private void urunEkle() {
        String kod = txtKod.getText().trim();
        String ad = txtAd.getText().trim();
        String kategori = txtKategori.getText().trim();

        if (kod.isEmpty() || ad.isEmpty() || kategori.isEmpty()) {
            mesaj("Kod, ad ve kategori boş olamaz.");
            return;
        }
        for (Product p : urunler) {
            if (p.getUrunKodu().equalsIgnoreCase(kod)) {
                mesaj("Bu ürün kodu zaten var.");
                return;
            }
        }
        try {
            int kritik = Integer.parseInt(txtKritik.getText().trim());
            urunler.add(new Product(urunler.size() + 1, kod, ad, kategori, kritik, 0));
            tabloyuYenile();
        } catch (NumberFormatException e) {
            mesaj("Kritik seviye sayı olmalı.");
        }
    }

    private void stokGirisi() {
        Product urun = seciliUrun();
        if (urun == null) {
            return;
        }
        try {
            int miktar = Integer.parseInt(txtMiktar.getText().trim());
            if (miktar <= 0) {
                mesaj("Miktar sıfırdan büyük olmalı.");
                return;
            }
            StockBatch parti = new StockBatch(partiNo, urun.getId(), miktar, txtTarih.getText().trim());
            stokYoneticisi.addBatch(parti);
            partiNo++;
            urun.setStokMiktari(stokYoneticisi.getTotalStock(urun.getId()));
            tabloyuYenile();
        } catch (NumberFormatException e) {
            mesaj("Miktar sayı olmalı.");
        } catch (IllegalArgumentException e) {
            mesaj(e.getMessage());
        }
    }

    private void stokCikisi() {
        Product urun = seciliUrun();
        if (urun == null) {
            return;
        }
        try {
            int miktar = Integer.parseInt(txtMiktar.getText().trim());
            if (stokYoneticisi.removeStock(urun.getId(), miktar)) {
                urun.setStokMiktari(stokYoneticisi.getTotalStock(urun.getId()));
                tabloyuYenile();
            } else {
                mesaj("Geçersiz miktar veya yetersiz stok.");
            }
        } catch (NumberFormatException e) {
            mesaj("Miktar sayı olmalı.");
        }
    }

    private void partileriGoster() {
        Product urun = seciliUrun();
        if (urun == null) {
            return;
        }
        String liste = "";
        for (StockBatch parti : stokYoneticisi.getBatchesByProduct(urun.getId())) {
            liste += "Parti " + parti.getBatchId() + " | Tarih: " + parti.getEntryDate()
                    + " | Kalan: " + parti.getCurrentQuantity() + "\n";
        }
        mesaj(liste.isEmpty() ? "Bu ürüne ait parti yok." : liste);
    }

    private Product seciliUrun() {
        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            mesaj("Lütfen tablodan bir ürün seçin.");
            return null;
        }
        return urunler.get(satir);
    }

    private void tabloyuYenile() {
        int secili = tablo.getSelectedRow();
        model.setRowCount(0);
        for (Product p : urunler) {
            String durum = p.getStokMiktari() <= p.getKritikStokSeviyesi() ? "KRİTİK" : "Normal";
            model.addRow(new Object[] {p.getId(), p.getUrunKodu(), p.getUrunAdi(),
                    p.getKategori(), p.getStokMiktari(), durum});
        }
        if (secili != -1) {
            tablo.setRowSelectionInterval(secili, secili);
        }
    }

    private void mesaj(String metin) {
        JOptionPane.showMessageDialog(this, metin);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AnaEkran().setVisible(true));
    }
}