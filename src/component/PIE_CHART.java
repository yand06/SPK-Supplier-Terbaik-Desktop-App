package component;

import config.connection;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import java.awt.geom.Ellipse2D;
import java.awt.AlphaComposite;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class PIE_CHART extends JPanel {

    private final Connection con = new connection().connect();
    private volatile int sudutSaatIni = 0;
    private volatile int segmenSaatIni = 0;
    private final int[] besarSudutChart = {95, 76, 76, 95, 18};
    private final int stepAnimasi = 3;
    public final Color[] warnaChart = {
        new Color(125, 186, 143),
        new Color(255, 174, 104),
        new Color(255, 182, 193),
        new Color(255, 227, 127),
        new Color(169, 169, 169)
    };
//    private final String[] keterangan = {
//        "C1 (1.00)", "C2 (0.80)", "C3 (0.80)", "C4 (1.00)", "C5 (0.20)"
//    };

    public String[] keterangan = new String[5];
    private Timer animationTimer;
    private boolean animationStarted = false;
    private int currentTargetAngle = 0;

    public PIE_CHART() {
        setOpaque(false);
        setupAnimationTimer();
        getDataFromDatabase();

        // Auto-start animation setelah komponen siap
        SwingUtilities.invokeLater(() -> {
            if (!animationStarted) {
                startAnimation();
            }
        });
    }

    private void setupAnimationTimer() {
        animationTimer = new Timer(10, e -> {
            if (segmenSaatIni < besarSudutChart.length) {
                currentTargetAngle = getSudutAwal(segmenSaatIni) + besarSudutChart[segmenSaatIni];

                if (sudutSaatIni < currentTargetAngle) {
                    sudutSaatIni += stepAnimasi;
                    if (sudutSaatIni > currentTargetAngle) {
                        sudutSaatIni = currentTargetAngle;
                    }
                } else {
                    segmenSaatIni++;
                    if (segmenSaatIni >= besarSudutChart.length) {
                        animationTimer.stop();
                    }
                }
                repaint();
            } else {
                animationTimer.stop();
            }
        });
    }

    public void startAnimation() {
        if (!animationStarted) {
            animationStarted = true;
            sudutSaatIni = 0;
            segmenSaatIni = 0;
            animationTimer.start();
        }
    }

    public void resetAnimation() {
        animationTimer.stop();
        animationStarted = false;
        sudutSaatIni = 0;
        segmenSaatIni = 0;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int width = getWidth();
        int height = getHeight();

        if (width <= 100 || height <= 100) {
            return;
        }

        int pieDiameter = Math.min(width, height) - 15;
        int pieX = (width - pieDiameter) / 2;
        int pieY = (height - pieDiameter) / 2;

        // Gambar shadow
        drawOuterShadow(g, pieX, pieY, pieDiameter, pieDiameter, 8, new Color(0, 0, 0, 30));

        // Gambar pie chart segments
        drawPieSegments(g, pieX, pieY, pieDiameter);

        // Gambar center circle
        drawCenterCircle(g, pieX, pieY, pieDiameter);
    }

    private void drawPieSegments(Graphics2D g, int pieX, int pieY, int pieDiameter) {
        int startAngle = 0;

        for (int i = 0; i < warnaChart.length && i <= segmenSaatIni; i++) {
            g.setColor(warnaChart[i]);

            int arcAngle;
            if (i == segmenSaatIni) {
                arcAngle = Math.max(0, sudutSaatIni - startAngle);
            } else {
                arcAngle = besarSudutChart[i];
            }

            if (arcAngle > 0) {
                g.fillArc(pieX, pieY, pieDiameter, pieDiameter, startAngle, arcAngle);

                // Gambar outline tipis
                g.setColor(Color.WHITE);
                g.drawArc(pieX, pieY, pieDiameter, pieDiameter, startAngle, arcAngle);

                // Gambar keterangan di dalam segmen
                drawKeteranganInSegment(g, pieX, pieY, pieDiameter, -startAngle, -arcAngle, i);
            }

            startAngle += besarSudutChart[i];
        }
    }

    private void drawKeteranganInSegment(Graphics2D g, int pieX, int pieY, int pieDiameter, int startAngle, int arcAngle, int index) {
        // Hitung posisi tengah segmen
        int midAngle = startAngle + arcAngle / 2;
        double angle = Math.toRadians(midAngle);
        int radius = pieDiameter / 2; // Posisi keterangan di dalam segmen

        // Tentukan posisi untuk keterangan
        int labelX = (int) (pieX + pieDiameter / 2 + Math.cos(angle) * radius);
        int labelY = (int) (pieY + pieDiameter / 2 + Math.sin(angle) * radius);

        // Gambar teks keterangan di tengah segmen
        g.setColor(Color.BLACK);
        g.setFont(new Font("Serif", Font.PLAIN, 20));
        g.drawString(keterangan[index], labelX - g.getFontMetrics().stringWidth(keterangan[index]) / 2, labelY);
    }

    private void drawCenterCircle(Graphics2D g, int pieX, int pieY, int pieDiameter) {
        int centerSize = pieDiameter / 2;
        int centerX = pieX + (pieDiameter - centerSize) / 2;
        int centerY = pieY + (pieDiameter - centerSize) / 2;

        // Shadow untuk center circle
        g.setColor(new Color(0, 0, 0, 100));
        g.fillOval(centerX + 2, centerY + 2, centerSize, centerSize);

        // Center circle
        g.setColor(new Color(254, 216, 177));
        g.fillOval(centerX, centerY, centerSize, centerSize);

        // Border
        g.setColor(new Color(200, 200, 200));
        g.drawOval(centerX, centerY, centerSize, centerSize);
    }

    private void drawOuterShadow(Graphics2D g, int x, int y, int width, int height, int shadowSize, Color shadowColor) {
        for (int i = 0; i < shadowSize; i++) {
            float alpha = (1.0f - (float) i / (float) shadowSize) * 0.4f;
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g.setColor(shadowColor);
            g.fill(new Ellipse2D.Double(x - i, y - i, width + 2 * i, height + 2 * i));
        }
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
    }

    private int getSudutAwal(int segmen) {
        int sudutAwal = 0;
        for (int i = 0; i < segmen && i < besarSudutChart.length; i++) {
            sudutAwal += besarSudutChart[i];
        }
        return sudutAwal;
    }

    // Method untuk memulai ulang animasi dari luar
    public void restartAnimation() {
        resetAnimation();
        SwingUtilities.invokeLater(() -> startAnimation());
    }

    private void getDataFromDatabase() {
        try {
            String query = "SELECT "
                    + "    b.c1, "
                    + "    b.c2, "
                    + "    b.c3, "
                    + "    b.c4, "
                    + "    b.c5, "
                    + "    h.nilai_akhir "
                    + "FROM "
                    + "    bobot_supplier b "
                    + "JOIN "
                    + "    hasil_saw_supplier h "
                    + "ON "
                    + "    b.supplier_id = h.supplier_id "
                    + "ORDER BY "
                    + "    h.nilai_akhir DESC "
                    + "LIMIT 1;";  // Limit to only the highest nilai_akhir

            PreparedStatement stmt = con.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // Format nilai C1-C5 with 2 decimal places
                keterangan[0] = "C1 (" + String.format("%.2f", rs.getDouble("c1")) + ")";
                keterangan[1] = "C2 (" + String.format("%.2f", rs.getDouble("c2")) + ")";
                keterangan[2] = "C3 (" + String.format("%.2f", rs.getDouble("c3")) + ")";
                keterangan[3] = "C4 (" + String.format("%.2f", rs.getDouble("c4")) + ")";
                keterangan[4] = "C5 (" + String.format("%.2f", rs.getDouble("c5")) + ")";
            }

            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
