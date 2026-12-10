import io.DataManager;
import model.Product;
import model.StockMovement;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.function.Consumer;

class InventoryPanel extends JPanel {
    private static final String HOME = "Ana Sayfa", PRODUCTS = "Ürünler", IN = "Stok Girişi",
            OUT = "Stok Çıkışı", HISTORY = "Stok Hareketleri", REPORT = "Raporlar";
    private static final Locale TURKISH = Locale.forLanguageTag("tr");
    private final DataManager data;
    private final JLabel title = new JLabel(), message = new JLabel(" ");
    private final JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JPanel body = new JPanel(new BorderLayout(10, 12));
    private final JPanel cards = new JPanel(new GridLayout(1, 3, 12, 0));
    private final JTable table = new JTable();
    private final JTextField search = new JTextField(16);
    private String page;

    InventoryPanel(DataManager data) {
        super(new BorderLayout());
        this.data = data;
        JPanel menu = new JPanel(new GridLayout(7, 1, 5, 5));
        menu.setPreferredSize(new Dimension(180, 650));
        menu.setBackground(new Color(1, 60, 100));
        JLabel logo = new JLabel("  DEPO YÖNETİMİ");
        logo.setForeground(Color.ORANGE);
        menu.add(logo);
        for (String label : new String[]{HOME, PRODUCTS, IN, OUT, HISTORY, REPORT}) {
            JButton nav = button(label, () -> open(label));
            nav.setForeground(Color.WHITE);
            nav.setBackground(new Color(178, 1, 84));
            menu.add(nav);
        }
        add(menu, BorderLayout.WEST);
        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.add(title, BorderLayout.NORTH);
        top.add(cards, BorderLayout.CENTER);
        content.add(top, BorderLayout.NORTH);
        content.add(body, BorderLayout.CENTER);
        content.add(message, BorderLayout.SOUTH);
        add(content, BorderLayout.CENTER);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        search.addActionListener(e -> refresh());
        open(HOME);
    }

    private JButton button(String label, Runnable action) {
        JButton b = new JButton(label);
        b.addActionListener(e -> action.run());
        return b;
    }

    private void open(String next) {
        page = next;
        message.setText(data.hasLegacyHistory() && (next.equals(HOME) || next.equals(HISTORY))
                ? "Parti numarası eksik eski hareketler geçmişte gösterilir. Stok toplamı kayıtlı partilerden hesaplanır."
                : " ");
        title.setText(next.equals(HOME) ? "Depo Stok Yönetimi" : next);
        search.setText("");
        tools.removeAll();
        body.removeAll();
        body.add(tools, BorderLayout.NORTH);
        body.add(new JScrollPane(table), BorderLayout.CENTER);
        if (page.equals(IN) || page.equals(OUT)) {
            boolean entry = page.equals(IN);
            String[] labels = entry ? new String[]{"Ürün ID", "Parti ID", "Miktar", "Giriş tarihi"}
                    : new String[]{"Ürün ID", "Miktar"};
            form(labels, entry ? new String[]{"", "", "", LocalDate.now().toString()} : new String[]{"", ""},
                    entry ? "Girişi kaydet" : "Çıkışı kaydet", values -> {
                        if (entry) data.receive(num(values[0]), num(values[1]), num(values[2]), LocalDate.parse(values[3]));
                        else data.issue(num(values[0]), num(values[1]));
                    });
        } else if (page.equals(HOME) || page.equals(PRODUCTS)) {
            tools.add(new JLabel("Ürün ara"));
            tools.add(search);
            tools.add(button("Ara", this::refresh));
            tools.add(button("Ürün Ekle", () -> productForm(null)));
            if (page.equals(PRODUCTS)) {
                tools.add(button("Düzenle", () -> selected(this::productForm)));
                tools.add(button("Sil", () -> selected(p -> form(new String[0], new String[0],
                        p.getUrunKodu() + " ürününü sil", values -> data.deleteProduct(p.getId())))));
            }
        } else if (page.equals(REPORT)) {
            tools.add(new JLabel("Kritik stok seviyesine ulaşan ürünler"));
        }
        refresh();
        revalidate();
        repaint();
    }

    private void selected(Consumer<Product> handler) {
        int row = table.getSelectedRow();
        if (row < 0) message.setText("Önce tablodan bir ürün seçin.");
        else handler.accept(data.find((String) table.getValueAt(row, 1)));
    }

