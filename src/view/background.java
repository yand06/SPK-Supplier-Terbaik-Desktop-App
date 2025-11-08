package view;

import java.awt.*;
import javax.swing.*;

public class background extends JPanel {

    private Image image;

//  Konstruktor
    public background() {
        image = new ImageIcon(getClass().getResource("/picture/bg.png")).getImage();
    }

    @Override
    protected void paintComponent(Graphics graphcs) {
        super.paintComponent(graphcs);

        Graphics2D gd = (Graphics2D) graphcs.create();
        gd.drawImage(image, 0, 0, getWidth(), getHeight(), null);
        gd.dispose();
    }
}
