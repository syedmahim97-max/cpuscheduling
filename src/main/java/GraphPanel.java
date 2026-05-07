

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Map;
import javax.swing.JPanel;

public class GraphPanel extends JPanel {
    protected String title;
    protected Map<String, Double> data;
    protected Color[] colors = {
        new Color(65, 105, 225),   
        new Color(220, 20, 60),    
        new Color(34, 139, 34),    
        new Color(255, 140, 0),    
        new Color(138, 43, 226),   
        new Color(255, 215, 0)     
    };
    
    public GraphPanel(String title, Map<String, Double> data) {
        this.title = title;
        this.data = data;
        setPreferredSize(new Dimension(600, 400));
        setBackground(Color.WHITE);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
    }
    
    protected void drawTitle(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        int titleWidth = g2d.getFontMetrics().stringWidth(title);
        g2d.drawString(title, (getWidth() - titleWidth) / 2, 20);
    }
    
    protected void drawAxes(Graphics g, int padding, int graphWidth, int graphHeight) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setColor(Color.BLACK);
        g2d.drawLine(padding, getHeight() - padding, padding, padding); 
        g2d.drawLine(padding, getHeight() - padding, 
                    padding + graphWidth, getHeight() - padding); 
    }
}