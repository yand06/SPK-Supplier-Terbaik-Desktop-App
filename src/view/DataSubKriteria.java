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

public class DataSubKriteria extends javax.swing.JPanel {

    private final Connection con = new connection().connect();

    public DataSubKriteria() {
        initComponents();
        setBackground(new Color(0, 0, 0, 0));
        tabelSubKriteria.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
        tabelSubKriteria.setDefaultRenderer(Object.class, new CustomCellRenderer());
        tabelSubKriteria.getTableHeader().setReorderingAllowed(false);
        tabelSubKriteria.getTableHeader().setResizingAllowed(false);
        tabelSubKriteria.getTableHeader().setPreferredSize(new Dimension(0, 30));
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
        addPlaceholder(txIdSubKriteria, "ID Sub Kriteria");
        addPlaceholder(txSubKriteria, "Nama Sub Kriteria");
        addPlaceholder(txBobotSubKriteria, "Bobot Sub Kriteria");
        addPlaceholder(txPencarian, "Pencarian");
        dataSubKriteria();
    }

    private void dataSubKriteria() {
        String sql = "SELECT * FROM data_sub_kriteria";
        DefaultTableModel model = (DefaultTableModel) tabelSubKriteria.getModel();
        model.setRowCount(0);
        try {
            ResultSet hasil;
            try (Statement stat = con.createStatement()) {
                hasil = stat.executeQuery(sql);
                while (hasil.next()) {
                    String b = hasil.getString("id_subkriteria");
                    String a = hasil.getString("kriteria_id");
                    String c = hasil.getString("subkriteria");
                    String d = hasil.getString("bobot_subkriteria");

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

    private void addSubKriteria() {
        String idKriteria = txIdKriteria.getText();
        String idSubKriteria = txIdSubKriteria.getText();
        String subKriteria = txSubKriteria.getText();
        String bobotSubKriteria = txBobotSubKriteria.getText();

        if (idKriteria.isEmpty() || idSubKriteria.isEmpty() || subKriteria.isEmpty() || bobotSubKriteria.isEmpty()) {
            System.out.println("All fields must be filled");
            return;
        }

        String sql = "INSERT INTO data_sub_kriteria (kriteria_id, subkriteria, bobot_subkriteria) VALUES (?, ?, ?)";

        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, idKriteria);
            pst.setString(2, subKriteria);
            pst.setString(3, bobotSubKriteria);

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Berhasil simpan data subkriteria");
            dataSubKriteria();
            clear();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal simpan data subkriteria");
            e.printStackTrace();
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void updateSubKriteria() {
        int bar = tabelSubKriteria.getSelectedRow();
        if (bar != -1) {
            String idKriteria = txIdKriteria.getText();
            String idSubKriteria = txIdSubKriteria.getText();
            String subKriteria = txSubKriteria.getText();
            String bobotSubKriteria = txBobotSubKriteria.getText();

            if (subKriteria.isEmpty() || bobotSubKriteria.isEmpty()) {
                System.out.println("Sub Kriteria and Bobot Sub Kriteria cannot be empty");
                return;
            }

            String sql = "UPDATE data_sub_kriteria SET subkriteria = ?, bobot_subkriteria = ? WHERE id_subkriteria = ? AND kriteria_id = ?";

            try (PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setString(1, subKriteria);
                pst.setString(2, bobotSubKriteria);
                pst.setString(3, idSubKriteria);
                pst.setString(4, idKriteria);

                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Berhasil ubah data subkriteria");
                dataSubKriteria();
                clear();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal ubah data subkriteria");
                e.printStackTrace();
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void deleteSubKriteria() {
        int bar = tabelSubKriteria.getSelectedRow();
        if (bar != -1) {
            String idSubKriteria = tabelSubKriteria.getValueAt(bar, 1).toString();
            String idKriteria = tabelSubKriteria.getValueAt(bar, 0).toString();

            String sql = "DELETE FROM data_sub_kriteria WHERE id_subkriteria = ? AND kriteria_id = ?";

            try (PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setString(1, idSubKriteria);
                pst.setString(2, idKriteria);

                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Berhasil hapus data subkriteria");
                dataSubKriteria();
                clear();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal hapus data subkriteria");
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
        tabelSubKriteria = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        txPencarian = new component.TextField_Underline();
        panel1 = new component.Panel();
        jLabel1 = new javax.swing.JLabel();
        underlineLabel1 = new component.UnderlineLabel();
        txIdKriteria = new component.TextField();
        underlineLabel2 = new component.UnderlineLabel();
        txIdSubKriteria = new component.TextField();
        underlineLabel3 = new component.UnderlineLabel();
        txSubKriteria = new component.TextField();
        underlineLabel4 = new component.UnderlineLabel();
        btnSimpan = new component.Button();
        btnUbah = new component.Button();
        btnHapus = new component.Button();
        txBobotSubKriteria = new component.TextField();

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
        setName("subKriteria"); // NOI18N
        setPreferredSize(new java.awt.Dimension(991, 622));

        panel2.setBackground(new java.awt.Color(254, 216, 177));
        panel2.setRoundBottomLeft(50);
        panel2.setRoundBottomRight(50);
        panel2.setRoundTopLeft(50);
        panel2.setRoundTopRight(50);

        tabelSubKriteria.setBackground(new java.awt.Color(255, 255, 255));
        tabelSubKriteria.setFont(new java.awt.Font("Serif", 0, 14)); // NOI18N
        tabelSubKriteria.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID Kriteria", "ID Sub Kriteria", "Sub Kriteria", "Bobot"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabelSubKriteria.setRowHeight(30);
        tabelSubKriteria.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tabelSubKriteriaMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tabelSubKriteria);
        if (tabelSubKriteria.getColumnModel().getColumnCount() > 0) {
            tabelSubKriteria.getColumnModel().getColumn(0).setResizable(false);
            tabelSubKriteria.getColumnModel().getColumn(1).setResizable(false);
            tabelSubKriteria.getColumnModel().getColumn(2).setResizable(false);
            tabelSubKriteria.getColumnModel().getColumn(3).setResizable(false);
        }

        jLabel2.setFont(new java.awt.Font("Serif", 2, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(102, 102, 102));
        jLabel2.setText("*Keterangan : C1 = Harga, C2 = Kualitas, C3 = Ketepatan Waktu, C4 = Kapasitas Produksi, C5 = Reputasi Supplier");

        txPencarian.setBackground(new java.awt.Color(255, 255, 255, 0));
        txPencarian.setText("Pencarian");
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
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 861, Short.MAX_VALUE)))
                .addGap(25, 25, 25))
        );
        panel2Layout.setVerticalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel2Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(txPencarian, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 188, Short.MAX_VALUE)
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
        jLabel1.setText("Data Sub Kriteria");

        underlineLabel1.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel1.setText("ID Kriteria");
        underlineLabel1.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        txIdKriteria.setBackground(new java.awt.Color(204, 204, 204, 0));
        txIdKriteria.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txIdKriteria.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N

        underlineLabel2.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel2.setText("ID Sub Kriteria");
        underlineLabel2.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        txIdSubKriteria.setBackground(new java.awt.Color(204, 204, 204, 0));
        txIdSubKriteria.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txIdSubKriteria.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N

        underlineLabel3.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel3.setText("Nama Sub Kriteria");
        underlineLabel3.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

        txSubKriteria.setBackground(new java.awt.Color(204, 204, 204, 0));
        txSubKriteria.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txSubKriteria.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N

        underlineLabel4.setForeground(new java.awt.Color(0, 0, 0));
        underlineLabel4.setText("Bobot Sub Kriteria");
        underlineLabel4.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N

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

        txBobotSubKriteria.setBackground(new java.awt.Color(204, 204, 204, 0));
        txBobotSubKriteria.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txBobotSubKriteria.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(underlineLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(underlineLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txIdKriteria, javax.swing.GroupLayout.DEFAULT_SIZE, 247, Short.MAX_VALUE)
                            .addComponent(txSubKriteria, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(94, 94, 94)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(underlineLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(underlineLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txIdSubKriteria, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txBobotSubKriteria, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 267, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel1Layout.createSequentialGroup()
                        .addGap(0, 300, Short.MAX_VALUE)
                        .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 271, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(44, 44, 44)
                        .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 256, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(underlineLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txIdKriteria, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(txIdSubKriteria, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(underlineLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txSubKriteria, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addComponent(underlineLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(underlineLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txBobotSubKriteria, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(22, 22, 22)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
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
                .addGap(33, 33, 33))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSimpanMouseExited
        btnSimpan.setBackground(new Color(236, 177, 118));
    }//GEN-LAST:event_btnSimpanMouseExited

    private void btnUbahMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnUbahMouseExited
        btnUbah.setBackground(new Color(236, 177, 118));
    }//GEN-LAST:event_btnUbahMouseExited

    private void btnHapusMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnHapusMouseExited
        btnHapus.setBackground(new Color(236, 177, 118));
    }//GEN-LAST:event_btnHapusMouseExited

    private void btnSimpanMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSimpanMouseEntered
        btnSimpan.setBackground(new Color(156, 84, 36));
    }//GEN-LAST:event_btnSimpanMouseEntered

    private void btnUbahMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnUbahMouseEntered
        btnUbah.setBackground(new Color(156, 84, 36));
    }//GEN-LAST:event_btnUbahMouseEntered

    private void btnHapusMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnHapusMouseEntered
        btnHapus.setBackground(new Color(156, 84, 36));
    }//GEN-LAST:event_btnHapusMouseEntered

    private void tabelSubKriteriaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tabelSubKriteriaMouseClicked
        int bar = tabelSubKriteria.getSelectedRow();
        DefaultTableModel tabmode = (DefaultTableModel) tabelSubKriteria.getModel();
        if (bar != -1) {
            String a = tabmode.getValueAt(bar, 0).toString();
            String b = tabmode.getValueAt(bar, 1).toString();
            String c = tabmode.getValueAt(bar, 2).toString();
            String d = tabmode.getValueAt(bar, 3).toString();
            txIdKriteria.setEditable(false);
            txIdKriteria.setText(a);
            txIdKriteria.setForeground(Color.GRAY);
            txIdSubKriteria.setText(b);
            txIdSubKriteria.setForeground(Color.BLACK);
            txSubKriteria.setText(c);
            txSubKriteria.setForeground(Color.BLACK);
            txBobotSubKriteria.setText(d);
            txBobotSubKriteria.setForeground(Color.BLACK);
        }
    }//GEN-LAST:event_tabelSubKriteriaMouseClicked

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        addSubKriteria();
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        updateSubKriteria();
    }//GEN-LAST:event_btnUbahActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        deleteSubKriteria();
    }//GEN-LAST:event_btnHapusActionPerformed

    private void txPencarianKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txPencarianKeyTyped
        DefaultTableModel tabmode;
        Object[] Baris
                = {
                    "ID Kriteria", "ID Sub Kriteria", "Sub Kriteria", "Bobot"
                };
        tabmode = new DefaultTableModel(null, Baris);
        tabelSubKriteria.setModel(tabmode);
        tabelSubKriteria.setModel(tabmode);
        tabelSubKriteria.getTableHeader().setFont(new Font("Serif", Font.BOLD, 14));
        String cari = txPencarian.getText();

        try {
            String sql = "SELECT * FROM data_sub_kriteria WHERE id_subkriteria LIKE '%" + cari + "%' OR "
                    + "kriteria_id LIKE '%" + cari + "%' OR subkriteria LIKE '%" + cari + "%' OR "
                    + "bobot_subkriteria LIKE '%" + cari + "%'";
            try (Statement stat = con.createStatement(); ResultSet rs = stat.executeQuery(sql)) {
                while (rs.next()) {
                    String idK = rs.getString("id_subkriteria");
                    String idSK = rs.getString("kriteria_id");
                    String sK = rs.getString("subkriteria");
                    String b = rs.getString("bobot_subkriteria");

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
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private component.Panel panel1;
    private component.Panel panel2;
    private javax.swing.JTable tabelSubKriteria;
    private component.TextField txBobotSubKriteria;
    private component.TextField txIdKriteria;
    private component.TextField txIdSubKriteria;
    private component.TextField_Underline txPencarian;
    private component.TextField txSubKriteria;
    private component.UnderlineLabel underlineLabel1;
    private component.UnderlineLabel underlineLabel2;
    private component.UnderlineLabel underlineLabel3;
    private component.UnderlineLabel underlineLabel4;
    // End of variables declaration//GEN-END:variables
}
