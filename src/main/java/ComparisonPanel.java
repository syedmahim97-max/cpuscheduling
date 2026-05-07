

import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;




public class ComparisonPanel extends JPanel {
    private final JTabbedPane comparisonTabs;
    
    public ComparisonPanel() {
        setLayout(new BorderLayout());
        comparisonTabs = new JTabbedPane();
        add(comparisonTabs, BorderLayout.CENTER);
    }
    
    public void displayFullComparison(List<ScheduleResult> results, List<String> names, List<Process> processes) {
        comparisonTabs.removeAll();
        
        
        comparisonTabs.addTab("Metrics Comparison", createMetricsTable(results, names));
        
       
        comparisonTabs.addTab("Gantt Charts", createGanttCharts(results, names));
        
        
        comparisonTabs.addTab("Performance Graphs", createPerformanceGraphs(results, names));
        
       
        comparisonTabs.addTab("CPU Utilization", createUtilizationPanel(results, names, processes));
    }
    
    private JComponent createMetricsTable(List<ScheduleResult> results, List<String> names) {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"Metric", "Algorithm", "Value"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        
        for (int i = 0; i < results.size(); i++) {
            ScheduleResult result = results.get(i);
            model.addRow(new Object[]{"Avg Turnaround Time", names.get(i), String.format("%.2f", result.getAvgTurnaroundTime())});
            model.addRow(new Object[]{"Avg Waiting Time", names.get(i), String.format("%.2f", result.getAvgWaitingTime())});
            model.addRow(new Object[]{"Avg Response Time", names.get(i), String.format("%.2f", result.getAvgResponseTime())});
            model.addRow(new Object[]{"Throughput", names.get(i), String.format("%.2f", result.getThroughput())});
            model.addRow(new Object[]{"CPU Utilization", names.get(i), String.format("%.2f%%", result.getCpuUtilization() * 100)});
        }
        
        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        return panel;
    }
    
    private JComponent createGanttCharts(List<ScheduleResult> results, List<String> names) {
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        
        for (int i = 0; i < results.size(); i++) {
            JPanel algPanel = new JPanel(new BorderLayout());
            algPanel.setBorder(BorderFactory.createTitledBorder(names.get(i)));
            algPanel.add(new JScrollPane(new TimelinePanel(results.get(i).getGanttChart())), BorderLayout.CENTER);
            panel.add(algPanel);
        }
        
        return new JScrollPane(panel);
    }
    
    private JComponent createPerformanceGraphs(List<ScheduleResult> results, List<String> names) {
        JPanel panel = new JPanel(new GridLayout(2, 2));
        
        Map<String, Double> tatData = new LinkedHashMap<>();
        Map<String, Double> wtData = new LinkedHashMap<>();
        Map<String, Double> rtData = new LinkedHashMap<>();
        Map<String, Double> utilData = new LinkedHashMap<>();
        
        for (int i = 0; i < results.size(); i++) {
            tatData.put(names.get(i), results.get(i).getAvgTurnaroundTime());
            wtData.put(names.get(i), results.get(i).getAvgWaitingTime());
            rtData.put(names.get(i), results.get(i).getAvgResponseTime());
            utilData.put(names.get(i), results.get(i).getCpuUtilization() * 100);
        }
        
        panel.add(new BarGraphPanel("Avg Turnaround Time", tatData, true));
        panel.add(new BarGraphPanel("Avg Waiting Time", wtData, true));
        panel.add(new BarGraphPanel("Avg Response Time", rtData, true));
        panel.add(new BarGraphPanel("CPU Utilization (%)", utilData, true));
        
        return panel;
    }
    
    private JComponent createUtilizationPanel(List<ScheduleResult> results, List<String> names, List<Process> processes) {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        StringBuilder sb = new StringBuilder();
        sb.append("CPU Utilization Analysis:\n\n");
        sb.append(String.format("%-25s %12s %12s %12s %12s\n", 
            "Algorithm", "CPU Util %", "Busy Time", "Idle Time", "Throughput"));
        sb.append("------------------------------------------------------------\n");
        
        for (int i = 0; i < results.size(); i++) {
            ScheduleResult result = results.get(i);
            sb.append(String.format("%-25s %12.2f %12.2f %12.2f %12.2f\n",
                names.get(i),
                result.getCpuUtilization() * 100,
                result.getBusyTime(),
                result.getIdleTime(),
                result.getThroughput()));
        }
        
        textArea.setText(sb.toString());
        panel.add(new JScrollPane(textArea), BorderLayout.CENTER);
        
        return panel;
    }
}