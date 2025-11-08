package view;

import component.CustomCellRenderer;
import component.CustomHeaderRenderer;
import config.connection;
import java.awt.Color;
import java.awt.Dimension;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.table.DefaultTableModel;

public class PilihSupplier extends javax.swing.JFrame {

    int x, y;
    private final Connection con = new connection().connect();
    private SupplierSelectionListener selectionListener;
    private DefaultTableModel tabmode;

    public PilihSupplier() {
        initComponents();
        setBackground(new Color(0, 0, 0, 0));
        TabelPilihSupplier.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
        TabelPilihSupplier.setDefaultRenderer(Object.class, new CustomCellRenderer());
        TabelPilihSupplier.getTableHeader().setReorderingAllowed(false);
        TabelPilihSupplier.getTableHeader().setResizingAllowed(false);
        TabelPilihSupplier.getTableHeader().setPreferredSize(new Dimension(0, 30));
        dataSupplier();
    }

    private void dataSupplier() {
        String sql = "SELECT * FROM data_supplier";
        DefaultTableModel model = (DefaultTableModel) TabelPilihSupplier.getModel();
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

    public interface SupplierSelectionListener {

        void onSupplierSelected(String id, String namaSupplier);
    }

    public void setSupplierSelectionListener(SupplierSelectionListener listener) {
        this.selectionListener = listener;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panel1 = new component.Panel();
        panel2 = new component.Panel();
        jScrollPane1 = new javax.swing.JScrollPane();
        TabelPilihSupplier = new javax.swing.JTable();
        btnBatal = new component.Button();
        underlineLabel1 = new component.UnderlineLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);

        panel1.setBackground(new java.awt.Color(102, 102, 102));
        panel1.setRoundBottomLeft(35);
        panel1.setRoundBottomRight(35);
        panel1.setRoundTopLeft(35);
        panel1.setRoundTopRight(35);
        panel1.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent evt) {
                panel1MouseDragged(evt);
            }
        });
        panel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                panel1MousePressed(evt);
            }
        });

        panel2.setBackground(new java.awt.Color(244, 244, 244));
        panel2.setRoundBottomLeft(35);
        panel2.setRoundBottomRight(35);
        panel2.setRoundTopLeft(35);
        panel2.setRoundTopRight(35);

        TabelPilihSupplier.setBackground(new java.awt.Color(255, 255, 255));
        TabelPilihSupplier.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "ID Supplier", "Nama Supplier"
            }
        ));
        TabelPilihSupplier.setRowHeight(30);
        TabelPilihSupplier.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                TabelPilihSupplierMouseClicked(evt);
            }
        });
        TabelPilihSupplier.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TabelPilihSupplierKeyPressed(evt);
            }
        });
        jScrollPane1.setViewportView(TabelPilihSupplier);

        btnBatal.setBackground(new java.awt.Color(204, 204, 204));
        btnBatal.setForeground(new java.awt.Color(255, 255, 255));
        btnBatal.setText("Batal");
        btnBatal.setFont(new java.awt.Font("Serif", 1, 15)); // NOI18N
        btnBatal.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnBatalMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnBatalMouseExited(evt);
            }
        });
        btnBatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatalActionPerformed(evt);
            }
        });

        underlineLabel1.setForeground(new java.awt.Color(33, 33, 33));
        underlineLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        underlineLabel1.setText("Pilih Supplier");
        underlineLabel1.setFont(new java.awt.Font("Serif", 1, 20)); // NOI18N

        javax.swing.GroupLayout panel2Layout = new javax.swing.GroupLayout(panel2);
        panel2.setLayout(panel2Layout);
        panel2Layout.setHorizontalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel2Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(underlineLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 618, Short.MAX_VALUE))
                .addGap(10, 10, 10))
        );
        panel2Layout.setVerticalGroup(
            panel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(underlineLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 325, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10))
        );

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(panel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        dispose();
    }//GEN-LAST:event_btnBatalActionPerformed

    private void btnBatalMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnBatalMouseEntered
        btnBatal.setBackground(new Color(236, 177, 118));
    }//GEN-LAST:event_btnBatalMouseEntered

    private void btnBatalMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnBatalMouseExited
        btnBatal.setBackground(new Color(204, 204, 204));
    }//GEN-LAST:event_btnBatalMouseExited

    private void panel1MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panel1MousePressed
        x = evt.getX();
        y = evt.getY();
    }//GEN-LAST:event_panel1MousePressed

    private void panel1MouseDragged(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_panel1MouseDragged
        int X = evt.getXOnScreen();
        int Y = evt.getYOnScreen();
        this.setLocation(X - x, Y - y);
    }//GEN-LAST:event_panel1MouseDragged

    private void TabelPilihSupplierMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TabelPilihSupplierMouseClicked
        int selectedRow = TabelPilihSupplier.getSelectedRow();
        if (selectedRow >= 0) {
            tabmode = (DefaultTableModel) TabelPilihSupplier.getModel();
            String id = tabmode.getValueAt(selectedRow, 0).toString();
            String namaSupplier = tabmode.getValueAt(selectedRow, 1).toString();

            if (selectionListener != null) {
                selectionListener.onSupplierSelected(id, namaSupplier);
            }
            dispose();
        }
    }//GEN-LAST:event_TabelPilihSupplierMouseClicked

    private void TabelPilihSupplierKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TabelPilihSupplierKeyPressed
        int selectedRow = TabelPilihSupplier.getSelectedRow();
        if (selectedRow >= 0) {
            tabmode = (DefaultTableModel) TabelPilihSupplier.getModel();
            String id = tabmode.getValueAt(selectedRow, 0).toString();
            String namaSupplier = tabmode.getValueAt(selectedRow, 1).toString();

            if (selectionListener != null) {
                // Pass the selected supplier info to the listener
                selectionListener.onSupplierSelected(id, namaSupplier);
            }
            dispose();  // Close the window after selecting
        }
    }//GEN-LAST:event_TabelPilihSupplierKeyPressed

    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(PilihSupplier.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(PilihSupplier.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(PilihSupplier.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PilihSupplier.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PilihSupplier().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable TabelPilihSupplier;
    private component.Button btnBatal;
    private javax.swing.JScrollPane jScrollPane1;
    private component.Panel panel1;
    private component.Panel panel2;
    private component.UnderlineLabel underlineLabel1;
    // End of variables declaration//GEN-END:variables
}
