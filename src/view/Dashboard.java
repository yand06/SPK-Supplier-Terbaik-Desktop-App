package view;

import component.CustomCellRenderer;
import component.CustomHeaderRenderer;
import component.Panel;
import component.PIE_CHART;
import config.connection;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import main.LoginPage;
import yan.chart.ModelChart;

public class Dashboard extends javax.swing.JFrame {

    int xx, xy;
    private final Connection con = new connection().connect();
    PIE_CHART p;
    Perhitungan hitung;

    public Dashboard() {
        initComponents();
        setBackground(new Color(0, 0, 0, 0));
        p = new PIE_CHART();
        hitung = new Perhitungan();
        tabelSupplier.getTableHeader().setDefaultRenderer(new CustomHeaderRenderer());
        tabelSupplier.setDefaultRenderer(Object.class, new CustomCellRenderer());
        tabelSupplier.getTableHeader().setReorderingAllowed(false);
        tabelSupplier.getTableHeader().setResizingAllowed(false);
        tabelSupplier.getTableHeader().setPreferredSize(new Dimension(0, 30));
        chartCurve.setTitleFont(new Font("Serif", Font.BOLD, 16));
        chartCurve.setTitle("Penilaian Supplier");
        chartCurve.addLegend("Nilai Akhir", Color.decode("#7b4397"), Color.decode("#dc2430"));
        chartCurve.addLegend("Harga (30%)", Color.decode("#e65c00"), Color.decode("#F9D423"));
        chartCurve.addLegend("Kualitas (25%)", Color.decode("#0099F7"), Color.decode("#F11712"));
        testChartCurve();
        mainPanel.add(dashBoard);
        refreshData();
    }

    private void refreshData() {
        setCursor();
        updateButtonBackground(sbDashboard);
        dataSupplierWithScore();
        setLabelDetailDataRanking1();
        nilaiAkhirRanking1();
        testChartCurve();
        setBgPanel();
    }

    private void setBgPanel() {
        bgC1.setBackground(p.warnaChart[0]);
        bgC2.setBackground(p.warnaChart[1]);
        bgC3.setBackground(p.warnaChart[2]);
        bgC4.setBackground(p.warnaChart[3]);
        bgC5.setBackground(p.warnaChart[4]);
    }

    private void setLabelDetailDataRanking1() {
        labelHarga.setText("" + p.keterangan[0].replace("C1 (", "").replace(")", ""));
        labelKualitas.setText("" + p.keterangan[1].replace("C2 (", "").replace(")", ""));
        labelKetepatanWaktu.setText("" + p.keterangan[2].replace("C3 (", "").replace(")", ""));
        labelKapasitasProduksi.setText("" + p.keterangan[3].replace("C4 (", "").replace(")", ""));
        labelReputasi.setText("" + p.keterangan[4].replace("C5 (", "").replace(")", ""));
    }

