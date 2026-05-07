

import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class TimelinePanel extends JPanel {
    private final List<GanttEntry> entries;
    private final List<Rectangle> entryBounds = new ArrayList<>();
    private final List<String> entryTooltips = new ArrayList<>();
    
    public TimelinePanel(List<GanttEntry> entries) {
        this.entries = entries;
        setPreferredSize(new Dimension(entries.size() * 100, 100));
        ToolTipManager.sharedInstance().registerComponent(this);
    }
    
    @Override
    public String getToolTipText(MouseEvent event) {
        Point p = event.getPoint();
        for (int i = 0; i < entryBounds.size(); i++) {
            if (entryBounds.get(i).contains(p)) {
                return entryTooltips.get(i);
            }
        }
        return null;
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int y = 30;
        int x = 20;
        
        entryBounds.clear();
        entryTooltips.clear();
        
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2d.drawString("Time", 5, y + 20);
        
        for (GanttEntry entry : entries) {
            int duration = entry.getEndTime() - entry.getStartTime();
            int width = 50 + duration * 10;
            
            
            g2d.setColor(getProcessColor(entry.getPid()));
            g2d.fillRect(x, y, width, 40);
            
            entryBounds.add(new Rectangle(x, y, width, 40));
            entryTooltips.add("<html><b>Process " + entry.getPid() + "</b><br>Start: " + 
                              entry.getStartTime() + "<br>End: " + entry.getEndTime() + 
                              "<br>Duration: " + duration + "</html>");
            
            g2d.setColor(new Color(0, 0, 0, 50));
            g2d.drawRect(x, y, width, 40);
            
            
            g2d.setColor(Color.BLACK);
            g2d.drawString("P" + entry.getPid(), x + width/2 - 10, y + 25);
            
            
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2d.drawString(String.valueOf(entry.getStartTime()), x, y + 60);
            g2d.drawString(String.valueOf(entry.getEndTime()), x + width - 10, y + 60);
            
            x += width + 10;
        }
    }
    
    private Color getProcessColor(int pid) {
        Color[] colors = {
            new Color(165, 214, 167),  
            new Color(144, 202, 249),  
            new Color(206, 147, 216),  
            new Color(255, 204, 128),  
            new Color(244, 143, 177)   
        };
        return colors[pid % colors.length];
    }
}