
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.geom.Ellipse2D;
import java.awt.AlphaComposite;

public class TugasKomputerGrafik_793 extends JPanel implements Runnable {

    private int sudutSaatIni = 0;
    private int segmenSaatIni = 0;
    private final int[] besarSudutChart
            = {
                70, 60, 50, 35, 30, 25, 20, 15, 10, 10, 5, 5, 25
            };
    private final int stepAnimasi = 1;
    private final Color[] warnaChart
            = {
                new Color(207, 204, 84), new Color(46, 91, 178), new Color(85, 96, 224),
                new Color(72, 118, 166), new Color(40, 72, 159), new Color(83, 137, 149),
                new Color(162, 104, 64), new Color(80, 33, 83), new Color(160, 139, 139),
                new Color(189, 189, 189), new Color(205, 79, 67), new Color(57, 57, 59),
                new Color(220, 221, 244)
            };
    private final String[] keterangan
            = {
                "JavaScript (18.8%)", "Python (16.1%)", "Java (10.7%)", "Go (8.9%)", "C++ (7.6%)",
                "TypeScript (7.3%)", "Ruby (6.5%)", "PHP (5.2%)", "C# (4%)", "C (3%)",
                "Scala (2%)", "Shell (2%)", "Other (8.0%)"
            };
    private final Image[] logos;
    private final int[][] logoPositions
            = {
                {
                    500, 200
                },
                {
                    290, 120
                },
                {
                    135, 235
                },
                {
                    125, 395
                },
                {
                    190, 490
                },
                {
                    285, 540
                },
                {
                    370, 540
                },
                {
                    430, 520
                },
                {
                    0, 0
                },
                {
                    0, 0
                },
                {
                    0, 0
                },
                {
                    0, 0
                },
                {
                    0, 0
                }
            };

    /**
     * Konstruktor kelas TugasKomputerGrafik_793. Inisialisasi array gambar logo
     * untuk setiap bahasa pemrograman. Memuat gambar dari file dan menyimpannya
     * dalam array logos.
     */
    public TugasKomputerGrafik_793() {
        logos = new Image[]{
            new ImageIcon("src/image/JS.png").getImage(),
            new ImageIcon("src/image/Python.png").getImage(),
            new ImageIcon("src/image/Java.png").getImage(),
            new ImageIcon("src/image/GO.png").getImage(),
            new ImageIcon("src/image/C.png").getImage(),
            new ImageIcon("src/image/TypeScript.png").getImage(),
            new ImageIcon("src/image/Ruby.png").getImage(),
            new ImageIcon("src/image/PHP.png").getImage(),
            new ImageIcon("null").getImage(),
            new ImageIcon("null").getImage(),
            new ImageIcon("null").getImage(),
            new ImageIcon("null").getImage(),
            new ImageIcon("null").getImage()
        };
    }