    private void productForm(Product p) {
        if (p == null) {
            form(new String[]{"Ürün ID", "Kod", "Ad", "Kategori", "Kritik stok"},
                    new String[]{"", "", "", "", "0"}, "Ürünü kaydet",
                    v -> data.addProduct(num(v[0]), v[1], v[2], v[3], num(v[4])));
        } else {
            form(new String[]{"Ad", "Kategori", "Kritik stok"},
                    new String[]{p.getName(), p.getCategory(), String.valueOf(p.getMinStockLevel())},
                    "Değişiklikleri kaydet", v -> data.updateProduct(p.getId(), v[0], v[1], num(v[2])));
        }
    }

    private int num(String value) { return Integer.parseInt(value); }

    private void form(String[] labels, String[] defaults, String submit, Consumer<String[]> save) {
        tools.removeAll();
        message.setText(" ");
        JPanel inputs = new JPanel(new GridLayout(0, 2, 8, 4));
        JTextField[] fields = new JTextField[labels.length];
        for (int i = 0; i < labels.length; i++) {
            fields[i] = new JTextField(defaults[i], 16);
            inputs.add(new JLabel(labels[i]));
            inputs.add(fields[i]);
        }
        inputs.add(button(submit, () -> {
            String[] values = new String[fields.length];
            for (int i = 0; i < fields.length; i++) values[i] = fields[i].getText().trim();
            try {
                save.accept(values);
                open(page);
                message.setText("İşlem kaydedildi.");
            } catch (NumberFormatException ex) {
                message.setText("Sayısal alanlara tam sayı girin.");
            } catch (DateTimeParseException ex) {
                message.setText("Tarihi YYYY-MM-DD biçiminde girin.");
            } catch (IllegalArgumentException | ArithmeticException ex) {
                message.setText(ex.getMessage());
            } catch (UncheckedIOException ex) {
                removeAll();
                add(new JLabel("Kayıt hatası. Uygulamayı kapatıp yeniden açın: " + ex.getMessage()));
                revalidate();
                repaint();
            }
        }));
        inputs.add(button("Vazgeç", () -> open(page)));
        tools.add(inputs);
        tools.revalidate();
        tools.repaint();
    }

    private void refresh() {
        long total = 0;
        int criticalCount = 0;
        for (Product p : data.getProducts()) {
            total += p.getStokMiktari();
            if (critical(p)) criticalCount++;
        }
        cards.removeAll();
        card("Ürün Çeşidi", data.getProducts().size());
        card("Toplam Stok", total);
        card("Kritik Stok", criticalCount);
        boolean movements = page.equals(HISTORY);
        String[] columns = movements ? new String[]{"Hareket ID", "Tarih", "Tür", "Ürün ID", "Parti ID", "Miktar"}
                : new String[]{"ID", "Ürün Kodu", "Ürün Adı", "Kategori", "Miktar", "Kritik Seviye"};
        DefaultTableModel rows = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        if (movements) {
            for (StockMovement m : data.getMovementHistory().getMovementsNewestFirst())
                rows.addRow(new Object[]{m.getMovementId(), m.getDate(), m.getType(), m.getProductId(),
                        m.hasBatch() ? m.getBatchId() : "Bilinmiyor", m.getQuantity()});
        } else {
            String query = search.getText().trim().toLowerCase(TURKISH);
            for (Product p : data.getProducts()) {
                if (page.equals(REPORT) && !critical(p)) continue;
                if (!p.getName().toLowerCase(TURKISH).contains(query)
                        && !p.getProductCode().toLowerCase(TURKISH).contains(query)) continue;
                rows.addRow(new Object[]{p.getId(), p.getProductCode(), p.getName(), p.getCategory(),
                        p.getStokMiktari(), p.getMinStockLevel()});
            }
        }
        table.setModel(rows);
        cards.revalidate();
        cards.repaint();
    }

    private boolean critical(Product p) { return p.getStokMiktari() <= p.getMinStockLevel(); }

    private void card(String label, long value) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        card.add(new JLabel(label));
        JLabel count = new JLabel(Long.toString(value));
        count.setFont(count.getFont().deriveFont(Font.BOLD, 24f));
        card.add(count);
        cards.add(card);
    }
}
