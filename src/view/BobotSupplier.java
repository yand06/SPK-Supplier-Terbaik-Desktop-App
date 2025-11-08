package view;

import component.CustomCellRenderer;
import component.CustomHeaderRenderer;
import config.connection;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class BobotSupplier extends javax.swing.JPanel {

    private final Connection con = new connection().connect();
    String idBobot;

    public BobotSupplier() {
        initComponents();
        setBackground(new Color(0, 0, 0, 0));
        tabelBobotSupplier.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
        tabelBobotSupplier.setDefaultRenderer(Object.class, new CustomCellRenderer());
        tabelBobotSupplier.getTableHeader().setReorderingAllowed(false);
        tabelBobotSupplier.getTableHeader().setResizingAllowed(false);
        tabelBobotSupplier.getTableHeader().setPreferredSize(new Dimension(0, 30));
        clear();
    }

    private void addPlaceholder(JTextField textField, String placeholder) {
        textField.setText(placeholder);
        textField.setForeground(Color.GRAY);

        textField.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (textField.getText().equals(placeholder)) {
                    textField.setText("");
                    textField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (textField.getText().isEmpty()) {
                    textField.setForeground(Color.GRAY);
                    textField.setText(placeholder);
                }
            }
        });
    }

    private void clear() {
        txIdSupplier.setEditable(false);
        addPlaceholder(txIdSupplier, "ID Supplier");
        addPlaceholder(txNamaSupplier, "Nama Supplier");
        addPlaceholder(txC1, "0.0");
        addPlaceholder(txC2, "0.0");
        addPlaceholder(txC3, "0.0");
        addPlaceholder(txC4, "0.0");
        addPlaceholder(txC5, "0.0");
        addPlaceholder(txPencarian, "Pencarian");
        dataBobotSupplier();
    }

    private void dataBobotSupplier() {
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

    private void addBobotSupplier() {
        String idSupplier = txIdSupplier.getText().trim();
        String c1 = txC1.getText().trim();
        String c2 = txC2.getText().trim();
        String c3 = txC3.getText().trim();
        String c4 = txC4.getText().trim();
        String c5 = txC5.getText().trim();

        if (isSupplierDuplicate(idSupplier)) {
            JOptionPane.showMessageDialog(null, "Supplier dengan ID ini sudah ada");
            return;
        }

        String sql = "INSERT INTO bobot_supplier (supplier_id, c1, c2, c3, c4, c5) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, idSupplier);
            pst.setString(2, c1);
            pst.setString(3, c2);
            pst.setString(4, c3);
            pst.setString(5, c4);
            pst.setString(6, c5);

            int result = pst.executeUpdate();

            if (result > 0) {
                clear();
                dataBobotSupplier();
                JOptionPane.showMessageDialog(null, "Berhasil simpan data bobot");
            } else {
                JOptionPane.showMessageDialog(null, "Gagal simpan data bobot");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    private void updateBobotSupplier() {
        String c1 = txC1.getText().trim();
        String c2 = txC2.getText().trim();
        String c3 = txC3.getText().trim();
        String c4 = txC4.getText().trim();
        String c5 = txC5.getText().trim();

        String sql = "UPDATE bobot_supplier SET c1 = ?, c2 = ?, c3 = ?, c4 = ?, c5 = ? WHERE id_bobotSupplier = ?";

        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, c1);
            pst.setString(2, c2);
            pst.setString(3, c3);
            pst.setString(4, c4);
            pst.setString(5, c5);
            pst.setString(6, idBobot);

            int result = pst.executeUpdate();

            if (result > 0) {
                clear();
                dataBobotSupplier();
                JOptionPane.showMessageDialog(null, "Berhasil ubah data bobot");
            } else {
                JOptionPane.showMessageDialog(null, "Gagal ubah data bobot");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    private void deleteBobotSupplier() {
        String idBobotSupplier = txIdSupplier.getText().trim();

        String sql = "DELETE FROM bobot_supplier WHERE id_bobotSupplier = ?";

        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, idBobotSupplier);

            int result = pst.executeUpdate();

            if (result > 0) {
                clear();
                dataBobotSupplier();
                JOptionPane.showMessageDialog(null, "Berhasil hapus data bobot");
            } else {
                JOptionPane.showMessageDialog(null, "Gagal hapus data bobot");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    private boolean isSupplierDuplicate(String supplierId) {
        String sqlCheck = "SELECT COUNT(*) FROM bobot_supplier WHERE supplier_id = ?";
        try (PreparedStatement pst = con.prepareStatement(sqlCheck)) {
            pst.setString(1, supplierId);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1);
                return count > 0; // Jika sudah ada, return true
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false; // Tidak ada duplikat
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        panel2 = new component.Panel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tabelBobotSupplier = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        txPencarian = new component.TextField_Underline();
        panel1 = new component.Panel();
        jLabel1 = new javax.swing.JLabel();
        underlineLabel1 = new component.UnderlineLabel();
        txIdSupplier = new component.TextField();
        underlineLabel2 = new component.UnderlineLabel();
        txNamaSupplier = new component.TextField();
        underlineLabel3 = new component.UnderlineLabel();
        txC1 = new component.TextField();
        btnHapus = new component.Button();
        btnSimpan = new component.Button();
        btnUbah = new component.Button();
        underlineLabel4 = new component.UnderlineLabel();
        underlineLabel5 = new component.UnderlineLabel();
        txC2 = new component.TextField();
        txC3 = new component.TextField();
        underlineLabel6 = new component.UnderlineLabel();
        underlineLabel7 = new component.UnderlineLabel();
        txC4 = new component.TextField();
        underlineLabel8 = new component.UnderlineLabel();
        txC5 = new component.TextField();
        btnPilihSupplier = new component.Button();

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

        setMaximumSize(new java.awt.Dimension(991, 622));
        setName("bobotSupplier"); // NOI18N
        setPreferredSize(new java.awt.Dimension(991, 622));

        panel2.setBackground(new java.awt.Color(254, 216, 177));
        panel2.setRoundBottomLeft(50);
        panel2.setRoundBottomRight(50);
        panel2.setRoundTopLeft(50);
        panel2.setRoundTopRight(50);

        tabelBobotSupplier.setBackground(new java.awt.Color(255, 255, 255));
        tabelBobotSupplier.setFont(new java.awt.Font("Serif", 0, 14)); // NOI18N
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
        ) {
            boolean[] canEdit = new boolean [] {
                true, true, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabelBobotSupplier.setRowHeight(30);
        tabelBobotSupplier.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelBobotSupplierMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tabelBobotSupplier);
        if (tabelBobotSupplier.getColumnModel().getColumnCount() > 0) {
            tabelBobotSupplier.getColumnModel().getColumn(0).setMinWidth(100);
            tabelBobotSupplier.getColumnModel().getColumn(0).setMaxWidth(100);
            tabelBobotSupplier.getColumnModel().getColumn(1).setMinWidth(100);
            tabelBobotSupplier.getColumnModel().getColumn(1).setMaxWidth(100);
            tabelBobotSupplier.getColumnModel().getColumn(2).setResizable(false);
            tabelBobotSupplier.getColumnModel().getColumn(3).setMaxWidth(100);
            tabelBobotSupplier.getColumnModel().getColumn(4).setMaxWidth(100);
            tabelBobotSupplier.getColumnModel().getColumn(5).setMaxWidth(100);
            tabelBobotSupplier.getColumnModel().getColumn(6).setMaxWidth(100);
            tabelBobotSupplier.getColumnModel().getColumn(7).setMaxWidth(100);
        }

        jLabel2.setFont(new java.awt.Font("Serif", 2, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(102, 102, 102));
        jLabel2.setText("*Keterangan : C1 = Harga, C2 = Kualitas, C3 = Ketepatan Waktu, C4 = Kapasitas Produksi, C5 = Reputasi Supplier");

        txPencarian.setBackground(new java.awt.Color(255, 255, 255, 0));
        txPencarian.setText("Pencarian");
        txPencarian.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N
        txPencarian.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txPencarianKeyTyped(evt);
            }
        });

        javax.swing.GroupLayout panel2Layout = new javax.swing.GroupLayout(panel2);
        panel2.setLayout(panel2Layout);
        panel2Layout.setHorizontalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel2Layout.createSequentialGroup()
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(panel2Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(txPencarian, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panel2Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel2))
                    .addGroup(panel2Layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addComponent(jScrollPane2)))
                .addGap(25, 25, 25))
        );
        panel2Layout.setVerticalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel2Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(txPencarian, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12))
        );

        panel1.setBackground(new java.awt.Color(254, 216, 177));
        panel1.setRoundBottomLeft(50);
        panel1.setRoundBottomRight(50);
        panel1.setRoundTopLeft(50);
        panel1.setRoundTopRight(50);

        jLabel1.setFont(new java.awt.Font("Serif", 1, 20)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Bobot Supplier");

        underlineLabel1.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel1.setText("ID Supplier");
        underlineLabel1.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        txIdSupplier.setBackground(new java.awt.Color(204, 204, 204, 0));
        txIdSupplier.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txIdSupplier.setText("ID Supplier");
        txIdSupplier.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N

        underlineLabel2.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel2.setText("Nama Supplier");
        underlineLabel2.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        txNamaSupplier.setBackground(new java.awt.Color(204, 204, 204, 0));
        txNamaSupplier.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txNamaSupplier.setText("Nama Supplier");
        txNamaSupplier.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N
        txNamaSupplier.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                txNamaSupplierMouseClicked(evt);
            }
        });

        underlineLabel3.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel3.setText("Bobot Supplier");
        underlineLabel3.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        txC1.setBackground(new java.awt.Color(204, 204, 204, 0));
        txC1.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txC1.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N

        btnHapus.setBackground(new java.awt.Color(236, 177, 118));
        btnHapus.setForeground(new java.awt.Color(255, 255, 255));
        btnHapus.setText("Hapus");
        btnHapus.setFont(new java.awt.Font("Serif", 1, 18)); // NOI18N
        btnHapus.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnHapusMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnHapusMouseExited(evt);
            }
        });
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });

        btnSimpan.setBackground(new java.awt.Color(236, 177, 118));
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan");
        btnSimpan.setFont(new java.awt.Font("Serif", 1, 18)); // NOI18N
        btnSimpan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnSimpanMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnSimpanMouseExited(evt);
            }
        });
        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanActionPerformed(evt);
            }
        });

        btnUbah.setBackground(new java.awt.Color(236, 177, 118));
        btnUbah.setForeground(new java.awt.Color(255, 255, 255));
        btnUbah.setText("Ubah");
        btnUbah.setFont(new java.awt.Font("Serif", 1, 18)); // NOI18N
        btnUbah.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnUbahMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnUbahMouseExited(evt);
            }
        });
        btnUbah.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUbahActionPerformed(evt);
            }
        });

        underlineLabel4.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel4.setText("C1 :");
        underlineLabel4.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        underlineLabel5.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel5.setText("C2 :");
        underlineLabel5.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        txC2.setBackground(new java.awt.Color(204, 204, 204, 0));
        txC2.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txC2.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N

        txC3.setBackground(new java.awt.Color(204, 204, 204, 0));
        txC3.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txC3.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N

        underlineLabel6.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel6.setText("C3 :");
        underlineLabel6.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        underlineLabel7.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel7.setText("C4 :");
        underlineLabel7.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        txC4.setBackground(new java.awt.Color(204, 204, 204, 0));
        txC4.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txC4.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N

        underlineLabel8.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel8.setText("C5 :");
        underlineLabel8.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        txC5.setBackground(new java.awt.Color(204, 204, 204, 0));
        txC5.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txC5.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N

        btnPilihSupplier.setBackground(new java.awt.Color(236, 177, 118));
        btnPilihSupplier.setForeground(new java.awt.Color(255, 255, 255));
        btnPilihSupplier.setText("Pilih Supplier");
        btnPilihSupplier.setFont(new java.awt.Font("Serif", 1, 18)); // NOI18N
        btnPilihSupplier.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnPilihSupplierMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnPilihSupplierMouseExited(evt);
            }
        });
        btnPilihSupplier.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPilihSupplierActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(underlineLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(underlineLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(panel1Layout.createSequentialGroup()
                                .addComponent(underlineLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(txC1, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(underlineLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(txC2, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(underlineLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(txC3, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(19, 19, 19)
                                .addComponent(underlineLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(txC4, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(panel1Layout.createSequentialGroup()
                                .addComponent(txIdSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(32, 32, 32)
                                .addComponent(underlineLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(txNamaSupplier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addGap(18, 18, 18)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panel1Layout.createSequentialGroup()
                                .addComponent(underlineLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(txC5, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addComponent(btnPilihSupplier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(40, 40, 40)
                        .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 267, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(40, 40, 40)
                        .addComponent(btnHapus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(underlineLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txIdSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(txNamaSupplier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(underlineLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnPilihSupplier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(underlineLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txC1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(underlineLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txC2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(underlineLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txC3, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(underlineLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txC4, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(underlineLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txC5, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(underlineLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(panel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(40, 40, 40))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(panel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(panel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(33, 33, 33))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSimpanMouseEntered
        btnSimpan.setBackground(new Color(156, 84, 36));
    }//GEN-LAST:event_btnSimpanMouseEntered

    private void btnUbahMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnUbahMouseEntered
        btnUbah.setBackground(new Color(156, 84, 36));
    }//GEN-LAST:event_btnUbahMouseEntered

    private void btnHapusMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnHapusMouseEntered
        btnHapus.setBackground(new Color(156, 84, 36));
    }//GEN-LAST:event_btnHapusMouseEntered

    private void btnSimpanMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSimpanMouseExited
        btnSimpan.setBackground(new Color(236, 177, 118));
    }//GEN-LAST:event_btnSimpanMouseExited

    private void btnUbahMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnUbahMouseExited
        btnUbah.setBackground(new Color(236, 177, 118));
    }//GEN-LAST:event_btnUbahMouseExited

    private void btnHapusMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnHapusMouseExited
        btnHapus.setBackground(new Color(236, 177, 118));
    }//GEN-LAST:event_btnHapusMouseExited

    private void btnPilihSupplierActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPilihSupplierActionPerformed
        try {
            PilihSupplier pSp = new PilihSupplier();
            pSp.setSupplierSelectionListener(new PilihSupplier.SupplierSelectionListener() {
                @Override
                public void onSupplierSelected(String id, String namaSupplier) {
                    txIdSupplier.setText(id);
                    txNamaSupplier.setText(namaSupplier);
                    txNamaSupplier.setForeground(Color.BLACK);
                    txIdSupplier.setEditable(false);
                    addPlaceholder(txC1, "0.0");
                    addPlaceholder(txC2, "0.0");
                    addPlaceholder(txC3, "0.0");
                    addPlaceholder(txC4, "0.0");
                    addPlaceholder(txC5, "0.0");
                }
            });
            pSp.setVisible(true);  // Show the PilihSupplier window
            pSp.setResizable(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }//GEN-LAST:event_btnPilihSupplierActionPerformed

    private void btnPilihSupplierMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPilihSupplierMouseExited
        btnPilihSupplier.setBackground(new Color(236, 177, 118));
    }//GEN-LAST:event_btnPilihSupplierMouseExited

    private void btnPilihSupplierMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPilihSupplierMouseEntered
        btnPilihSupplier.setBackground(new Color(156, 84, 36));
    }//GEN-LAST:event_btnPilihSupplierMouseEntered

    private void tabelBobotSupplierMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelBobotSupplierMouseClicked
        int bar = tabelBobotSupplier.getSelectedRow();
        DefaultTableModel tabmode = (DefaultTableModel) tabelBobotSupplier.getModel();
        if (bar != -1) {
            idBobot = tabmode.getValueAt(bar, 0).toString();
            String idSupplier = tabmode.getValueAt(bar, 1).toString();
            String namaSupplier = tabmode.getValueAt(bar, 2).toString();
            String c1 = tabmode.getValueAt(bar, 3).toString();
            String c2 = tabmode.getValueAt(bar, 4).toString();
            String c3 = tabmode.getValueAt(bar, 5).toString();
            String c4 = tabmode.getValueAt(bar, 6).toString();
            String c5 = tabmode.getValueAt(bar, 7).toString();

            txIdSupplier.setText(idSupplier);
            txIdSupplier.setEditable(false);
            txNamaSupplier.setText(namaSupplier);
            txC1.setText(c1);
            txC2.setText(c2);
            txC3.setText(c3);
            txC4.setText(c4);
            txC5.setText(c5);
            txNamaSupplier.setForeground(Color.BLACK);
            txC1.setForeground(Color.BLACK);
            txC2.setForeground(Color.BLACK);
            txC3.setForeground(Color.BLACK);
            txC4.setForeground(Color.BLACK);
            txC5.setForeground(Color.BLACK);
        }
    }//GEN-LAST:event_tabelBobotSupplierMouseClicked

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        addBobotSupplier();
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        updateBobotSupplier();
    }//GEN-LAST:event_btnUbahActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        deleteBobotSupplier();
    }//GEN-LAST:event_btnHapusActionPerformed

    private void txNamaSupplierMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_txNamaSupplierMouseClicked
        if (txNamaSupplier.getText().equals("Nama Supplier")) {
            JOptionPane.showMessageDialog(this, "Pilih data supplier");
        }
    }//GEN-LAST:event_txNamaSupplierMouseClicked

    private void txPencarianKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txPencarianKeyTyped
        DefaultTableModel tabmode;
        Object[] Baris
                = {"ID Bobot", "ID Supplier", "Nama Supplier", "C1", "C2", "C3", "C4", "C5"};
        tabmode = new DefaultTableModel(null, Baris);
        tabelBobotSupplier.setModel(tabmode);
        tabelBobotSupplier.setModel(tabmode);
        tabelBobotSupplier.getTableHeader().setFont(new Font("Serif", Font.BOLD, 14));
        String cari = txPencarian.getText();

        try {
            String sql = "SELECT b.id_bobotSupplier, b.c1, b.c2, b.c3, b.c4, b.c5, "
                    + "s.supplier_id, s.supplier_name "
                    + "FROM bobot_supplier b "
                    + "JOIN data_supplier s ON b.supplier_id = s.supplier_id "
                    + "WHERE b.id_bobotSupplier LIKE '%" + cari + "%' "
                    + "OR s.supplier_id LIKE '%" + cari + "%' "
                    + "OR s.supplier_name LIKE '%" + cari + "%' "
                    + "OR b.c1 LIKE '%" + cari + "%' "
                    + "OR b.c2 LIKE '%" + cari + "%' "
                    + "OR b.c3 LIKE '%" + cari + "%' "
                    + "OR b.c4 LIKE '%" + cari + "%' "
                    + "OR b.c5 LIKE '%" + cari + "%'";

            try (Statement stat = con.createStatement(); ResultSet rs = stat.executeQuery(sql)) {
                while (rs.next()) {
                    String idBobot = rs.getString("id_bobotSupplier");
                    String supplierId = rs.getString("supplier_id");
                    String supplierName = rs.getString("supplier_name");
                    String c1 = rs.getString("c1");
                    String c2 = rs.getString("c2");
                    String c3 = rs.getString("c3");
                    String c4 = rs.getString("c4");
                    String c5 = rs.getString("c5");

                    Object[] rowData = {
                        idBobot, supplierId, supplierName, c1, c2, c3, c4, c5
                    };
                    tabmode.addRow(rowData);
                    tabelBobotSupplier.getColumnModel().getColumn(0).setMinWidth(100);
                    tabelBobotSupplier.getColumnModel().getColumn(0).setMaxWidth(100);
                    tabelBobotSupplier.getColumnModel().getColumn(1).setMinWidth(100);
                    tabelBobotSupplier.getColumnModel().getColumn(1).setMaxWidth(100);
                    tabelBobotSupplier.getColumnModel().getColumn(3).setMaxWidth(100);
                    tabelBobotSupplier.getColumnModel().getColumn(4).setMaxWidth(100);
                    tabelBobotSupplier.getColumnModel().getColumn(5).setMaxWidth(100);
                    tabelBobotSupplier.getColumnModel().getColumn(6).setMaxWidth(100);
                    tabelBobotSupplier.getColumnModel().getColumn(7).setMaxWidth(100);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Data gagal dicari\n" + e.getMessage());
        }
    }//GEN-LAST:event_txPencarianKeyTyped

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private component.Button btnHapus;
    private component.Button btnPilihSupplier;
    private component.Button btnSimpan;
    private component.Button btnUbah;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private component.Panel panel1;
    private component.Panel panel2;
    private javax.swing.JTable tabelBobotSupplier;
    private component.TextField txC1;
    private component.TextField txC2;
    private component.TextField txC3;
    private component.TextField txC4;
    private component.TextField txC5;
    private component.TextField txIdSupplier;
    private component.TextField txNamaSupplier;
    private component.TextField_Underline txPencarian;
    private component.UnderlineLabel underlineLabel1;
    private component.UnderlineLabel underlineLabel2;
    private component.UnderlineLabel underlineLabel3;
    private component.UnderlineLabel underlineLabel4;
    private component.UnderlineLabel underlineLabel5;
    private component.UnderlineLabel underlineLabel6;
    private component.UnderlineLabel underlineLabel7;
    private component.UnderlineLabel underlineLabel8;
    // End of variables declaration//GEN-END:variables
}
