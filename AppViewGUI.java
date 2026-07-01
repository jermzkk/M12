import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AppViewGUI {
    
    // DEKLARASI GLOBAL MVC
    // 1. Controller / Model Bridger
    private HeroDAO heroDAO = new HeroDAO(); 
    
    // 2. Komponen Input
    private JTextField txtNama = new JTextField(15);
    private JTextField txtLevel = new JTextField(15);
    private JButton btnSimpan = new JButton("Simpan ke DB");
    
    // 3. Komponen JTable & Modelnya (Otak Tabel)
    private DefaultTableModel tableModel;
    private JTable tableHero;

    // Main Method sebagai trigger nyala aplikasi
    public static void main(String[] args) {
        new AppViewGUI().buildUI();
    }

    public void buildUI() {
        JFrame frame = new JFrame("Database Guild Manager");
        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // PANEL ATAS: Form Input (Pakai GridLayout biar simetris)
        JPanel panelInput = new JPanel(new GridLayout(3, 2, 5, 5));
        panelInput.add(new JLabel(" Nama Hero:"));
        panelInput.add(txtNama);
        panelInput.add(new JLabel(" Level:"));
        panelInput.add(txtLevel);
        panelInput.add(new JLabel("")); // Kosong sbg spacer
        panelInput.add(btnSimpan);

        // PANEL TENGAH: JTable Configuration
        String[] kolom = {"ID", "Nama Hero", "Level"};
        tableModel = new DefaultTableModel(kolom, 0); // Otak tabel 0 baris
        tableHero = new JTable(tableModel); // Tubuh tabel disuntik otak
        
        // JTable WAJIB dibungkus JScrollPane biar headernya muncul & bisa discroll!
        JScrollPane scrollPane = new JScrollPane(tableHero);

        // MENYATUKAN KE FRAME (BorderLayout)
        frame.add(panelInput, BorderLayout.NORTH);  // Form taruh Atas
        frame.add(scrollPane, BorderLayout.CENTER); // Scroll Tabel taruh Tengah

        // Panggil Event Listener & Initial Data Load (Kita buat bentar lagi)
        initListeners();
        loadDataTabel();

        frame.setVisible(true); // Munculkan di akhir!
    }

    // Method Refresh UI (Sinkronisasi Tabel)
    private void loadDataTabel() {
        
        // 1. CLEAR TABLE (Wajib! Biar data lama gak numpuk saat direfresh)
        tableModel.setRowCount(0);

        // 2. Minta List Data dari Database via DAO
        List<Hero> daftarData = heroDAO.ambilSemuaHero();

        // 3. Looping data List, jadikan Object Array, lalu addRow ke TableModel
        for (Hero h : daftarData) {
            // Membungkus 3 tipe data berbeda ke dalam 1 Array Object
            Object[] barisTabel = {
                h.getId(), 
                h.getNama(), 
                h.getLevel()
            };
            
            tableModel.addRow(barisTabel); // Baris muncul di UI JTable!
        }
    }

     private void initListeners() {
        
        // RADAR PENDENGAR KLIK TOMBOL SIMPAN
        btnSimpan.addActionListener(e -> {
            try {
                // 1. Sedot input dari form textfield
                String nama = txtNama.getText();
                // Ingat! getText() ngasih String, padahal level itu int. Wajib parsing!
                int level = Integer.parseInt(txtLevel.getText());
                
                // 2. Bungkus ke Entity Object
                Hero hBaru = new Hero(nama, level);
                
                // 3. Suruh DAO insert ke Database!
                heroDAO.simpanPahlawan(hBaru);
                
                // 4. Kasi tau User pakai Pop-Up
                JOptionPane.showMessageDialog(null, "Insert Database Sukses!");
                
                // 5. Bersihkan form & REFRESH TABEL (Biar data barunya nongol!)
                txtNama.setText("");
                txtLevel.setText("");
                loadDataTabel(); 
                
            } catch (NumberFormatException ex) {
                // Menangkap error jika user ngisi huruf di kolom Level (angka)
                JOptionPane.showMessageDialog(null, "Level Wajib Angka Bos!");
            }
        });
    }
// Kurung tutup Class AppViewGUI ada di sini
}