    /**
     * Metode untuk menggambar komponen grafis. Menggambar diagram pie, logo,
     * bayangan, dan keterangan. Menggunakan animasi untuk menggambar segmen
     * diagram secara bertahap.
     *
     * @param graphics objek Graphics untuk menggambar
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        setBackground(new Color(243, 243, 243));

        int sudutMulai = 0;
        for (int i = 0; i <= segmenSaatIni; i++) {
            g.setColor(warnaChart[i]);

            int gambarBesarSudut;
            if (i == segmenSaatIni) {
                gambarBesarSudut = sudutSaatIni - sudutMulai;
            } else {
                gambarBesarSudut = besarSudutChart[i];
            }

            g.fillArc(100, 100, 500, 500, sudutMulai, gambarBesarSudut);

            if (i < segmenSaatIni || (i == segmenSaatIni && sudutSaatIni - sudutMulai == besarSudutChart[i])) {
                g.drawImage(logos[i], logoPositions[i][0], logoPositions[i][1], 40, 40, this);
            }

            sudutMulai += besarSudutChart[i];
        }
        drawOuterShadow(g, 175, 175, 350, 350, 10, new Color(0, 0, 0, 50));
        g.setColor(new Color(243, 243, 243));
        g.fillOval(175, 175, 350, 350);
        g.setFont(new Font("Stencil", Font.BOLD, 30));
        g.setColor(new Color(60, 60, 60));
        g.drawString("Keterangan :", 680, 80);
        g.setFont(new Font("Lucida Calligraphy", Font.PLAIN, 18));
        int keteranganY = 110;
        for (int i = 0; i < warnaChart.length; i++) {
            g.setColor(warnaChart[i]);
            g.fillRect(680, keteranganY, 20, 20);
            g.setColor(new Color(60, 60, 60));
            g.drawString(keterangan[i], 730, keteranganY + 17);
            keteranganY += 40;
        }
        g.setFont(new Font("Edwardian Script ITC", Font.BOLD, 28));
        g.setColor(new Color(60, 60, 60));
        g.drawString("By Supriyandi La Awe", 30, 660);
    }

    /**
     * Metode run untuk menjalankan animasi. Mengatur sudut dan segmen saat ini
     * secara bertahap. Menggunakan Thread.sleep untuk mengontrol kecepatan
     * animasi.
     */
    @Override
    public void run() {
        try {
            while (segmenSaatIni < besarSudutChart.length) {
                while (sudutSaatIni < getSudutAwal(segmenSaatIni) + besarSudutChart[segmenSaatIni]) {
                    sudutSaatIni += stepAnimasi;
                    repaint();
                    Thread.sleep(5);
                }
                segmenSaatIni++;
                Thread.sleep(50);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Metode untuk mendapatkan sudut awal suatu segmen. Menghitung jumlah sudut
     * dari segmen-segmen sebelumnya.
     *
     * @param segmen indeks segmen yang ingin dihitung sudut awalnya
     * @return sudut awal segmen dalam derajat
     */
    private int getSudutAwal(int segmen) {
        int sudutAwal = 0;
        for (int i = 0; i < segmen; i++) {
            sudutAwal += besarSudutChart[i];
        }
        return sudutAwal;
    }

    /**
     * Metode untuk menggambar bayangan luar. Menciptakan efek bayangan di
     * sekitar lingkaran pusat. Menggunakan alpha compositing untuk efek gradasi
     * bayangan.
     *
     * @param g objek Graphics2D untuk menggambar
     * @param x koordinat x lingkaran
     * @param y koordinat y lingkaran
     * @param width lebar lingkaran
     * @param height tinggi lingkaran
     * @param shadowSize ukuran bayangan
     * @param shadowColor warna bayangan
     */
    private void drawOuterShadow(Graphics2D g, int x, int y, int width, int height, int shadowSize, Color shadowColor) {
        g.setColor(shadowColor);
        for (int i = 0; i < shadowSize; i++) {
            float alpha = (1.0f - (float) i / (float) shadowSize) * 0.5f;
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g.fill(new Ellipse2D.Double(x - i, y - i, width + 2 * i, height + 2 * i));
        }
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
    }

    /**
     * Metode utama untuk menjalankan program. Membuat frame, menambahkan panel
     * chart, dan memulai animasi. Mengatur properti frame seperti ukuran dan
     * posisi.
     *
     * @param args argumen baris perintah (tidak digunakan)
     */
//    public static void main(String[] args) {
//        JFrame frame = new JFrame();
//        TugasKomputerGrafik_793 panelChart = new TugasKomputerGrafik_793();
//        frame.setTitle("Bahasa Pemrograman Terpopuler Pada Juni 2020");
//        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//        frame.setSize(1000, 730);
//        frame.add(panelChart);
//        frame.setVisible(true);
//        frame.setLocationRelativeTo(null);
//        Thread animasi = new Thread(panelChart);
//        animasi.start();
//    }
}
