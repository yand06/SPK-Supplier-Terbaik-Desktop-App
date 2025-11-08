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

public class DataSupplier extends javax.swing.JPanel {

    private final Connection con = new connection().connect();

    public DataSupplier() {
        initComponents();
        setBackground(new Color(0, 0, 0, 0));
        tabelSupplier.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
        tabelSupplier.setDefaultRenderer(Object.class, new CustomCellRenderer());
        tabelSupplier.getTableHeader().setReorderingAllowed(false);
        tabelSupplier.getTableHeader().setResizingAllowed(false);
        tabelSupplier.getTableHeader().setPreferredSize(new Dimension(0, 30));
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
        addPlaceholder(txIdSupplier, "ID Supplier");
        addPlaceholder(txNamaSupplier, "Nama Supplier");
        addPlaceholder(txPencarian, "Pencarian");
        dataSupplier();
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

    private void create() {
        if (txIdSupplier.getText().equals("ID Supplier") || txNamaSupplier.getText().equals("Nama Supplier")) {
            JOptionPane.showMessageDialog(null, "Harap isi semua field!");
        }
        try {
            String sql = "INSERT INTO data_supplier (supplier_id, supplier_name) VALUES (?, ?)";
            try (PreparedStatement stat = con.prepareStatement(sql)) {
                stat.setString(1, txIdSupplier.getText());
                stat.setString(2, txNamaSupplier.getText());

                int rowsInserted = stat.executeUpdate();
                if (rowsInserted > 0) {
                    JOptionPane.showMessageDialog(null, "Berhasil simpan data suppplier");
                    dataSupplier();
                    clear();
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal simpan data supplier" + e.getMessage());
        }
    }

    private void update() {
        if (tabelSupplier.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(null, "Pilih data pada tabel terlebih dahulu!");
        }
        if (txIdSupplier.getText().equals("ID Supplier") || txNamaSupplier.getText().equals("Nama Supplier")) {
            JOptionPane.showMessageDialog(null, "Harap isi semua field!");
        }
        try {
            String sql = "UPDATE data_supplier SET supplier_name=? WHERE supplier_id=?";
            try (PreparedStatement stat = con.prepareStatement(sql)) {
                stat.setString(1, txNamaSupplier.getText());
                stat.setString(2, txIdSupplier.getText());

                int rowsInserted = stat.executeUpdate();
                if (rowsInserted > 0) {
                    JOptionPane.showMessageDialog(null, "Berhasil ubah data suppplier");
                    clear();
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal ubah data supplier" + e.getMessage());
        }
    }

    private void delete() {
        if (tabelSupplier.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(null, "Pilih data pada tabel terlebih dahulu!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(null,
                "Apakah Anda yakin ingin menghapus data ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Begin transaction
                con.setAutoCommit(false);

                // Delete from bobot_supplier table
                String sql1 = "DELETE FROM bobot_supplier WHERE supplier_id=?";
                try (PreparedStatement stat1 = con.prepareStatement(sql1)) {
                    stat1.setString(1, txIdSupplier.getText());
                    stat1.executeUpdate();
                }

                // Delete from normalisasi table
                String sql2 = "DELETE FROM normalisasi WHERE supplier_id=?";
                try (PreparedStatement stat2 = con.prepareStatement(sql2)) {
                    stat2.setString(1, txIdSupplier.getText());
                    stat2.executeUpdate();
                }

                // Delete from hasil_saw_supplier table
                String sql3 = "DELETE FROM hasil_saw_supplier WHERE supplier_id=?";
                try (PreparedStatement stat3 = con.prepareStatement(sql3)) {
                    stat3.setString(1, txIdSupplier.getText());
                    stat3.executeUpdate();
                }

                // Delete from data_supplier table
                String sql4 = "DELETE FROM data_supplier WHERE supplier_id=?";
                try (PreparedStatement stat4 = con.prepareStatement(sql4)) {
                    stat4.setString(1, txIdSupplier.getText());
                    int rowsDeleted = stat4.executeUpdate();
                    if (rowsDeleted > 0) {
                        JOptionPane.showMessageDialog(null, "Berhasil hapus data supplier beserta data terkait.");
                        con.commit();
                        clear();
                    }
                }
            } catch (SQLException e) {
                try {
                    // Rollback in case of an error
                    con.rollback();
                } catch (SQLException rollbackEx) {
                    JOptionPane.showMessageDialog(null, "Gagal rollback: " + rollbackEx.getMessage());
                }
                JOptionPane.showMessageDialog(null, "Gagal hapus data supplier: " + e.getMessage());
            } finally {
                try {
                    con.setAutoCommit(true);
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(null, "Gagal mengembalikan status auto-commit: " + e.getMessage());
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        panel2 = new component.Panel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tabelSupplier = new javax.swing.JTable();
        txPencarian = new component.TextField_Underline();
        panel1 = new component.Panel();
        jLabel1 = new javax.swing.JLabel();
        underlineLabel1 = new component.UnderlineLabel();
        txIdSupplier = new component.TextField();
        underlineLabel2 = new component.UnderlineLabel();
        txNamaSupplier = new component.TextField();
        btnSimpan = new component.Button();
        btnUbah = new component.Button();
        btnHapus = new component.Button();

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

        setName("supplier"); // NOI18N
        setPreferredSize(new java.awt.Dimension(1008, 770));

        panel2.setBackground(new java.awt.Color(254, 216, 177));
        panel2.setRoundBottomLeft(50);
        panel2.setRoundBottomRight(50);
        panel2.setRoundTopLeft(50);
        panel2.setRoundTopRight(50);

        tabelSupplier.setBackground(new java.awt.Color(255, 255, 255));
        tabelSupplier.setFont(new java.awt.Font("Serif", 0, 14)); // NOI18N
        tabelSupplier.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "ID Supplier", "Nama Supplier"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabelSupplier.setRowHeight(30);
        tabelSupplier.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelSupplierMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tabelSupplier);
        if (tabelSupplier.getColumnModel().getColumnCount() > 0) {
            tabelSupplier.getColumnModel().getColumn(0).setResizable(false);
            tabelSupplier.getColumnModel().getColumn(1).setResizable(false);
        }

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
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txPencarian, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panel2Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(jScrollPane2)))
                .addGap(20, 20, 20))
        );
        panel2Layout.setVerticalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel2Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(txPencarian, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 427, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        panel1.setBackground(new java.awt.Color(254, 216, 177));
        panel1.setRoundBottomLeft(50);
        panel1.setRoundBottomRight(50);
        panel1.setRoundTopLeft(50);
        panel1.setRoundTopRight(50);

        jLabel1.setFont(new java.awt.Font("Serif", 1, 20)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Data Supplier");

        underlineLabel1.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel1.setText("ID Supplier");
        underlineLabel1.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        txIdSupplier.setBackground(new java.awt.Color(204, 204, 204, 0));
        txIdSupplier.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txIdSupplier.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N

        underlineLabel2.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel2.setText("Nama Supplier");
        underlineLabel2.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        txNamaSupplier.setBackground(new java.awt.Color(204, 204, 204, 0));
        txNamaSupplier.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txNamaSupplier.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N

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

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 865, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panel1Layout.createSequentialGroup()
                                .addComponent(underlineLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txIdSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 268, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(panel1Layout.createSequentialGroup()
                                .addGap(37, 37, 37)
                                .addComponent(underlineLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txNamaSupplier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(panel1Layout.createSequentialGroup()
                                .addGap(12, 12, 12)
                                .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 267, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 261, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addGap(20, 20, 20))
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(underlineLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 40, Short.MAX_VALUE)
                        .addComponent(txIdSupplier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(underlineLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txNamaSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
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
                    .addComponent(panel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(40, 40, 40))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(panel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(panel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(34, 34, 34))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        create();
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        update();
    }//GEN-LAST:event_btnUbahActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        delete();
    }//GEN-LAST:event_btnHapusActionPerformed

    private void tabelSupplierMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelSupplierMouseClicked
        int bar = tabelSupplier.getSelectedRow();
        DefaultTableModel tabmode = (DefaultTableModel) tabelSupplier.getModel();
        if (bar != -1) {
            String a = tabmode.getValueAt(bar, 0).toString();
            String b = tabmode.getValueAt(bar, 1).toString();
            txIdSupplier.setEditable(false);
            txIdSupplier.setText(a);
            txIdSupplier.setForeground(Color.GRAY);
            txNamaSupplier.setText(b);
            txNamaSupplier.setForeground(Color.BLACK);
        }
    }//GEN-LAST:event_tabelSupplierMouseClicked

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

    private void txPencarianKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txPencarianKeyTyped
        DefaultTableModel tabmode;
        Object[] Baris
                = {
                    "ID Supplier", "Nama Supplier"
                };
        tabmode = new DefaultTableModel(null, Baris);
        tabelSupplier.setModel(tabmode);
        tabelSupplier.setModel(tabmode);
        tabelSupplier.getTableHeader().setFont(new Font("Serif", Font.BOLD, 14));
        String cari = txPencarian.getText();

        try {
            String sql = "SELECT * FROM data_supplier WHERE supplier_id LIKE '%" + cari + "%' OR "
                    + "supplier_name LIKE '%" + cari + "%'";
            try (Statement stat = con.createStatement(); ResultSet rs = stat.executeQuery(sql)) {
                while (rs.next()) {
                    String id = rs.getString("supplier_id");
                    String nama = rs.getString("supplier_name");

                    Object[] rowData
                            = {
                                id, nama
                            };
                    tabmode.addRow(rowData);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Data gagal dicari\n" + e.getMessage());
        }
    }//GEN-LAST:event_txPencarianKeyTyped

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private component.Button btnHapus;
    private component.Button btnSimpan;
    private component.Button btnUbah;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private component.Panel panel1;
    private component.Panel panel2;
    private javax.swing.JTable tabelSupplier;
    private component.TextField txIdSupplier;
    private component.TextField txNamaSupplier;
    private component.TextField_Underline txPencarian;
    private component.UnderlineLabel underlineLabel1;
    private component.UnderlineLabel underlineLabel2;
    // End of variables declaration//GEN-END:variables
}
