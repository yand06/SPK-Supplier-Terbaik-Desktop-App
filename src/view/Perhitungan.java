package view;

import component.CustomCellRenderer;
import component.CustomHeaderRenderer;
import config.connection;
import java.awt.Color;
import java.awt.Dimension;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class Perhitungan extends javax.swing.JPanel {

    private final Connection con = new connection().connect();

    public Perhitungan() {
        initComponents();
        setBackground(new Color(0, 0, 0, 0));
        customTable();
        loadDataBobotSupplier();
        loadNormalisasiData();
        loadHasilPeringkat();
    }

    private void customTable() {
        JTable[] tabelArray
                = {
                    tabelBobotSupplier, tabelNormalisasi, tabelHasilAkhir
                };

        for (JTable tabel : tabelArray) {
            tabel.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
            tabel.setDefaultRenderer(Object.class, new CustomCellRenderer());
            tabel.getTableHeader().setReorderingAllowed(false);
            tabel.getTableHeader().setResizingAllowed(false);
            tabel.getTableHeader().setPreferredSize(new Dimension(0, 30));
        }
    }

    private void loadDataBobotSupplier() {
        String sql = "SELECT b.id_bobotSupplier,b.c1, b.c2, b.c3, b.c4, b.c5, s.supplier_id,s.supplier_name "
                + "FROM bobot_supplier b "
                + "JOIN data_supplier s ON b.supplier_id = s.supplier_id";
        DefaultTableModel model = (DefaultTableModel) tabelBobotSupplier.getModel();
        model.setRowCount(0);

        try {
            ResultSet hasil;
            try (Statement stat = con.createStatement()) {
                hasil = stat.executeQuery(sql);
                while (hasil.next()) {
                    String idBobot = hasil.getString("id_bobotSupplier");
                    String idSupplier = hasil.getString("supplier_id");
                    String namaSupplier = hasil.getString("supplier_name");
                    String c1 = String.format("%.2f", hasil.getDouble("c1"));
                    String c2 = String.format("%.2f", hasil.getDouble("c2"));
                    String c3 = String.format("%.2f", hasil.getDouble("c3"));
                    String c4 = String.format("%.2f", hasil.getDouble("c4"));
                    String c5 = String.format("%.2f", hasil.getDouble("c5"));

                    // Menambahkan data ke tabelBobotSupplier
                    String[] data = {
                        idBobot, idSupplier, namaSupplier, c1, c2, c3, c4, c5
                    };
                    model.addRow(data);
                }
            }
            hasil.close();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println(e);
        }
    }

    private void loadNormalisasiData() {
        DefaultTableModel model = (DefaultTableModel) tabelNormalisasi.getModel();
        model.setRowCount(0);
        String sql = "SELECT "
                + "ds.supplier_name, "
                + "MAX(CASE WHEN n.kriteria_id = 'C1' THEN n.nilai_normalisasi ELSE NULL END) AS C1, "
                + "MAX(CASE WHEN n.kriteria_id = 'C2' THEN n.nilai_normalisasi ELSE NULL END) AS C2, "
                + "MAX(CASE WHEN n.kriteria_id = 'C3' THEN n.nilai_normalisasi ELSE NULL END) AS C3, "
                + "MAX(CASE WHEN n.kriteria_id = 'C4' THEN n.nilai_normalisasi ELSE NULL END) AS C4, "
                + "MAX(CASE WHEN n.kriteria_id = 'C5' THEN n.nilai_normalisasi ELSE NULL END) AS C5 "
                + "FROM "
                + "normalisasi n "
                + "JOIN "
                + "data_supplier ds ON n.supplier_id = ds.supplier_id "
                + "GROUP BY "
                + "ds.supplier_id, ds.supplier_name";
        try (Statement stat = con.createStatement(); ResultSet rs = stat.executeQuery(sql)) {
            while (rs.next()) {
                String namaSupplier = rs.getString("supplier_name");
                String c1 = String.format("%.2f", rs.getDouble("c1"));
                String c2 = String.format("%.2f", rs.getDouble("c2"));
                String c3 = String.format("%.2f", rs.getDouble("c3"));
                String c4 = String.format("%.2f", rs.getDouble("c4"));
                String c5 = String.format("%.2f", rs.getDouble("c5"));
                model.addRow(new Object[]{namaSupplier, c1, c2, c3, c4, c5});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void loadHasilPeringkat() {
        DefaultTableModel model = (DefaultTableModel) tabelHasilAkhir.getModel();
        model.setRowCount(0);

        String sql = "SELECT h.supplier_id, s.supplier_name, h.nilai_akhir, ROW_NUMBER() OVER (ORDER BY h.nilai_akhir DESC) as ranking "
                + "FROM hasil_saw_supplier h "
                + "JOIN data_supplier s ON h.supplier_id = s.supplier_id "
                + "ORDER BY ranking";

        try (Statement stat = con.createStatement(); ResultSet rs = stat.executeQuery(sql)) {
            int no = 1;
            while (rs.next()) {
                String idSupplier = rs.getString("supplier_id");
                String namaSupplier = rs.getString("supplier_name");
                String nilaiAkhir = String.format("%.4f", rs.getDouble("nilai_akhir"));
                int ranking = no++;

                model.addRow(new Object[]{idSupplier, namaSupplier, nilaiAkhir, ranking});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void normalisasiData() {
        try {
            con.setAutoCommit(false);

            // Hapus data normalisasi lama
            String deleteSql = "DELETE FROM normalisasi";
            try (Statement deleteStmt = con.createStatement()) {
                deleteStmt.executeUpdate(deleteSql);
            }

            // Ambil informasi jenis kriteria dan nilai maksimum/minimum dari database
            String kriteriaSql = "SELECT id_kriteria, jenis_kriteria FROM data_kriteria ORDER BY id_kriteria";
            Map<String, String> jenisKriteria = new HashMap<>();
            Map<String, Double> maxKriteria = new HashMap<>();
            Map<String, Double> minKriteria = new HashMap<>();

            try (Statement kriteriaStmt = con.createStatement(); ResultSet kriteriaRs = kriteriaStmt.executeQuery(kriteriaSql)) {
                while (kriteriaRs.next()) {
                    String kode = kriteriaRs.getString("id_kriteria");
                    String jenis = kriteriaRs.getString("jenis_kriteria");
                    jenisKriteria.put(kode, jenis);

                    // Ambil nilai maksimum dan minimum untuk setiap kriteria
                    String extremeSql = "SELECT MAX(" + kode + ") AS max_val, MIN(" + kode + ") AS min_val FROM bobot_supplier";
                    try (Statement extremeStmt = con.createStatement(); ResultSet extremeRs = extremeStmt.executeQuery(extremeSql)) {
                        if (extremeRs.next()) {
                            maxKriteria.put(kode, extremeRs.getDouble("max_val"));
                            minKriteria.put(kode, extremeRs.getDouble("min_val"));
                        }
                    }
                }
            }

            // Ambil data dari tabel bobot_supplier
            String sql = "SELECT supplier_id, c1, c2, c3, c4, c5 FROM bobot_supplier";
            try (Statement selectStmt = con.createStatement(); ResultSet rs = selectStmt.executeQuery(sql)) {

                String insertSql = "INSERT INTO normalisasi (supplier_id, kriteria_id, nilai_normalisasi) VALUES (?, ?, ?)";
                try (PreparedStatement pstmt = con.prepareStatement(insertSql)) {
                    while (rs.next()) {
                        String supplierId = rs.getString("supplier_id");
                        double c1 = rs.getDouble("c1");
                        double c2 = rs.getDouble("c2");
                        double c3 = rs.getDouble("c3");
                        double c4 = rs.getDouble("c4");
                        double c5 = rs.getDouble("c5");

                        // Normalisasi sesuai jenis kriteria
                        double normC1 = normalisasiNilai(c1, maxKriteria.get("C1"), minKriteria.get("C1"), jenisKriteria.get("C1"), "Benefit");
                        double normC2 = normalisasiNilai(c2, maxKriteria.get("C2"), minKriteria.get("C2"), jenisKriteria.get("C2"), "Cost");
                        double normC3 = normalisasiNilai(c3, maxKriteria.get("C3"), minKriteria.get("C3"), jenisKriteria.get("C3"), "Benefit");
                        double normC4 = normalisasiNilai(c4, maxKriteria.get("C4"), minKriteria.get("C4"), jenisKriteria.get("C4"), "Benefit");
                        double normC5 = normalisasiNilai(c5, maxKriteria.get("C5"), minKriteria.get("C5"), jenisKriteria.get("C5"), "Cost");

                        // Insert data normalisasi
                        String[] criteria = {"C1", "C2", "C3", "C4", "C5"};
                        double[] normalizedValues = {normC1, normC2, normC3, normC4, normC5};

                        for (int i = 0; i < criteria.length; i++) {
                            pstmt.setString(1, supplierId);
                            pstmt.setString(2, criteria[i]);
                            pstmt.setDouble(3, normalizedValues[i]);
                            pstmt.executeUpdate();
                        }
                    }
                }
            }

            con.commit();
            loadNormalisasiData();
            JOptionPane.showMessageDialog(this,
                    "Data berhasil dinormalisasi sesuai aturan SAW!\n"
                    + "Benefit: semakin besar semakin baik\n"
                    + "Cost: semakin kecil semakin baik",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException e) {
            try {
                con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            JOptionPane.showMessageDialog(this,
                    "Gagal melakukan normalisasi: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } finally {
            try {
                con.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

// Fungsi normalisasi sesuai dengan jenis kriteria
    private double normalisasiNilai(double nilai, double max, double min, String jenisDb, String jenisDefault) {
        String jenis = (jenisDb != null && !jenisDb.isEmpty()) ? jenisDb : jenisDefault;

        if (jenis.equalsIgnoreCase("Benefit")) {
            // Untuk kriteria Benefit: semakin besar semakin baik
            // Rumus yang benar adalah nilai / max(nilai)
            if (max == 0) {
                return 0;
            }
            return nilai / max; // Gunakan Max untuk Benefit

        } else if (jenis.equalsIgnoreCase("Cost")) {
            // Untuk kriteria Cost: semakin kecil semakin baik
            // Rumus yang benar adalah min(nilai) / nilai
            if (nilai == 0) {
                return 1.0; // Nilai 0 adalah yang terbaik untuk Cost
            }
            if (min == 0) {
                return 1.0; // Jika min = 0, nilai 0 mendapat skor tertinggi
            }
            return min / nilai; // Gunakan Min untuk Cost

        } else {
            // Default ke Benefit jika jenis tidak dikenal
            if (max == 0) {
                return 0;
            }
            return nilai / max; // Gunakan Max untuk Benefit
        }
    }

    private void hitungPeringkatSAW() {
        try {
            double[] bobot = getBobotKriteria();

            // Validasi bobot
            if (bobot.length != 5) {
                JOptionPane.showMessageDialog(this,
                        "Error: Jumlah bobot kriteria tidak sesuai (harus 5 kriteria)",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String truncateSql = "DELETE FROM hasil_saw_supplier";
            try (Statement truncateStat = con.createStatement()) {
                truncateStat.execute(truncateSql);
            }

            String selectSql = "SELECT "
                    + "n.supplier_id, "
                    + "MAX(CASE WHEN n.kriteria_id = 'C1' THEN n.nilai_normalisasi ELSE 0 END) AS C1, "
                    + "MAX(CASE WHEN n.kriteria_id = 'C2' THEN n.nilai_normalisasi ELSE 0 END) AS C2, "
                    + "MAX(CASE WHEN n.kriteria_id = 'C3' THEN n.nilai_normalisasi ELSE 0 END) AS C3, "
                    + "MAX(CASE WHEN n.kriteria_id = 'C4' THEN n.nilai_normalisasi ELSE 0 END) AS C4, "
                    + "MAX(CASE WHEN n.kriteria_id = 'C5' THEN n.nilai_normalisasi ELSE 0 END) AS C5 "
                    + "FROM normalisasi n "
                    + "GROUP BY n.supplier_id "
                    + "ORDER BY n.supplier_id";

            String insertSql = "INSERT INTO hasil_saw_supplier (supplier_id, nilai_akhir) VALUES (?, ?)";
            try (Statement selectStat = con.createStatement(); ResultSet rs = selectStat.executeQuery(selectSql); PreparedStatement insertStat = con.prepareStatement(insertSql)) {

                while (rs.next()) {
                    int supplierId = rs.getInt("supplier_id");

                    // Ambil nilai normalisasi
                    double normC1 = rs.getDouble("C1");
                    double normC2 = rs.getDouble("C2");
                    double normC3 = rs.getDouble("C3");
                    double normC4 = rs.getDouble("C4");
                    double normC5 = rs.getDouble("C5");

                    // Hitung nilai akhir SAW: V = Σ(wi × ri)
                    double nilaiAkhir = (normC1 * bobot[0]) + (normC2 * bobot[1]) + (normC3 * bobot[2]) + (normC4 * bobot[3]) + (normC5 * bobot[4]);

                    insertStat.setInt(1, supplierId);
                    insertStat.setDouble(2, nilaiAkhir);
                    insertStat.executeUpdate();
                }
            }

            loadHasilPeringkat();

            JOptionPane.showMessageDialog(this,
                    "Perhitungan peringkat berhasil dilakukan!",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
            loadHasilPeringkat();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menghitung peringkat: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    protected void tampilkanHasilPeringkat() {
        try {
            // Perbaikan: Sesuaikan dengan struktur tabel yang sebenarnya
            String sql = "SELECT h.supplier_id, h.nilai_akhir "
                    + "FROM hasil_saw_supplier h "
                    + "ORDER BY h.nilai_akhir DESC";

            System.out.println("\n=== HASIL PERINGKAT ===");
            System.out.println("Rank\tSupplier ID\tNilai Akhir");
            System.out.println("----\t-----------\t-----------");

            try (Statement stmt = con.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

                int rank = 1;
                while (rs.next()) {
                    int supplierId = rs.getInt("supplier_id");
                    double nilaiAkhir = rs.getDouble("nilai_akhir");

                    System.out.println(rank + "\tSupplier " + supplierId + "\t"
                            + String.format("%.4f", nilaiAkhir));
                    rank++;
                }
            }

            // Jika ada tabel supplier dengan nama yang berbeda, gunakan query alternatif
            System.out.println("\n=== VERIFIKASI DENGAN PERHITUNGAN MANUAL ===");
            System.out.println("Expected: E(0.841) > C(0.7929) > B(0.696) > A(0.5435) > D(0.314)");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private double[] getBobotKriteria() {
        double[] bobot = new double[5];
        String sql = "SELECT id_kriteria, bobot_kriteria FROM data_kriteria "
                + "WHERE id_kriteria IN ('C1', 'C2', 'C3', 'C4', 'C5') "
                + "ORDER BY id_kriteria";

        try (Statement stat = con.createStatement(); ResultSet rs = stat.executeQuery(sql)) {

            Map<String, Double> bobotMap = new HashMap<>();
            while (rs.next()) {
                String kriteria = rs.getString("id_kriteria");
                double bobotValue = rs.getDouble("bobot_kriteria");
                bobotMap.put(kriteria, bobotValue);
            }

            // Pastikan urutan C1, C2, C3, C4, C5
            bobot[0] = bobotMap.getOrDefault("C1", 0.0);
            bobot[1] = bobotMap.getOrDefault("C2", 0.0);
            bobot[2] = bobotMap.getOrDefault("C3", 0.0);
            bobot[3] = bobotMap.getOrDefault("C4", 0.0);
            bobot[4] = bobotMap.getOrDefault("C5", 0.0);

            // Validasi total bobot harus = 1
            double totalBobot = bobot[0] + bobot[1] + bobot[2] + bobot[3] + bobot[4];
            if (Math.abs(totalBobot - 1.0) > 0.001) {
                System.out.println("WARNING: Total bobot tidak sama dengan 1.0: " + totalBobot);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mendapatkan bobot kriteria: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }

        return bobot;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        panel2 = new component.Panel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tabelBobotSupplier = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        panel3 = new component.Panel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tabelNormalisasi = new javax.swing.JTable();
        btnNormalisasi = new component.Button();
        jLabel3 = new javax.swing.JLabel();
        panel4 = new component.Panel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tabelHasilAkhir = new javax.swing.JTable();
        btnPeringkat = new component.Button();
        jLabel4 = new javax.swing.JLabel();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        setName("perhitungan"); // NOI18N

        panel2.setBackground(new java.awt.Color(254, 216, 177));
        panel2.setRoundBottomLeft(50);
        panel2.setRoundBottomRight(50);
        panel2.setRoundTopLeft(50);
        panel2.setRoundTopRight(50);

        jLabel1.setFont(new java.awt.Font("Serif", 1, 20)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Perhitungan");

        tabelBobotSupplier.setBackground(new java.awt.Color(255, 255, 255));
        tabelBobotSupplier.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID Bobot", "ID Supplier", "Nama Supplier", "C1", "C2", "C3", "C4", "C5"
            }
        ));
        tabelBobotSupplier.setRowHeight(30);
        jScrollPane2.setViewportView(tabelBobotSupplier);
        if (tabelBobotSupplier.getColumnModel().getColumnCount() > 0) {
            tabelBobotSupplier.getColumnModel().getColumn(0).setMinWidth(100);
            tabelBobotSupplier.getColumnModel().getColumn(0).setMaxWidth(100);
            tabelBobotSupplier.getColumnModel().getColumn(1).setMinWidth(100);
            tabelBobotSupplier.getColumnModel().getColumn(1).setMaxWidth(100);
            tabelBobotSupplier.getColumnModel().getColumn(3).setMaxWidth(60);
            tabelBobotSupplier.getColumnModel().getColumn(4).setMaxWidth(60);
            tabelBobotSupplier.getColumnModel().getColumn(5).setMaxWidth(60);
            tabelBobotSupplier.getColumnModel().getColumn(6).setMaxWidth(60);
            tabelBobotSupplier.getColumnModel().getColumn(7).setMaxWidth(60);
        }

        jLabel2.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Data Bobot Supplier");

        javax.swing.GroupLayout panel2Layout = new javax.swing.GroupLayout(panel2);
        panel2.setLayout(panel2Layout);
        panel2Layout.setHorizontalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane2)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        panel2Layout.setVerticalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel2Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 237, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        panel3.setBackground(new java.awt.Color(254, 216, 177));
        panel3.setRoundBottomLeft(50);
        panel3.setRoundBottomRight(50);
        panel3.setRoundTopLeft(50);
        panel3.setRoundTopRight(50);

        tabelNormalisasi.setBackground(new java.awt.Color(255, 255, 255));
        tabelNormalisasi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Nama Supplier", "C1", "C2", "C3", "C4", "C5"
            }
        ));
        tabelNormalisasi.setRowHeight(30);
        jScrollPane3.setViewportView(tabelNormalisasi);
        if (tabelNormalisasi.getColumnModel().getColumnCount() > 0) {
            tabelNormalisasi.getColumnModel().getColumn(1).setMinWidth(50);
            tabelNormalisasi.getColumnModel().getColumn(1).setMaxWidth(50);
            tabelNormalisasi.getColumnModel().getColumn(2).setMinWidth(50);
            tabelNormalisasi.getColumnModel().getColumn(2).setMaxWidth(50);
            tabelNormalisasi.getColumnModel().getColumn(3).setMinWidth(50);
            tabelNormalisasi.getColumnModel().getColumn(3).setMaxWidth(50);
            tabelNormalisasi.getColumnModel().getColumn(4).setMinWidth(50);
            tabelNormalisasi.getColumnModel().getColumn(4).setMaxWidth(50);
            tabelNormalisasi.getColumnModel().getColumn(5).setMinWidth(50);
            tabelNormalisasi.getColumnModel().getColumn(5).setMaxWidth(50);
        }

        btnNormalisasi.setBackground(new java.awt.Color(236, 177, 118));
        btnNormalisasi.setForeground(new java.awt.Color(255, 255, 255));
        btnNormalisasi.setText("Normalisasi Data");
        btnNormalisasi.setFont(new java.awt.Font("Serif", 1, 14)); // NOI18N
        btnNormalisasi.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnNormalisasiMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnNormalisasiMouseExited(evt);
            }
        });
        btnNormalisasi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNormalisasiActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("Data Normalisasi");

        javax.swing.GroupLayout panel3Layout = new javax.swing.GroupLayout(panel3);
        panel3.setLayout(panel3Layout);
        panel3Layout.setHorizontalGroup(
            panel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel3Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(panel3Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnNormalisasi, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        panel3Layout.setVerticalGroup(
            panel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel3Layout.createSequentialGroup()
                .addGap(13, 13, 13)
                .addGroup(panel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNormalisasi, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 296, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );

        panel4.setBackground(new java.awt.Color(254, 216, 177));
        panel4.setRoundBottomLeft(50);
        panel4.setRoundBottomRight(50);
        panel4.setRoundTopLeft(50);
        panel4.setRoundTopRight(50);

        tabelHasilAkhir.setBackground(new java.awt.Color(255, 255, 255));
        tabelHasilAkhir.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID Supplier", "Nama Supplier", "Nilai Akhir", "Peringkat"
            }
        ));
        tabelHasilAkhir.setRowHeight(30);
        jScrollPane4.setViewportView(tabelHasilAkhir);
        if (tabelHasilAkhir.getColumnModel().getColumnCount() > 0) {
            tabelHasilAkhir.getColumnModel().getColumn(0).setMinWidth(100);
            tabelHasilAkhir.getColumnModel().getColumn(0).setMaxWidth(100);
            tabelHasilAkhir.getColumnModel().getColumn(2).setMinWidth(80);
            tabelHasilAkhir.getColumnModel().getColumn(2).setMaxWidth(80);
            tabelHasilAkhir.getColumnModel().getColumn(3).setMinWidth(80);
            tabelHasilAkhir.getColumnModel().getColumn(3).setMaxWidth(80);
        }

        btnPeringkat.setBackground(new java.awt.Color(236, 177, 118));
        btnPeringkat.setForeground(new java.awt.Color(255, 255, 255));
        btnPeringkat.setText("Hitung Peringkat");
        btnPeringkat.setFont(new java.awt.Font("Serif", 1, 14)); // NOI18N
        btnPeringkat.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnPeringkatMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnPeringkatMouseExited(evt);
            }
        });
        btnPeringkat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPeringkatActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("Data Hasil Akhir");

        javax.swing.GroupLayout panel4Layout = new javax.swing.GroupLayout(panel4);
        panel4.setLayout(panel4Layout);
        panel4Layout.setHorizontalGroup(
            panel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel4Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(panel4Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnPeringkat, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 401, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        panel4Layout.setVerticalGroup(
            panel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(panel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPeringkat, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 294, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(panel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(panel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(40, 40, 40))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(panel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(panel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(40, 40, 40))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnNormalisasiMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnNormalisasiMouseEntered
        btnNormalisasi.setBackground(new Color(156, 84, 36));
    }//GEN-LAST:event_btnNormalisasiMouseEntered

    private void btnNormalisasiMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnNormalisasiMouseExited
        btnNormalisasi.setBackground(new Color(236, 177, 118));
    }//GEN-LAST:event_btnNormalisasiMouseExited

    private void btnPeringkatMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPeringkatMouseEntered
        btnPeringkat.setBackground(new Color(156, 84, 36));
    }//GEN-LAST:event_btnPeringkatMouseEntered

    private void btnPeringkatMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPeringkatMouseExited
        btnPeringkat.setBackground(new Color(236, 177, 118));
    }//GEN-LAST:event_btnPeringkatMouseExited

    private void btnNormalisasiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNormalisasiActionPerformed
        normalisasiData();
        loadNormalisasiData();
    }//GEN-LAST:event_btnNormalisasiActionPerformed

    private void btnPeringkatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPeringkatActionPerformed
        hitungPeringkatSAW();
        loadHasilPeringkat();
        tampilkanHasilPeringkat();
    }//GEN-LAST:event_btnPeringkatActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private component.Button btnNormalisasi;
    private component.Button btnPeringkat;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JTable jTable1;
    private component.Panel panel2;
    private component.Panel panel3;
    private component.Panel panel4;
    private javax.swing.JTable tabelBobotSupplier;
    private javax.swing.JTable tabelHasilAkhir;
    private javax.swing.JTable tabelNormalisasi;
    // End of variables declaration//GEN-END:variables
}
