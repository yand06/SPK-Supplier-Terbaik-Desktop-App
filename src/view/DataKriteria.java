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

public class DataKriteria extends javax.swing.JPanel {

    private final Connection con = new connection().connect();

    public DataKriteria() {
        initComponents();
        setBackground(new Color(0, 0, 0, 0));
        tabelKriteria.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
        tabelKriteria.setDefaultRenderer(Object.class, new CustomCellRenderer());
        tabelKriteria.getTableHeader().setReorderingAllowed(false);
        tabelKriteria.getTableHeader().setResizingAllowed(false);
        tabelKriteria.getTableHeader().setPreferredSize(new Dimension(0, 30));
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
        addPlaceholder(txIdKriteria, "ID Kriteria");
        addPlaceholder(txNamaKriteria, "Nama Kriteria");
        addPlaceholder(txBobotKriteria, "Bobot Kriteria");
        addPlaceholder(txPencarian, "Pencarian");
        cbbJenisKriteria.setSelectedIndex(0);
        dataKriteria();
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

    private void addKriteria() {
        String idKriteria = txIdKriteria.getText();
        String namaKriteria = txNamaKriteria.getText();
        String bobotKriteria = txBobotKriteria.getText();
        String jenisKriteria = cbbJenisKriteria.getSelectedItem().toString();

        if (idKriteria.isEmpty() || namaKriteria.isEmpty() || bobotKriteria.isEmpty() || jenisKriteria.equals("Pilih Jenis Kriteria")) {
            System.out.println("All fields must be filled");
            return;
        }

        String sql = "INSERT INTO data_kriteria (id_kriteria, nama_kriteria, bobot_kriteria, jenis_kriteria) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, idKriteria);
            pst.setString(2, namaKriteria);
            pst.setString(3, bobotKriteria);
            pst.setString(4, jenisKriteria);

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Berhasil simpan data kriteria");
            dataKriteria();
            clear();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal simpan data kriteria");
            e.printStackTrace();
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void updateKriteria() {
        int bar = tabelKriteria.getSelectedRow();
        if (bar != -1) {
            String idKriteria = txIdKriteria.getText();
            String namaKriteria = txNamaKriteria.getText();
            String bobotKriteria = txBobotKriteria.getText();
            String jenisKriteria = cbbJenisKriteria.getSelectedItem().toString();

            if (namaKriteria.isEmpty() || bobotKriteria.isEmpty() || jenisKriteria.equals("Pilih Jenis Kriteria")) {
                System.out.println("All fields must be filled");
                return;
            }

            String sql = "UPDATE data_kriteria SET nama_kriteria = ?, bobot_kriteria = ?, jenis_kriteria = ? WHERE id_kriteria = ?";

            try (PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setString(1, namaKriteria);
                pst.setString(2, bobotKriteria);
                pst.setString(3, jenisKriteria);
                pst.setString(4, idKriteria);

                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Berhasil ubah data kriteria");
                dataKriteria();
                clear();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal ubah data kriteria");
                e.printStackTrace();
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void deleteKriteria() {
        int bar = tabelKriteria.getSelectedRow();
        if (bar != -1) {
            String idKriteria = tabelKriteria.getValueAt(bar, 0).toString();

            String sql = "DELETE FROM data_kriteria WHERE id_kriteria = ?";

            try (PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setString(1, idKriteria);

                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Berhasil menghapus kriteria");
                dataKriteria();
                clear();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus kriteria");
                e.printStackTrace();
                System.out.println("Error: " + e.getMessage());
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
        tabelKriteria = new javax.swing.JTable();
        txPencarian = new component.TextField_Underline();
        panel1 = new component.Panel();
        jLabel1 = new javax.swing.JLabel();
        underlineLabel1 = new component.UnderlineLabel();
        txIdKriteria = new component.TextField();
        underlineLabel2 = new component.UnderlineLabel();
        txNamaKriteria = new component.TextField();
        underlineLabel3 = new component.UnderlineLabel();
        txBobotKriteria = new component.TextField();
        underlineLabel4 = new component.UnderlineLabel();
        btnHapus = new component.Button();
        btnSimpan = new component.Button();
        btnUbah = new component.Button();
        cbbJenisKriteria = new component.UnderlineComboBox();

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
        setName("kriteria"); // NOI18N
        setPreferredSize(new java.awt.Dimension(991, 622));

        panel2.setBackground(new java.awt.Color(254, 216, 177));
        panel2.setRoundBottomLeft(50);
        panel2.setRoundBottomRight(50);
        panel2.setRoundTopLeft(50);
        panel2.setRoundTopRight(50);

        tabelKriteria.setBackground(new java.awt.Color(255, 255, 255));
        tabelKriteria.setFont(new java.awt.Font("Serif", 0, 14)); // NOI18N
        tabelKriteria.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID Kriteria", "Nama Kriteria", "Bobot Kriteria", "Jenis Kriteria"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabelKriteria.setRowHeight(30);
        tabelKriteria.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelKriteriaMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tabelKriteria);
        if (tabelKriteria.getColumnModel().getColumnCount() > 0) {
            tabelKriteria.getColumnModel().getColumn(0).setResizable(false);
            tabelKriteria.getColumnModel().getColumn(1).setResizable(false);
            tabelKriteria.getColumnModel().getColumn(2).setResizable(false);
            tabelKriteria.getColumnModel().getColumn(3).setResizable(false);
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
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 217, Short.MAX_VALUE)
                .addGap(25, 25, 25))
        );

        panel1.setBackground(new java.awt.Color(254, 216, 177));
        panel1.setRoundBottomLeft(50);
        panel1.setRoundBottomRight(50);
        panel1.setRoundTopLeft(50);
        panel1.setRoundTopRight(50);

        jLabel1.setFont(new java.awt.Font("Serif", 1, 20)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Data Kriteria");

        underlineLabel1.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel1.setText("ID Kriteria");
        underlineLabel1.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        txIdKriteria.setBackground(new java.awt.Color(204, 204, 204, 0));
        txIdKriteria.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txIdKriteria.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N

        underlineLabel2.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel2.setText("Nama Kriteria");
        underlineLabel2.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        txNamaKriteria.setBackground(new java.awt.Color(204, 204, 204, 0));
        txNamaKriteria.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txNamaKriteria.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N

        underlineLabel3.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel3.setText("Bobot Kriteria");
        underlineLabel3.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        txBobotKriteria.setBackground(new java.awt.Color(204, 204, 204, 0));
        txBobotKriteria.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txBobotKriteria.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N

        underlineLabel4.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel4.setText("Jenis Kriteria");
        underlineLabel4.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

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

        cbbJenisKriteria.setBackground(new java.awt.Color(255, 255, 255, 0));
        cbbJenisKriteria.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Pilih Jenis Kriteria", "Benefit", "Cost" }));
        cbbJenisKriteria.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 865, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panel1Layout.createSequentialGroup()
                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(40, 40, 40)
                        .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 267, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(40, 40, 40)
                        .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 259, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panel1Layout.createSequentialGroup()
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(underlineLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(underlineLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txBobotKriteria, javax.swing.GroupLayout.PREFERRED_SIZE, 272, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txIdKriteria, javax.swing.GroupLayout.PREFERRED_SIZE, 272, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(61, 61, 61)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(underlineLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(underlineLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txNamaKriteria, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cbbJenisKriteria, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addGap(20, 20, 20))
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(underlineLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txIdKriteria, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(underlineLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txBobotKriteria, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(txNamaKriteria, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(underlineLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(underlineLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cbbJenisKriteria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(20, 20, 20))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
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

    private void tabelKriteriaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelKriteriaMouseClicked
        int bar = tabelKriteria.getSelectedRow();
        DefaultTableModel tabmode = (DefaultTableModel) tabelKriteria.getModel();
        if (bar != -1) {
            String a = tabmode.getValueAt(bar, 0).toString();
            String b = tabmode.getValueAt(bar, 1).toString();
            String c = tabmode.getValueAt(bar, 2).toString();
            String d = tabmode.getValueAt(bar, 3).toString();
            txIdKriteria.setEditable(false);
            txIdKriteria.setText(a);
            txIdKriteria.setForeground(Color.GRAY);
            txNamaKriteria.setText(b);
            txNamaKriteria.setForeground(Color.BLACK);
            txBobotKriteria.setText(c);
            txBobotKriteria.setForeground(Color.BLACK);
            cbbJenisKriteria.setSelectedItem(d);
            cbbJenisKriteria.setForeground(Color.BLACK);
        }
    }//GEN-LAST:event_tabelKriteriaMouseClicked

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        addKriteria();
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        updateKriteria();
    }//GEN-LAST:event_btnUbahActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        deleteKriteria();
    }//GEN-LAST:event_btnHapusActionPerformed

    private void txPencarianKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txPencarianKeyTyped
        DefaultTableModel tabmode;
        Object[] Baris
                = {
                    "ID Kriteria", "Nama Kriteria", "Bobot Kriteria", "Jenis Kriteria"
                };
        tabmode = new DefaultTableModel(null, Baris);
        tabelKriteria.setModel(tabmode);
        tabelKriteria.setModel(tabmode);
        tabelKriteria.getTableHeader().setFont(new Font("Serif", Font.BOLD, 14));
        String cari = txPencarian.getText();

        try {
            String sql = "SELECT * FROM data_kriteria WHERE id_kriteria LIKE '%" + cari + "%' OR "
                    + "nama_kriteria LIKE '%" + cari + "%' OR bobot_kriteria LIKE '%" + cari + "%' OR "
                    + "jenis_kriteria LIKE '%" + cari + "%'";
            try (Statement stat = con.createStatement(); ResultSet rs = stat.executeQuery(sql)) {
                while (rs.next()) {
                    String idK = rs.getString("id_kriteria");
                    String idSK = rs.getString("nama_kriteria");
                    String sK = rs.getString("bobot_kriteria");
                    String b = rs.getString("jenis_kriteria");

                    Object[] rowData
                            = {
                                idK, idSK, sK, b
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
    private component.UnderlineComboBox cbbJenisKriteria;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private component.Panel panel1;
    private component.Panel panel2;
    private javax.swing.JTable tabelKriteria;
    private component.TextField txBobotKriteria;
    private component.TextField txIdKriteria;
    private component.TextField txNamaKriteria;
    private component.TextField_Underline txPencarian;
    private component.UnderlineLabel underlineLabel1;
    private component.UnderlineLabel underlineLabel2;
    private component.UnderlineLabel underlineLabel3;
    private component.UnderlineLabel underlineLabel4;
    // End of variables declaration//GEN-END:variables
}
