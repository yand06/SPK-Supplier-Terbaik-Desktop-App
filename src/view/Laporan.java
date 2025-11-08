package view;

import component.CustomCellRenderer;
import component.CustomHeaderRenderer;
import config.connection;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.HeadlessException;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

public class Laporan extends javax.swing.JPanel {

    private final Connection con = new connection().connect();

    public Laporan() {
        initComponents();
        setBackground(new Color(0, 0, 0, 0));
        customTable();
        dataSupplier();
        dataKriteria();
        dataBobotSupplier();
        dataHasilSAW();
    }

    private void customTable() {
        JTable[] tabelArray
                = {
                    tabelSupplier, tabelKriteria, tabelBobot, tabelHasil
                };

        for (JTable tabel : tabelArray) {
            tabel.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
            tabel.setDefaultRenderer(Object.class, new CustomCellRenderer());
            tabel.getTableHeader().setReorderingAllowed(false);
            tabel.getTableHeader().setResizingAllowed(false);
            tabel.getTableHeader().setPreferredSize(new Dimension(0, 30));
        }
    }

    private void dataSupplier() {
        String sql = "SELECT * FROM data_supplier";
        DefaultTableModel model = (DefaultTableModel) tabelSupplier.getModel();
        model.setRowCount(0);
        try {
            ResultSet hasil;
            try (Statement stat = con.createStatement()) {
                hasil = stat.executeQuery(sql);
                while (hasil.next()) {
                    String a = hasil.getString("supplier_id");
                    String b = hasil.getString("supplier_name");

                    String[] data = {
                        a, b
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

    private void dataKriteria() {
        String sql = "SELECT * FROM data_kriteria";
        DefaultTableModel model = (DefaultTableModel) tabelKriteria.getModel();
        model.setRowCount(0);
        try {
            ResultSet hasil;
            try (Statement stat = con.createStatement()) {
                hasil = stat.executeQuery(sql);
                while (hasil.next()) {
                    String a = hasil.getString("id_kriteria");
                    String b = hasil.getString("nama_kriteria");
                    String c = hasil.getString("bobot_kriteria");
                    String d = hasil.getString("jenis_kriteria");

                    String[] data = {
                        a, b, c, d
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

    private void dataBobotSupplier() {
        String sql = "SELECT b.id_bobotSupplier,b.c1, b.c2, b.c3, b.c4, b.c5, s.supplier_id,s.supplier_name "
                + "FROM bobot_supplier b "
                + "JOIN data_supplier s ON b.supplier_id = s.supplier_id";
        DefaultTableModel model = (DefaultTableModel) tabelBobot.getModel();
        model.setRowCount(0);

        try {
            ResultSet hasil;
            try (Statement stat = con.createStatement()) {
                hasil = stat.executeQuery(sql);
                while (hasil.next()) {
                    String idBobot = hasil.getString("id_bobotSupplier");
                    String idSupplier = hasil.getString("supplier_id");
                    String namaSupplier = hasil.getString("supplier_name");
                    String c1 = hasil.getString("c1");
                    String c2 = hasil.getString("c2");
                    String c3 = hasil.getString("c3");
                    String c4 = hasil.getString("c4");
                    String c5 = hasil.getString("c5");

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

    protected void dataHasilSAW() {
        DefaultTableModel model = (DefaultTableModel) tabelHasil.getModel();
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

    private void reportPrint(String reportPath) throws IOException {
        try {
            BufferedImage image = ImageIO.read(getClass().getResource("/picture/logocoffeshop.png"));

            if (image == null) {
                throw new IOException("Logo image not found at the specified path.");
            }
            HashMap<String, Object> parameters = new HashMap<>();
            parameters.put("logoKopSurat", image);

            // Continue with printing the report
            JOptionPane.showMessageDialog(
                    null,
                    "Berhasil mencetak laporan."
            );

            InputStream reportStream = getClass().getResourceAsStream(reportPath);
            if (reportStream == null) {
                throw new IOException("Report file not found at the specified path.");
            }

            JasperPrint jasperPrint = JasperFillManager.fillReport(reportStream, parameters, con);
            JasperViewer.viewReport(jasperPrint, false);

        } catch (HeadlessException | JRException | IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mencetak laporan: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        panel1 = new component.Panel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tabelSupplier = new javax.swing.JTable();
        btnCetakSupplier = new component.Button();
        panel2 = new component.Panel();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tabelKriteria = new javax.swing.JTable();
        btnCetakKriteria = new component.Button();
        panel3 = new component.Panel();
        jLabel3 = new javax.swing.JLabel();
        btnCetakBobot = new component.Button();
        jScrollPane6 = new javax.swing.JScrollPane();
        tabelBobot = new javax.swing.JTable();
        panel4 = new component.Panel();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        tabelHasil = new javax.swing.JTable();
        btnCetakHasil = new component.Button();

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

        setName("laporan"); // NOI18N

        panel1.setBackground(new java.awt.Color(254, 216, 177));
        panel1.setRoundBottomLeft(50);
        panel1.setRoundBottomRight(50);
        panel1.setRoundTopLeft(50);
        panel1.setRoundTopRight(50);

        jLabel1.setFont(new java.awt.Font("Serif", 1, 20)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Laporan Data Supplier");

        tabelSupplier.setBackground(new java.awt.Color(255, 255, 255));
        tabelSupplier.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "ID", "Nama Supplier"
            }
        ));
        tabelSupplier.setRowHeight(30);
        jScrollPane2.setViewportView(tabelSupplier);
        if (tabelSupplier.getColumnModel().getColumnCount() > 0) {
            tabelSupplier.getColumnModel().getColumn(0).setMaxWidth(50);
        }

        btnCetakSupplier.setBackground(new java.awt.Color(236, 177, 118));
        btnCetakSupplier.setForeground(new java.awt.Color(255, 255, 255));
        btnCetakSupplier.setText("Cetak");
        btnCetakSupplier.setFont(new java.awt.Font("Serif", 1, 15)); // NOI18N
        btnCetakSupplier.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnCetakSupplierMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnCetakSupplierMouseExited(evt);
            }
        });
        btnCetakSupplier.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakSupplierActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 86, Short.MAX_VALUE)
                        .addComponent(btnCetakSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCetakSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        panel2.setBackground(new java.awt.Color(254, 216, 177));
        panel2.setRoundBottomLeft(50);
        panel2.setRoundBottomRight(50);
        panel2.setRoundTopLeft(50);
        panel2.setRoundTopRight(50);

        jLabel2.setFont(new java.awt.Font("Serif", 1, 20)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("Laporan Data Kriteria");

        tabelKriteria.setBackground(new java.awt.Color(255, 255, 255));
        tabelKriteria.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID", "Nama Kriteria", "Bobot", "Jenis"
            }
        ));
        tabelKriteria.setRowHeight(30);
        jScrollPane3.setViewportView(tabelKriteria);
        if (tabelKriteria.getColumnModel().getColumnCount() > 0) {
            tabelKriteria.getColumnModel().getColumn(0).setMaxWidth(50);
        }

        btnCetakKriteria.setBackground(new java.awt.Color(236, 177, 118));
        btnCetakKriteria.setForeground(new java.awt.Color(255, 255, 255));
        btnCetakKriteria.setText("Cetak");
        btnCetakKriteria.setFont(new java.awt.Font("Serif", 1, 15)); // NOI18N
        btnCetakKriteria.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnCetakKriteriaMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnCetakKriteriaMouseExited(evt);
            }
        });
        btnCetakKriteria.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakKriteriaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panel2Layout = new javax.swing.GroupLayout(panel2);
        panel2.setLayout(panel2Layout);
        panel2Layout.setHorizontalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 479, Short.MAX_VALUE)
                    .addGroup(panel2Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnCetakKriteria, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        panel2Layout.setVerticalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel2Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCetakKriteria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 161, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        panel3.setBackground(new java.awt.Color(254, 216, 177));
        panel3.setRoundBottomLeft(50);
        panel3.setRoundBottomRight(50);
        panel3.setRoundTopLeft(50);
        panel3.setRoundTopRight(50);

        jLabel3.setFont(new java.awt.Font("Serif", 1, 20)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("Laporan Data Bobot Supplier");

        btnCetakBobot.setBackground(new java.awt.Color(236, 177, 118));
        btnCetakBobot.setForeground(new java.awt.Color(255, 255, 255));
        btnCetakBobot.setText("Cetak");
        btnCetakBobot.setFont(new java.awt.Font("Serif", 1, 15)); // NOI18N
        btnCetakBobot.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnCetakBobotMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnCetakBobotMouseExited(evt);
            }
        });
        btnCetakBobot.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakBobotActionPerformed(evt);
            }
        });

        tabelBobot.setBackground(new java.awt.Color(255, 255, 255));
        tabelBobot.setFont(new java.awt.Font("Serif", 0, 14)); // NOI18N
        tabelBobot.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID Bobot", "ID Supplier", "Nama Supplier", "C1", "C2", "C3", "C4", "C5"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                true, true, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabelBobot.setRowHeight(30);
        tabelBobot.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelBobotMouseClicked(evt);
            }
        });
        jScrollPane6.setViewportView(tabelBobot);
        if (tabelBobot.getColumnModel().getColumnCount() > 0) {
            tabelBobot.getColumnModel().getColumn(0).setMinWidth(100);
            tabelBobot.getColumnModel().getColumn(0).setMaxWidth(100);
            tabelBobot.getColumnModel().getColumn(1).setMinWidth(100);
            tabelBobot.getColumnModel().getColumn(1).setMaxWidth(100);
            tabelBobot.getColumnModel().getColumn(3).setMinWidth(80);
            tabelBobot.getColumnModel().getColumn(3).setMaxWidth(80);
            tabelBobot.getColumnModel().getColumn(4).setMinWidth(80);
            tabelBobot.getColumnModel().getColumn(4).setMaxWidth(80);
            tabelBobot.getColumnModel().getColumn(5).setMinWidth(80);
            tabelBobot.getColumnModel().getColumn(5).setMaxWidth(80);
            tabelBobot.getColumnModel().getColumn(6).setMinWidth(80);
            tabelBobot.getColumnModel().getColumn(6).setMaxWidth(80);
            tabelBobot.getColumnModel().getColumn(7).setMinWidth(80);
            tabelBobot.getColumnModel().getColumn(7).setMaxWidth(80);
        }

        javax.swing.GroupLayout panel3Layout = new javax.swing.GroupLayout(panel3);
        panel3.setLayout(panel3Layout);
        panel3Layout.setHorizontalGroup(
            panel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel3Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel3Layout.createSequentialGroup()
                        .addComponent(jScrollPane6)
                        .addGap(20, 20, 20))
                    .addGroup(panel3Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnCetakBobot, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10))))
        );
        panel3Layout.setVerticalGroup(
            panel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel3Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCetakBobot, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane6, javax.swing.GroupLayout.DEFAULT_SIZE, 187, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        panel4.setBackground(new java.awt.Color(254, 216, 177));
        panel4.setRoundBottomLeft(50);
        panel4.setRoundBottomRight(50);
        panel4.setRoundTopLeft(50);
        panel4.setRoundTopRight(50);

        jLabel4.setFont(new java.awt.Font("Serif", 1, 20)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("Laporan Data Hasil Akhir");

        tabelHasil.setBackground(new java.awt.Color(255, 255, 255));
        tabelHasil.setModel(new javax.swing.table.DefaultTableModel(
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
        tabelHasil.setRowHeight(30);
        jScrollPane5.setViewportView(tabelHasil);
        if (tabelHasil.getColumnModel().getColumnCount() > 0) {
            tabelHasil.getColumnModel().getColumn(0).setMinWidth(100);
            tabelHasil.getColumnModel().getColumn(0).setMaxWidth(100);
            tabelHasil.getColumnModel().getColumn(2).setMinWidth(200);
            tabelHasil.getColumnModel().getColumn(2).setMaxWidth(200);
            tabelHasil.getColumnModel().getColumn(3).setMinWidth(200);
            tabelHasil.getColumnModel().getColumn(3).setMaxWidth(200);
        }

        btnCetakHasil.setBackground(new java.awt.Color(236, 177, 118));
        btnCetakHasil.setForeground(new java.awt.Color(255, 255, 255));
        btnCetakHasil.setText("Cetak");
        btnCetakHasil.setFont(new java.awt.Font("Serif", 1, 15)); // NOI18N
        btnCetakHasil.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnCetakHasilMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnCetakHasilMouseExited(evt);
            }
        });
        btnCetakHasil.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakHasilActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panel4Layout = new javax.swing.GroupLayout(panel4);
        panel4.setLayout(panel4Layout);
        panel4Layout.setHorizontalGroup(
            panel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel4Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane5)
                    .addGroup(panel4Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnCetakHasil, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        panel4Layout.setVerticalGroup(
            panel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel4Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCetakHasil, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.DEFAULT_SIZE, 165, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(panel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(panel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(panel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(40, 40, 40))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(panel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(panel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(panel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(35, 35, 35))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void tabelBobotMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelBobotMouseClicked

    }//GEN-LAST:event_tabelBobotMouseClicked

    private void btnCetakSupplierMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCetakSupplierMouseEntered
        btnCetakSupplier.setBackground(new Color(156, 84, 36));
    }//GEN-LAST:event_btnCetakSupplierMouseEntered

    private void btnCetakKriteriaMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCetakKriteriaMouseEntered
        btnCetakKriteria.setBackground(new Color(156, 84, 36));
    }//GEN-LAST:event_btnCetakKriteriaMouseEntered

    private void btnCetakBobotMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCetakBobotMouseEntered
        btnCetakBobot.setBackground(new Color(156, 84, 36));
    }//GEN-LAST:event_btnCetakBobotMouseEntered

    private void btnCetakHasilMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCetakHasilMouseEntered
        btnCetakHasil.setBackground(new Color(156, 84, 36));
    }//GEN-LAST:event_btnCetakHasilMouseEntered

    private void btnCetakSupplierMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCetakSupplierMouseExited
        btnCetakSupplier.setBackground(new Color(236, 177, 118));
    }//GEN-LAST:event_btnCetakSupplierMouseExited

    private void btnCetakKriteriaMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCetakKriteriaMouseExited
        btnCetakKriteria.setBackground(new Color(236, 177, 118));
    }//GEN-LAST:event_btnCetakKriteriaMouseExited

    private void btnCetakBobotMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCetakBobotMouseExited
        btnCetakBobot.setBackground(new Color(236, 177, 118));
    }//GEN-LAST:event_btnCetakBobotMouseExited

    private void btnCetakHasilMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCetakHasilMouseExited
        btnCetakHasil.setBackground(new Color(236, 177, 118));
    }//GEN-LAST:event_btnCetakHasilMouseExited

    private void btnCetakSupplierActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakSupplierActionPerformed
        try {
            reportPrint("/report/dataSupplier.jasper");
        } catch (IOException ex) {
            Logger.getLogger(Laporan.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_btnCetakSupplierActionPerformed

    private void btnCetakKriteriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakKriteriaActionPerformed
        try {
            reportPrint("/report/dataKriteria.jasper");
        } catch (IOException ex) {
            Logger.getLogger(Laporan.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_btnCetakKriteriaActionPerformed

    private void btnCetakBobotActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakBobotActionPerformed
        try {
            reportPrint("/report/dataBobot.jasper");
        } catch (IOException ex) {
            Logger.getLogger(Laporan.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_btnCetakBobotActionPerformed

    private void btnCetakHasilActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakHasilActionPerformed
        try {
            reportPrint("/report/dataHasilAkhir.jasper");
        } catch (IOException ex) {
            Logger.getLogger(Laporan.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_btnCetakHasilActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private component.Button btnCetakBobot;
    private component.Button btnCetakHasil;
    private component.Button btnCetakKriteria;
    private component.Button btnCetakSupplier;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JTable jTable1;
    private component.Panel panel1;
    private component.Panel panel2;
    private component.Panel panel3;
    private component.Panel panel4;
    private javax.swing.JTable tabelBobot;
    private javax.swing.JTable tabelHasil;
    private javax.swing.JTable tabelKriteria;
    private javax.swing.JTable tabelSupplier;
    // End of variables declaration//GEN-END:variables
}
