

import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.*;

public class BarGraphPanel extends JPanel {
    private final String title;
    private final Map<String, Double> data;
    private final boolean showValues;
    private final List<Rectangle> barBounds = new ArrayList<>();
    private final List<String> barTooltips = new ArrayList<>();
    
    private final Color[] colors = {
        new Color(76, 175, 80),    
        new Color(33, 150, 243),   
        new Color(156, 39, 176),   
        new Color(255, 152, 0),    
        new Color(233, 30, 99),    
        new Color(0, 188, 212)     
    };

    public BarGraphPanel(String title, Map<String, Double> data, boolean showValues) {
        this.title = title;
        this.data = data;
        this.showValues = showValues;
        setPreferredSize(new Dimension(400, 300));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        ToolTipManager.sharedInstance().registerComponent(this);
    }
    
    @Override
    public String getToolTipText(MouseEvent event) {
        Point p = event.getPoint();
        for (int i = 0; i < barBounds.size(); i++) {
            if (barBounds.get(i).contains(p)) {
                return barTooltips.get(i);
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int padding = 50;
        int graphWidth = getWidth() - 2 * padding;
        int graphHeight = getHeight() - 2 * padding;
        
        barBounds.clear();
        barTooltips.clear();
        
        
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
        int titleWidth = g2d.getFontMetrics().stringWidth(title);
        g2d.drawString(title, (getWidth() - titleWidth) / 2, 20);
        
        
        g2d.setColor(new Color(200, 200, 200));
        for (int j = 0; j <= 10; j++) {
            int y = getHeight() - padding - (j * graphHeight / 10);
            g2d.drawLine(padding, y, padding + graphWidth, y);
        }
        
        
        g2d.setColor(new Color(100, 100, 100));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(padding, getHeight() - padding, padding, padding); 
        g2d.drawLine(padding, getHeight() - padding, 
                    padding + graphWidth, getHeight() - padding); 
        
        
        double maxValue = data.values().stream().max(Double::compare).orElse(1.0);
        
        
        int barWidth = (graphWidth - 20) / (data.size() * 2);
        int x = padding + 10;
        int i = 0;
        
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            int barHeight = (int)((entry.getValue() / maxValue) * graphHeight);
            int barY = getHeight() - padding - barHeight;
            
            g2d.setColor(colors[i % colors.length]);
            g2d.fillRect(x, barY, barWidth, barHeight);
            
            barBounds.add(new Rectangle(x, barY, barWidth, barHeight));
            barTooltips.add("<html><b>" + entry.getKey() + "</b><br>" + String.format("%.2f", entry.getValue()) + "</html>");
            
            
            g2d.setColor(new Color(0, 0, 0, 50));
            g2d.drawRect(x, barY, barWidth, barHeight);
            
            
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            int labelWidth = g2d.getFontMetrics().stringWidth(entry.getKey());
            g2d.drawString(entry.getKey(), x + (barWidth - labelWidth)/2, getHeight() - padding + 20);
            
            
            if (showValues) {
                String valueStr = String.format("%.2f", entry.getValue());
                int valueWidth = g2d.getFontMetrics().stringWidth(valueStr);
                g2d.drawString(valueStr, x + (barWidth - valueWidth)/2, barY - 5);
            }
            
            x += barWidth * 2;
            i++;
        }
        
        
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        for (int j = 0; j <= 10; j++) {
            int y = getHeight() - padding - (j * graphHeight / 10);
            g2d.drawString(String.format("%.1f", maxValue * j / 10), 5, y + 5);
        }
    }
}