    private void nilaiAkhirRanking1() {
        String sql = "SELECT "
                + "    t2.supplier_name, "
                + "    t1.nilai_akhir "
                + "FROM "
                + "    hasil_saw_supplier AS t1 "
                + "JOIN "
                + "    data_supplier AS t2 ON t1.supplier_id = t2.supplier_id "
                + "ORDER BY "
                + "    t1.nilai_akhir DESC "
                + "LIMIT 1;";

        try {
            // Gunakan try-with-resources untuk memastikan hasil dan statement ditutup secara otomatis
            try (Statement stat = con.createStatement(); ResultSet rs = stat.executeQuery(sql)) {
                while (rs.next()) {
                    String supplier_name = rs.getString("supplier_name");
                    String nilai_akhir = String.format("%.4f", rs.getDouble("nilai_akhir"));

                    // Menampilkan hasil di label
                    labelNamaSupplier.setText(supplier_name);
                    labelNilaiAkhir.setText(nilai_akhir);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void dataSupplierWithScore() {
        hitung.loadHasilPeringkat();
        hitung.tampilkanHasilPeringkat();
        String sql = "SELECT "
                + "    t2.supplier_name, "
                + "    t1.nilai_akhir "
                + "FROM "
                + "    hasil_saw_supplier AS t1 "
                + "JOIN "
                + "    data_supplier AS t2 ON t1.supplier_id = t2.supplier_id "
                + "ORDER BY "
                + "    t1.nilai_akhir DESC;";

        DefaultTableModel model = (DefaultTableModel) tabelSupplier.getModel();
        model.setRowCount(0);
        try {
            ResultSet hasil;
            try (Statement stat = con.createStatement()) {
                hasil = stat.executeQuery(sql);
                int no = 1;
                while (hasil.next()) {
                    String supplier_name = hasil.getString("supplier_name");
                    String nilai_akhir = String.format("%.4f", hasil.getDouble("nilai_akhir"));
                    int ranking = no++;
                    String[] data = {
                        supplier_name, nilai_akhir, String.valueOf(ranking)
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

    private void setCursor() {
        component.Panel[] panels = {
            sbDashboard,
            sbSupplier,
            sbCriteria,
            sbSubCriteria,
            sbBobotSupplier,
            sbCalculate,
            sbReport,
            sbLogout
        };
        for (Panel panel : panels) {
            panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
    }

    private void updateButtonBackground(component.Panel clickPanel) {
        component.Panel[] panels = {
            sbDashboard,
            sbSupplier,
            sbCriteria,
            sbSubCriteria,
            sbBobotSupplier,
            sbCalculate,
            sbReport,
            sbLogout
        };
        for (component.Panel pnl : panels) {
            if (pnl == clickPanel) {
                pnl.setBackground(new java.awt.Color(236, 177, 118));
            } else if (pnl == sbDashboard) {
                pnl.setBackground(new java.awt.Color(156, 84, 36));
            } else {
                pnl.setBackground(new java.awt.Color(156, 84, 36));
            }
        }
    }

    private void testChartCurve() {
        chartCurve.clear();

        // Updated SQL query to fetch harga and kualitas from bobot_supplier
        String sql = "SELECT t2.supplier_id, t1.nilai_akhir, t3.c1 AS harga, t3.c2 AS kualitas "
                + "FROM hasil_saw_supplier AS t1 "
                + "JOIN data_supplier AS t2 ON t1.supplier_id = t2.supplier_id "
                + "JOIN bobot_supplier AS t3 ON t1.supplier_id = t3.supplier_id "
                + " LIMIT 5";
        try (Statement stat = con.createStatement(); ResultSet rs = stat.executeQuery(sql)) {
            while (rs.next()) {
                String supplierId = rs.getString("supplier_id");
                double nilaiAkhir = rs.getDouble("nilai_akhir");
                double harga = rs.getDouble("harga");
                double kualitas = rs.getDouble("kualitas");

                // Add data to the chart
                chartCurve.addData(new ModelChart("ID Supplier: " + supplierId, new double[]{nilaiAkhir, harga, kualitas}));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        chartCurve.start();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        panel1 = new component.Panel();
        sideBar = new component.Panel();
        sbDashboard = new component.Panel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        sbSupplier = new component.Panel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        sbCriteria = new component.Panel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        sbSubCriteria = new component.Panel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        sbBobotSupplier = new component.Panel();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        sbCalculate = new component.Panel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        sbReport = new component.Panel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        sbLogout = new component.Panel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        logoApp = new javax.swing.JLabel();
        close = new javax.swing.JLabel();
        minimize = new javax.swing.JLabel();
        mainPanel = new component.Panel();
        dashBoard = new component.Panel();
        panel3 = new component.Panel();
        chartCurve = new yan.chart.CurveLineChart();
        panel4 = new component.Panel();
        jLabel18 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tabelSupplier = new javax.swing.JTable();
        panel5 = new component.Panel();
        jLabel16 = new javax.swing.JLabel();
        Pie_Chart = new component.PIE_CHART();
        labelNamaSupplier = new javax.swing.JLabel();
        labelHarga = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        labelKualitas = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        labelKetepatanWaktu = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        labelKapasitasProduksi = new javax.swing.JLabel();
        labelReputasi = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        labelNilaiAkhir = new javax.swing.JLabel();
        bgC1 = new component.Panel();
        bgC2 = new component.Panel();
        bgC3 = new component.Panel();
        bgC4 = new component.Panel();
        bgC5 = new component.Panel();
        jLabel2 = new javax.swing.JLabel();

        jLabel1.setText("jLabel1");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent evt) {
                formMouseDragged(evt);
            }
        });
        addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                formMousePressed(evt);
            }
        });
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        panel1.setBackground(new java.awt.Color(236, 177, 118));
        panel1.setRoundBottomLeft(50);
        panel1.setRoundBottomRight(50);
        panel1.setRoundTopLeft(50);
        panel1.setRoundTopRight(50);

        sideBar.setBackground(new java.awt.Color(156, 84, 36));
        sideBar.setRoundBottomLeft(50);
        sideBar.setRoundBottomRight(50);
        sideBar.setRoundTopLeft(50);
        sideBar.setRoundTopRight(50);

        sbDashboard.setBackground(new java.awt.Color(236, 177, 118));
        sbDashboard.setRoundBottomLeft(20);
        sbDashboard.setRoundBottomRight(20);
        sbDashboard.setRoundTopLeft(20);
        sbDashboard.setRoundTopRight(20);
        sbDashboard.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                sbDashboardMouseClicked(evt);
            }
        });

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Menu.png"))); // NOI18N

        jLabel5.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(33, 33, 33));
        jLabel5.setText("Menu Utama");

        javax.swing.GroupLayout sbDashboardLayout = new javax.swing.GroupLayout(sbDashboard);
        sbDashboard.setLayout(sbDashboardLayout);
        sbDashboardLayout.setHorizontalGroup(
            sbDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sbDashboardLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
                .addContainerGap())
        );
        sbDashboardLayout.setVerticalGroup(
            sbDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sbDashboardLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sbDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 50, Short.MAX_VALUE))
                .addContainerGap())
        );

        sbSupplier.setBackground(new java.awt.Color(156, 84, 36));
        sbSupplier.setRoundBottomLeft(20);
        sbSupplier.setRoundBottomRight(20);
        sbSupplier.setRoundTopLeft(20);
        sbSupplier.setRoundTopRight(20);
        sbSupplier.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                sbSupplierMouseClicked(evt);
            }
        });

        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Supplier.png"))); // NOI18N

        jLabel7.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(33, 33, 33));
        jLabel7.setText("Data Supplier");
        jLabel7.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel7MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout sbSupplierLayout = new javax.swing.GroupLayout(sbSupplier);
        sbSupplier.setLayout(sbSupplierLayout);
        sbSupplierLayout.setHorizontalGroup(
            sbSupplierLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sbSupplierLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
                .addContainerGap())
        );
        sbSupplierLayout.setVerticalGroup(
            sbSupplierLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sbSupplierLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sbSupplierLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, 50, Short.MAX_VALUE))
                .addContainerGap())
        );

        sbCriteria.setBackground(new java.awt.Color(156, 84, 36));
        sbCriteria.setRoundBottomLeft(20);
        sbCriteria.setRoundBottomRight(20);
        sbCriteria.setRoundTopLeft(20);
        sbCriteria.setRoundTopRight(20);
        sbCriteria.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                sbCriteriaMouseClicked(evt);
            }
        });

        jLabel8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Criteria.png"))); // NOI18N

        jLabel9.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(33, 33, 33));
        jLabel9.setText("Data Kriteria");

        javax.swing.GroupLayout sbCriteriaLayout = new javax.swing.GroupLayout(sbCriteria);
        sbCriteria.setLayout(sbCriteriaLayout);
        sbCriteriaLayout.setHorizontalGroup(
            sbCriteriaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sbCriteriaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
                .addContainerGap())
        );
        sbCriteriaLayout.setVerticalGroup(
            sbCriteriaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sbCriteriaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sbCriteriaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, 50, Short.MAX_VALUE))
                .addContainerGap())
        );

        sbSubCriteria.setBackground(new java.awt.Color(156, 84, 36));
        sbSubCriteria.setRoundBottomLeft(20);
        sbSubCriteria.setRoundBottomRight(20);
        sbSubCriteria.setRoundTopLeft(20);
        sbSubCriteria.setRoundTopRight(20);
        sbSubCriteria.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                sbSubCriteriaMouseClicked(evt);
            }
        });

        jLabel19.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Criteria.png"))); // NOI18N

        jLabel20.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(33, 33, 33));
        jLabel20.setText("Data Sub Kriteria");

        javax.swing.GroupLayout sbSubCriteriaLayout = new javax.swing.GroupLayout(sbSubCriteria);
        sbSubCriteria.setLayout(sbSubCriteriaLayout);
        sbSubCriteriaLayout.setHorizontalGroup(
            sbSubCriteriaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sbSubCriteriaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel19)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel20, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
                .addContainerGap())
        );
        sbSubCriteriaLayout.setVerticalGroup(
            sbSubCriteriaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sbSubCriteriaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sbSubCriteriaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel20, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel19, javax.swing.GroupLayout.DEFAULT_SIZE, 50, Short.MAX_VALUE))
                .addContainerGap())
        );

        sbBobotSupplier.setBackground(new java.awt.Color(156, 84, 36));
        sbBobotSupplier.setRoundBottomLeft(20);
        sbBobotSupplier.setRoundBottomRight(20);
        sbBobotSupplier.setRoundTopLeft(20);
        sbBobotSupplier.setRoundTopRight(20);
        sbBobotSupplier.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                sbBobotSupplierMouseClicked(evt);
            }
        });

        jLabel21.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Nilai.png"))); // NOI18N

        jLabel22.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(33, 33, 33));
        jLabel22.setText("Bobot Supplier");

        javax.swing.GroupLayout sbBobotSupplierLayout = new javax.swing.GroupLayout(sbBobotSupplier);
        sbBobotSupplier.setLayout(sbBobotSupplierLayout);
        sbBobotSupplierLayout.setHorizontalGroup(
            sbBobotSupplierLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sbBobotSupplierLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel21)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel22, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
                .addContainerGap())
        );
        sbBobotSupplierLayout.setVerticalGroup(
            sbBobotSupplierLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sbBobotSupplierLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sbBobotSupplierLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel22, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel21, javax.swing.GroupLayout.DEFAULT_SIZE, 50, Short.MAX_VALUE))
                .addContainerGap())
        );

        sbCalculate.setBackground(new java.awt.Color(156, 84, 36));
        sbCalculate.setRoundBottomLeft(20);
        sbCalculate.setRoundBottomRight(20);
        sbCalculate.setRoundTopLeft(20);
        sbCalculate.setRoundTopRight(20);
        sbCalculate.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                sbCalculateMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                sbCalculateMouseEntered(evt);
            }
        });

        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Calculate.png"))); // NOI18N

        jLabel11.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(33, 33, 33));
        jLabel11.setText("Perhitungan");

        javax.swing.GroupLayout sbCalculateLayout = new javax.swing.GroupLayout(sbCalculate);
        sbCalculate.setLayout(sbCalculateLayout);
        sbCalculateLayout.setHorizontalGroup(
            sbCalculateLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sbCalculateLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
                .addContainerGap())
        );
        sbCalculateLayout.setVerticalGroup(
            sbCalculateLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sbCalculateLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sbCalculateLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, 50, Short.MAX_VALUE))
                .addContainerGap())
        );

        sbReport.setBackground(new java.awt.Color(156, 84, 36));
        sbReport.setRoundBottomLeft(20);
        sbReport.setRoundBottomRight(20);
        sbReport.setRoundTopLeft(20);
        sbReport.setRoundTopRight(20);
        sbReport.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                sbReportMouseClicked(evt);
            }
        });

        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Report.png"))); // NOI18N

        jLabel13.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(33, 33, 33));
        jLabel13.setText("Laporan");

        javax.swing.GroupLayout sbReportLayout = new javax.swing.GroupLayout(sbReport);
        sbReport.setLayout(sbReportLayout);
        sbReportLayout.setHorizontalGroup(
            sbReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sbReportLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
                .addContainerGap())
        );
        sbReportLayout.setVerticalGroup(
            sbReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sbReportLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sbReportLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, 50, Short.MAX_VALUE))
                .addContainerGap())
        );

        sbLogout.setBackground(new java.awt.Color(156, 84, 36));
        sbLogout.setRoundBottomLeft(20);
        sbLogout.setRoundBottomRight(20);
        sbLogout.setRoundTopLeft(20);
        sbLogout.setRoundTopRight(20);
        sbLogout.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                sbLogoutMouseClicked(evt);
            }
        });

        jLabel14.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Logout.png"))); // NOI18N

        jLabel15.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(33, 33, 33));
        jLabel15.setText("Keluar");

        javax.swing.GroupLayout sbLogoutLayout = new javax.swing.GroupLayout(sbLogout);
        sbLogout.setLayout(sbLogoutLayout);
        sbLogoutLayout.setHorizontalGroup(
            sbLogoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sbLogoutLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel15, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
                .addContainerGap())
        );
        sbLogoutLayout.setVerticalGroup(
            sbLogoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sbLogoutLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sbLogoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel15, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.DEFAULT_SIZE, 50, Short.MAX_VALUE))
                .addContainerGap())
        );

        logoApp.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        logoApp.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/logocoffeshop.png"))); // NOI18N
        logoApp.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        logoApp.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                logoAppMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout sideBarLayout = new javax.swing.GroupLayout(sideBar);
        sideBar.setLayout(sideBarLayout);
        sideBarLayout.setHorizontalGroup(
            sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sideBarLayout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(sbDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sbSupplier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sbCriteria, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sbCalculate, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sbReport, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sbLogout, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(logoApp, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sbSubCriteria, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sbBobotSupplier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(40, 40, 40))
        );
        sideBarLayout.setVerticalGroup(
            sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sideBarLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(logoApp, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(sbDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(sbSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(sbCriteria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(sbSubCriteria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(sbBobotSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(sbCalculate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(sbReport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(45, 45, 45)
                .addComponent(sbLogout, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        close.setIcon(new javax.swing.ImageIcon(getClass().getResource("/component/close.png"))); // NOI18N
        close.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        close.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                closeMouseClicked(evt);
            }
        });

        minimize.setIcon(new javax.swing.ImageIcon(getClass().getResource("/component/minimize.png"))); // NOI18N
        minimize.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        minimize.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                minimizeMouseClicked(evt);
            }
        });

        mainPanel.setBackground(new java.awt.Color(236, 177, 118));
        mainPanel.setRoundBottomRight(50);
        mainPanel.setLayout(new java.awt.CardLayout());

        dashBoard.setBackground(new java.awt.Color(236, 177, 118));
        dashBoard.setName("dashboard"); // NOI18N

        panel3.setBackground(new java.awt.Color(254, 216, 177));
        panel3.setRoundBottomLeft(50);
        panel3.setRoundBottomRight(50);
        panel3.setRoundTopLeft(50);
        panel3.setRoundTopRight(50);

        chartCurve.setBackground(new java.awt.Color(30, 30, 30));
        chartCurve.setForeground(new java.awt.Color(0, 0, 0));
        chartCurve.setFont(new java.awt.Font("Serif", 0, 14)); // NOI18N

        javax.swing.GroupLayout panel3Layout = new javax.swing.GroupLayout(panel3);
        panel3.setLayout(panel3Layout);
        panel3Layout.setHorizontalGroup(
            panel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel3Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(chartCurve, javax.swing.GroupLayout.DEFAULT_SIZE, 522, Short.MAX_VALUE)
                .addGap(10, 10, 10))
        );
        panel3Layout.setVerticalGroup(
            panel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel3Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(chartCurve, javax.swing.GroupLayout.PREFERRED_SIZE, 290, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10))
        );

        panel4.setBackground(new java.awt.Color(254, 216, 177));
        panel4.setRoundBottomLeft(50);
        panel4.setRoundBottomRight(50);
        panel4.setRoundTopLeft(50);
        panel4.setRoundTopRight(50);

        jLabel18.setFont(new java.awt.Font("Serif", 1, 18)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(0, 0, 0));
        jLabel18.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel18.setText("Data Supplier Terbaik");

        tabelSupplier.setFont(new java.awt.Font("Serif", 0, 14)); // NOI18N
        tabelSupplier.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Nama Supplier", "Nilai Akhir", "Peringkat"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tabelSupplier.setRowHeight(30);
        jScrollPane3.setViewportView(tabelSupplier);
        if (tabelSupplier.getColumnModel().getColumnCount() > 0) {
            tabelSupplier.getColumnModel().getColumn(0).setResizable(false);
            tabelSupplier.getColumnModel().getColumn(1).setMinWidth(100);
            tabelSupplier.getColumnModel().getColumn(1).setMaxWidth(100);
            tabelSupplier.getColumnModel().getColumn(2).setMinWidth(90);
            tabelSupplier.getColumnModel().getColumn(2).setMaxWidth(90);
        }

        javax.swing.GroupLayout panel4Layout = new javax.swing.GroupLayout(panel4);
        panel4.setLayout(panel4Layout);
        panel4Layout.setHorizontalGroup(
            panel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel4Layout.createSequentialGroup()
                .addGroup(panel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(panel4Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                    .addGroup(panel4Layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addComponent(jLabel18, javax.swing.GroupLayout.DEFAULT_SIZE, 358, Short.MAX_VALUE)))
                .addGap(15, 15, 15))
        );
        panel4Layout.setVerticalGroup(
            panel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel4Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addGap(15, 15, 15))
        );

        panel5.setBackground(new java.awt.Color(254, 216, 177));
        panel5.setRoundBottomLeft(50);
        panel5.setRoundBottomRight(50);
        panel5.setRoundTopLeft(50);
        panel5.setRoundTopRight(50);

        jLabel16.setFont(new java.awt.Font("Serif", 1, 20)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(0, 0, 0));
        jLabel16.setText("Detail Data Supplier Terbaik - Peringkat 1");

        javax.swing.GroupLayout Pie_ChartLayout = new javax.swing.GroupLayout(Pie_Chart);
        Pie_Chart.setLayout(Pie_ChartLayout);
        Pie_ChartLayout.setHorizontalGroup(
            Pie_ChartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        Pie_ChartLayout.setVerticalGroup(
            Pie_ChartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 313, Short.MAX_VALUE)
        );

        labelNamaSupplier.setFont(new java.awt.Font("Serif", 1, 18)); // NOI18N
        labelNamaSupplier.setForeground(new java.awt.Color(0, 0, 0));
        labelNamaSupplier.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelNamaSupplier.setText("Nama Supplier");

        labelHarga.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        labelHarga.setForeground(new java.awt.Color(0, 0, 0));
        labelHarga.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        labelHarga.setText("0.0");

        jLabel24.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(0, 0, 0));
        jLabel24.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel24.setText("Harga (C1)                      :");

        jLabel25.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(0, 0, 0));
        jLabel25.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel25.setText("Kualitas (C2)                   :");

        labelKualitas.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        labelKualitas.setForeground(new java.awt.Color(0, 0, 0));
        labelKualitas.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        labelKualitas.setText("0.0");

        jLabel27.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(0, 0, 0));
        jLabel27.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel27.setText("Ketepatan Waktu (C3)    :");

        labelKetepatanWaktu.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        labelKetepatanWaktu.setForeground(new java.awt.Color(0, 0, 0));
        labelKetepatanWaktu.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        labelKetepatanWaktu.setText("0.0");

        jLabel29.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(0, 0, 0));
        jLabel29.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel29.setText("Kapasitasi Produksi (C4) :");

        labelKapasitasProduksi.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        labelKapasitasProduksi.setForeground(new java.awt.Color(0, 0, 0));
        labelKapasitasProduksi.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        labelKapasitasProduksi.setText("0.0");

        labelReputasi.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        labelReputasi.setForeground(new java.awt.Color(0, 0, 0));
        labelReputasi.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        labelReputasi.setText("0.0");

        jLabel32.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(0, 0, 0));
        jLabel32.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel32.setText("Reputasi Supplier (C5)     :");

        jLabel33.setFont(new java.awt.Font("Serif", 0, 16)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(0, 0, 0));
        jLabel33.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel33.setText("Nilai Akhir                       :");

        labelNilaiAkhir.setFont(new java.awt.Font("Serif", 1, 16)); // NOI18N
        labelNilaiAkhir.setForeground(new java.awt.Color(0, 0, 0));
        labelNilaiAkhir.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        labelNilaiAkhir.setText("0.0");

        bgC1.setRoundBottomLeft(15);
        bgC1.setRoundBottomRight(15);
        bgC1.setRoundTopLeft(15);
        bgC1.setRoundTopRight(15);

        javax.swing.GroupLayout bgC1Layout = new javax.swing.GroupLayout(bgC1);
        bgC1.setLayout(bgC1Layout);
        bgC1Layout.setHorizontalGroup(
            bgC1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 30, Short.MAX_VALUE)
        );
        bgC1Layout.setVerticalGroup(
            bgC1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 30, Short.MAX_VALUE)
        );

        bgC2.setRoundBottomLeft(15);
        bgC2.setRoundBottomRight(15);
        bgC2.setRoundTopLeft(15);
        bgC2.setRoundTopRight(15);

        javax.swing.GroupLayout bgC2Layout = new javax.swing.GroupLayout(bgC2);
        bgC2.setLayout(bgC2Layout);
        bgC2Layout.setHorizontalGroup(
            bgC2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 30, Short.MAX_VALUE)
        );
        bgC2Layout.setVerticalGroup(
            bgC2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 30, Short.MAX_VALUE)
        );

        bgC3.setRoundBottomLeft(15);
        bgC3.setRoundBottomRight(15);
        bgC3.setRoundTopLeft(15);
        bgC3.setRoundTopRight(15);

        javax.swing.GroupLayout bgC3Layout = new javax.swing.GroupLayout(bgC3);
        bgC3.setLayout(bgC3Layout);
        bgC3Layout.setHorizontalGroup(
            bgC3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 30, Short.MAX_VALUE)
        );
        bgC3Layout.setVerticalGroup(
            bgC3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 30, Short.MAX_VALUE)
        );

        bgC4.setRoundBottomLeft(15);
        bgC4.setRoundBottomRight(15);
        bgC4.setRoundTopLeft(15);
        bgC4.setRoundTopRight(15);

        javax.swing.GroupLayout bgC4Layout = new javax.swing.GroupLayout(bgC4);
        bgC4.setLayout(bgC4Layout);
        bgC4Layout.setHorizontalGroup(
            bgC4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 30, Short.MAX_VALUE)
        );
        bgC4Layout.setVerticalGroup(
            bgC4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 30, Short.MAX_VALUE)
        );

        bgC5.setRoundBottomLeft(15);
        bgC5.setRoundBottomRight(15);
        bgC5.setRoundTopLeft(15);
        bgC5.setRoundTopRight(15);

        javax.swing.GroupLayout bgC5Layout = new javax.swing.GroupLayout(bgC5);
        bgC5.setLayout(bgC5Layout);
        bgC5Layout.setHorizontalGroup(
            bgC5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 30, Short.MAX_VALUE)
        );
        bgC5Layout.setVerticalGroup(
            bgC5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 30, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout panel5Layout = new javax.swing.GroupLayout(panel5);
        panel5.setLayout(panel5Layout);
        panel5Layout.setHorizontalGroup(
            panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel5Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(Pie_Chart, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel16, javax.swing.GroupLayout.DEFAULT_SIZE, 500, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panel5Layout.createSequentialGroup()
                        .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(bgC1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(bgC2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(bgC3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(bgC4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(bgC5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(panel5Layout.createSequentialGroup()
                                .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(jLabel29, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel27, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel25, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel24))
                                .addGap(38, 38, 38)
                                .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(labelHarga, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(labelKualitas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(labelKetepatanWaktu, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(labelKapasitasProduksi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                            .addGroup(panel5Layout.createSequentialGroup()
                                .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel33, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel32))
                                .addGap(38, 38, 38)
                                .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(labelReputasi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(labelNilaiAkhir, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(48, 48, 48))
                    .addGroup(panel5Layout.createSequentialGroup()
                        .addComponent(labelNamaSupplier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())))
        );
        panel5Layout.setVerticalGroup(
            panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel5Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jLabel16)
                .addGap(18, 18, 18)
                .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(Pie_Chart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panel5Layout.createSequentialGroup()
                        .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(panel5Layout.createSequentialGroup()
                                .addComponent(labelNamaSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(labelHarga, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(bgC1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(labelKualitas, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(bgC2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(labelKetepatanWaktu, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel27, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(bgC3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(labelKapasitasProduksi, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel29, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(bgC4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(labelReputasi, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel32, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(bgC5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(panel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(labelNilaiAkhir, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel33, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(15, 15, 15))
        );

        javax.swing.GroupLayout dashBoardLayout = new javax.swing.GroupLayout(dashBoard);
        dashBoard.setLayout(dashBoardLayout);
        dashBoardLayout.setHorizontalGroup(
            dashBoardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashBoardLayout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(dashBoardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(dashBoardLayout.createSequentialGroup()
                        .addComponent(panel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(panel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(40, 40, 40))
        );
        dashBoardLayout.setVerticalGroup(
            dashBoardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(dashBoardLayout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(dashBoardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(panel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(panel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(40, 40, 40))
        );

        mainPanel.add(dashBoard, "card2");

        jLabel2.setFont(new java.awt.Font("Berlin Sans FB Demi", 0, 27)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(33, 33, 33));
        jLabel2.setText("Aplikasi Pemilihan Supplier Coffe Shop Seetitik Menggunakan Metode SAW ");

        javax.swing.GroupLayout panel1Layout = new javax.swing.GroupLayout(panel1);
        panel1.setLayout(panel1Layout);
        panel1Layout.setHorizontalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel1Layout.createSequentialGroup()
                .addComponent(sideBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(panel1Layout.createSequentialGroup()
                        .addGap(41, 41, 41)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 15, Short.MAX_VALUE)
                        .addComponent(minimize)
                        .addGap(0, 0, 0)
                        .addComponent(close)
                        .addGap(14, 14, 14))))
        );
        panel1Layout.setVerticalGroup(
            panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(sideBar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(panel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(panel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(minimize)
                    .addComponent(close)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, 0)
                .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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

    private void closeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_closeMouseClicked
        System.exit(0);
    }//GEN-LAST:event_closeMouseClicked

    private void minimizeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_minimizeMouseClicked
        setExtendedState(JFrame.ICONIFIED);
    }//GEN-LAST:event_minimizeMouseClicked

    private void sbDashboardMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sbDashboardMouseClicked
        refreshData();
        updateButtonBackground(sbDashboard);
        chartCurve.start();
        Pie_Chart.restartAnimation();
        CardLayout cl = (CardLayout) mainPanel.getLayout();
        mainPanel.add(dashBoard, "dashboard");
        cl.show(mainPanel, "dashboard");
    }//GEN-LAST:event_sbDashboardMouseClicked

    private void sbSupplierMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sbSupplierMouseClicked
        updateButtonBackground(sbSupplier);
        CardLayout cl = (CardLayout) mainPanel.getLayout();
        mainPanel.add(new DataSupplier(), "supplier");
        cl.show(mainPanel, "supplier");
    }//GEN-LAST:event_sbSupplierMouseClicked

    private void sbCriteriaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sbCriteriaMouseClicked
        updateButtonBackground(sbCriteria);
        CardLayout cl = (CardLayout) mainPanel.getLayout();
        mainPanel.add(new DataKriteria(), "kriteria");
        cl.show(mainPanel, "kriteria");
    }//GEN-LAST:event_sbCriteriaMouseClicked

    private void sbCalculateMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sbCalculateMouseEntered

    }//GEN-LAST:event_sbCalculateMouseEntered

    private void sbReportMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sbReportMouseClicked
        updateButtonBackground(sbReport);
        CardLayout cl = (CardLayout) mainPanel.getLayout();
        mainPanel.add(new Laporan(), "laporan");
        cl.show(mainPanel, "laporan");
    }//GEN-LAST:event_sbReportMouseClicked

    private void sbLogoutMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sbLogoutMouseClicked
        updateButtonBackground(sbLogout);
        int option = JOptionPane.showConfirmDialog(this, "Are you sure you want to quit?", "Logout", JOptionPane.YES_NO_OPTION);
        if (option == 0) {
            new LoginPage().setVisible(true);
            dispose();
        }
    }//GEN-LAST:event_sbLogoutMouseClicked

    private void sbCalculateMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sbCalculateMouseClicked
        updateButtonBackground(sbCalculate);
        CardLayout cl = (CardLayout) mainPanel.getLayout();
        mainPanel.add(new Perhitungan(), "perhitungan");
        cl.show(mainPanel, "perhitungan");
    }//GEN-LAST:event_sbCalculateMouseClicked

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        testChartCurve();
    }//GEN-LAST:event_formWindowOpened

    private void jLabel7MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel7MouseClicked
        updateButtonBackground(sbSupplier);
        CardLayout cl = (CardLayout) mainPanel.getLayout();
        mainPanel.add(new DataSupplier(), "supplier");
        cl.show(mainPanel, "supplier");
    }//GEN-LAST:event_jLabel7MouseClicked

    private void sbSubCriteriaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sbSubCriteriaMouseClicked
        updateButtonBackground(sbSubCriteria);
        CardLayout cl = (CardLayout) mainPanel.getLayout();
        mainPanel.add(new DataSubKriteria(), "subKriteria");
        cl.show(mainPanel, "subKriteria");
    }//GEN-LAST:event_sbSubCriteriaMouseClicked

    private void formMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_formMousePressed
        xx = evt.getX();
        xy = evt.getY();
    }//GEN-LAST:event_formMousePressed

    private void formMouseDragged(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_formMouseDragged
        int X = evt.getXOnScreen();
        int Y = evt.getYOnScreen();
        this.setLocation(X - xx, Y - xy);
    }//GEN-LAST:event_formMouseDragged

    private void sbBobotSupplierMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_sbBobotSupplierMouseClicked
        updateButtonBackground(sbBobotSupplier);
        CardLayout cl = (CardLayout) mainPanel.getLayout();
        mainPanel.add(new BobotSupplier(), "bobotSupplier");
        cl.show(mainPanel, "bobotSupplier");
    }//GEN-LAST:event_sbBobotSupplierMouseClicked

    private void logoAppMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_logoAppMouseClicked
        updateButtonBackground(sbDashboard);
        chartCurve.start();
        Pie_Chart.restartAnimation();
        CardLayout cl = (CardLayout) mainPanel.getLayout();
        mainPanel.add(dashBoard, "dashboard");
        cl.show(mainPanel, "dashboard");
    }//GEN-LAST:event_logoAppMouseClicked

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
            java.util.logging.Logger.getLogger(Dashboard.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);

        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Dashboard.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);

        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Dashboard.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);

        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Dashboard.class
                    .getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Dashboard().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private component.PIE_CHART Pie_Chart;
    private component.Panel bgC1;
    private component.Panel bgC2;
    private component.Panel bgC3;
    private component.Panel bgC4;
    private component.Panel bgC5;
    private yan.chart.CurveLineChart chartCurve;
    private javax.swing.JLabel close;
    private component.Panel dashBoard;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel labelHarga;
    private javax.swing.JLabel labelKapasitasProduksi;
    private javax.swing.JLabel labelKetepatanWaktu;
    private javax.swing.JLabel labelKualitas;
    private javax.swing.JLabel labelNamaSupplier;
    private javax.swing.JLabel labelNilaiAkhir;
    private javax.swing.JLabel labelReputasi;
    private javax.swing.JLabel logoApp;
    private component.Panel mainPanel;
    private javax.swing.JLabel minimize;
    private component.Panel panel1;
    private component.Panel panel3;
    private component.Panel panel4;
    private component.Panel panel5;
    private component.Panel sbBobotSupplier;
    private component.Panel sbCalculate;
    private component.Panel sbCriteria;
    private component.Panel sbDashboard;
    private component.Panel sbLogout;
    private component.Panel sbReport;
    private component.Panel sbSubCriteria;
    private component.Panel sbSupplier;
    private component.Panel sideBar;
    private javax.swing.JTable tabelSupplier;
    // End of variables declaration//GEN-END:variables
}
