package component;

import java.awt.Color;
import java.awt.Graphics;
import javax.swing.JLabel;

/**
 * JLabel dengan garis bawah otomatis.
 *
 * @author YAND
 */
public class UnderlineLabel extends JLabel {

    private Color underlineColor = Color.BLACK;

    public UnderlineLabel() {
        super();
        setOpaque(false);
    }

    public UnderlineLabel(String text) {
        super(text);
        setOpaque(false);
    }

    public void setUnderlineColor(Color color) {
        this.underlineColor = color;
        repaint();
    }

    public Color getUnderlineColor() {
        return underlineColor;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int y = getHeight() - 2;
        g.setColor(underlineColor);
        g.drawLine(0, y, getWidth(), y);
    }
}
