

import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.io.*;
import java.util.*;

public class MainFrame extends JFrame {
    private JComboBox<String> algorithmComboBox;
    private JTable processTable;
    private JSpinner timeQuantumSpinner;
    private JButton runButton;
    private JButton compareButton;
    private JButton addButton;
    private JButton removeButton;
    private JButton saveButton;
    private JButton loadButton;
    private JPanel resultsPanel;
    private ComparisonPanel comparisonPanel;
    private JTabbedPane tabbedPane;
    private List<Process> processList;
    private JPanel controlPanel;

    public MainFrame() {
        setTitle("CPU Scheduling Algorithms Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        processList = new ArrayList<>();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        addSampleProcesses();
    }

    private void initializeComponents() {
        
        algorithmComboBox = new JComboBox<>(new String[]{
            "FCFS", 
            "SJF (Non-preemptive)", 
            "SJF (Preemptive)",
            "Round Robin", 
            "Priority (Non-preemptive)",
            "Priority (Preemptive)"
        });

        
        timeQuantumSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 100, 1));
        timeQuantumSpinner.setVisible(false);

        
        runButton = new JButton("Run Algorithm");
        compareButton = new JButton("Compare All");
        addButton = new JButton("Add Process");
        removeButton = new JButton("Remove Selected");
        saveButton = new JButton("Save Scenario");
        loadButton = new JButton("Load Scenario");

        
        String[] columnNames = {"Process ID", "Arrival Time", "Burst Time", "Priority"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 3 ? Integer.class : String.class;
            }
        };
        processTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? getBackground() : new Color(245, 245, 250));
                }
                return c;
            }
        };
        processTable.setRowHeight(25);
        processTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        processTable.getTableHeader().setBackground(new Color(230, 230, 235));
        processTable.getColumnModel().getColumn(3).setMinWidth(0);
        processTable.getColumnModel().getColumn(3).setMaxWidth(0);
        processTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        
        resultsPanel = new JPanel();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        comparisonPanel = new ComparisonPanel();

        
        tabbedPane = new JTabbedPane();

        
        controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
    }

    private void setupLayout() {
        
        controlPanel.add(new JLabel("Algorithm:"));
        controlPanel.add(algorithmComboBox);
        controlPanel.add(new JLabel("Time Quantum:"));
        controlPanel.add(timeQuantumSpinner);
        controlPanel.add(Box.createHorizontalStrut(10));
        controlPanel.add(runButton);
        controlPanel.add(compareButton);
        controlPanel.add(Box.createHorizontalStrut(10));
        controlPanel.add(saveButton);
        controlPanel.add(loadButton);

        
        JPanel tableControlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        tableControlPanel.add(addButton);
        tableControlPanel.add(removeButton);

        
        JPanel tablePanel = new JPanel(new BorderLayout(0, 5));
        tablePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel tableLabel = new JLabel("Process List:");
        tableLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablePanel.add(tableLabel, BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(processTable), BorderLayout.CENTER);
        tablePanel.add(tableControlPanel, BorderLayout.SOUTH);
        tablePanel.setPreferredSize(new Dimension(450, 300));

        
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        contentPanel.add(controlPanel, BorderLayout.NORTH);
        contentPanel.add(tablePanel, BorderLayout.WEST);

        
        JScrollPane resultsScrollPane = new JScrollPane(resultsPanel);
        resultsScrollPane.setPreferredSize(new Dimension(800, 500));
        resultsScrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10),
                BorderFactory.createLineBorder(new Color(200, 200, 200))
        ));

        
        JPanel singleRunPanel = new JPanel(new BorderLayout());
        singleRunPanel.add(contentPanel, BorderLayout.NORTH);
        singleRunPanel.add(resultsScrollPane, BorderLayout.CENTER);

        
        tabbedPane.addTab("Single Algorithm", singleRunPanel);
        tabbedPane.addTab("Comparison", comparisonPanel);

        add(tabbedPane);
        
        ((JPanel)getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    private void setupEventHandlers() {
        algorithmComboBox.addActionListener(e -> updateUIForAlgorithm());
        runButton.addActionListener(e -> runScheduling());
        compareButton.addActionListener(e -> compareAlgorithms());
        addButton.addActionListener(e -> showAddProcessDialog());
        removeButton.addActionListener(e -> removeSelectedProcess());
        saveButton.addActionListener(e -> saveScenario());
        loadButton.addActionListener(e -> loadScenario());
    }

    private void addSampleProcesses() {
        Object[][] sampleData = {
            {1, 0, 5, 3},
            {2, 1, 3, 1},
            {3, 2, 8, 4},
            {4, 3, 6, 2}
        };

        DefaultTableModel model = (DefaultTableModel) processTable.getModel();
        for (Object[] row : sampleData) {
            model.addRow(row);
            processList.add(new Process(
                (Integer)row[0], (Integer)row[1], (Integer)row[2], (Integer)row[3]
            ));
        }
    }

    private void updateUIForAlgorithm() {
        String selected = (String)algorithmComboBox.getSelectedItem();
        timeQuantumSpinner.setVisible(selected.equals("Round Robin"));

        boolean showPriority = selected.contains("Priority");
        processTable.getColumnModel().getColumn(3).setMinWidth(showPriority ? 50 : 0);
        processTable.getColumnModel().getColumn(3).setMaxWidth(showPriority ? 50 : 0);
        processTable.getColumnModel().getColumn(3).setPreferredWidth(showPriority ? 50 : 0);

        for (Window window : Window.getWindows()) {
            if (window instanceof JDialog && ((JDialog)window).getTitle().equals("Add New Process")) {
                Component[] components = ((JDialog)window).getContentPane().getComponents();
                if (components.length >= 8 && components[7] instanceof JTextField) {
                    ((JTextField)components[7]).setVisible(showPriority);
                    window.pack();
                }
            }
        }
    }

    private void showAddProcessDialog() {
        JDialog dialog = new JDialog(this, "Add New Process", true);
        dialog.setLayout(new GridLayout(5, 2, 5, 5));

        JTextField pidField = new JTextField();
        JTextField arrivalField = new JTextField();
        JTextField burstField = new JTextField();
        JTextField priorityField = new JTextField("0");

        boolean showPriority = ((String)algorithmComboBox.getSelectedItem()).contains("Priority");
        priorityField.setVisible(showPriority);

        dialog.add(new JLabel("Process ID:"));
        dialog.add(pidField);
        dialog.add(new JLabel("Arrival Time:"));
        dialog.add(arrivalField);
        dialog.add(new JLabel("Burst Time:"));
        dialog.add(burstField);
        dialog.add(new JLabel("Priority:"));
        dialog.add(priorityField);

        JButton addBtn = new JButton("Add");
        addBtn.addActionListener(e -> {
            try {
                int pid = Integer.parseInt(pidField.getText());
                int arrival = Integer.parseInt(arrivalField.getText());
                int burst = Integer.parseInt(burstField.getText());
                int priority = showPriority ? Integer.parseInt(priorityField.getText()) : 0;

                DefaultTableModel model = (DefaultTableModel) processTable.getModel();
                model.addRow(new Object[]{pid, arrival, burst, priority});
                processList.add(new Process(pid, arrival, burst, priority));
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numbers", 
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.add(new JLabel());
        dialog.add(addBtn);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void removeSelectedProcess() {
        DefaultTableModel model = (DefaultTableModel) processTable.getModel();
        int selectedRow = processTable.getSelectedRow();
        if (selectedRow != -1) {
            int pid = Integer.parseInt(model.getValueAt(selectedRow, 0).toString());
            model.removeRow(selectedRow);
            processList.removeIf(p -> p.getPid() == pid);
        }
    }

    private void saveScenario() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(fileChooser.getSelectedFile()))) {
                
                HashMap<String, Object> scenario = new HashMap<>();
                scenario.put("processes", processList);
                scenario.put("algorithm", algorithmComboBox.getSelectedItem());
                scenario.put("quantum", timeQuantumSpinner.getValue());
                
                oos.writeObject(scenario);
                JOptionPane.showMessageDialog(this, "Scenario saved successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saving scenario: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadScenario() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(fileChooser.getSelectedFile()))) {
                
                HashMap<String, Object> scenario = (HashMap<String, Object>) ois.readObject();
                
                processList = (List<Process>) scenario.get("processes");
                DefaultTableModel model = (DefaultTableModel) processTable.getModel();
                model.setRowCount(0);
                for (Process p : processList) {
                    model.addRow(new Object[]{p.getPid(), p.getArrivalTime(), p.getBurstTime(), p.getPriority()});
                }
                
                algorithmComboBox.setSelectedItem(scenario.get("algorithm"));
                timeQuantumSpinner.setValue(scenario.get("quantum"));
                
                JOptionPane.showMessageDialog(this, "Scenario loaded successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error loading scenario: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void runScheduling() {
        if (processList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add at least one process", 
                "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String algorithm = (String)algorithmComboBox.getSelectedItem();
        int timeQuantum = (int)timeQuantumSpinner.getValue();

        SchedulingAlgorithm scheduler;
        switch (algorithm) {
            case "FCFS":
                scheduler = new FCFS();
                break;
            case "SJF (Non-preemptive)":
                scheduler = new SJF(false);
                break;
            case "SJF (Preemptive)":
                scheduler = new SJF(true);
                break;
            case "Round Robin":
                scheduler = new RoundRobin();
                break;
            case "Priority (Non-preemptive)":
                scheduler = new PriorityScheduling(false);
                break;
            case "Priority (Preemptive)":
                scheduler = new PriorityScheduling(true);
                break;
            default:
                return;
        }

        ScheduleResult result = scheduler.schedule(new ArrayList<>(processList), timeQuantum);
        displayResults(result);
    }

    private void displayResults(ScheduleResult result) {
        resultsPanel.removeAll();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));

        
        JPanel headerPanel = new JPanel();
        headerPanel.add(new JLabel("Scheduling Results - " + 
            algorithmComboBox.getSelectedItem().toString(), SwingConstants.CENTER));
        resultsPanel.add(headerPanel);

       
        resultsPanel.add(new JLabel("Execution Timeline:", SwingConstants.LEFT));
        resultsPanel.add(new TimelinePanel(result.getGanttChart()));

        
        resultsPanel.add(createMetricsTable(result));

        
        JPanel graphPanel = new JPanel(new GridLayout(1, 2));

        
        Map<String, Double> tatData = new LinkedHashMap<>();
        for (Map.Entry<Integer, Integer> entry : result.getTurnaroundTimes().entrySet()) {
            tatData.put("P" + entry.getKey(), (double)entry.getValue());
        }
        graphPanel.add(new BarGraphPanel("Per-Process Turnaround Time", tatData, true));

        
        Map<String, Double> wtData = new LinkedHashMap<>();
        for (Map.Entry<Integer, Integer> entry : result.getWaitingTimes().entrySet()) {
            wtData.put("P" + entry.getKey(), (double)entry.getValue());
        }
        graphPanel.add(new BarGraphPanel("Per-Process Waiting Time", wtData, true));

        resultsPanel.add(graphPanel);

        
        JPanel summaryPanel = new JPanel(new GridLayout(1, 3));
        summaryPanel.add(createStatPanel("Average Turnaround Time", 
            result.getAvgTurnaroundTime(), Color.BLUE));
        summaryPanel.add(createStatPanel("Average Waiting Time", 
            result.getAvgWaitingTime(), Color.RED));
        summaryPanel.add(createStatPanel("Throughput", 
            (double)processList.size() / 
            result.getGanttChart().get(result.getGanttChart().size()-1).getEndTime(), 
            Color.GREEN));
        resultsPanel.add(summaryPanel);

        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    private JPanel createStatPanel(String title, double value, Color color) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder(title));

        JLabel valueLabel = new JLabel(String.format("%.2f", value), SwingConstants.CENTER);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        valueLabel.setForeground(color);

        panel.add(valueLabel);
        return panel;
    }

    private JPanel createMetricsTable(ScheduleResult result) {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Detailed Metrics"));

        String[] columns = {"Process", "Arrival", "Burst", "Priority", "Completion", "Turnaround", "Waiting", "Response"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? String.class : Integer.class;
            }
        };

        for (Process p : processList) {
            model.addRow(new Object[]{
                "P" + p.getPid(),
                p.getArrivalTime(),
                p.getBurstTime(),
                p.getPriority(),
                result.getCompletionTimes().get(p.getPid()),
                result.getTurnaroundTimes().get(p.getPid()),
                result.getWaitingTimes().get(p.getPid()),
                result.getResponseTimes().get(p.getPid())
            });
        }

        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, 
                    isSelected, hasFocus, row, column);
                
                if (column == 6) { 
                    int waitTime = (Integer)table.getModel().getValueAt(row, column);
                    if (waitTime > 10) {
                        c.setBackground(new Color(255, 200, 200));
                        c.setForeground(Color.BLACK);
                    } else if (waitTime > 5) {
                        c.setBackground(new Color(255, 255, 200));
                        c.setForeground(Color.BLACK);
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });

        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        return tablePanel;
    }

    private void compareAlgorithms() {
        if (processList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add at least one process", 
                "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int timeQuantum = (int)timeQuantumSpinner.getValue();

        List<SchedulingAlgorithm> algorithms = new ArrayList<>();
        List<String> algorithmNames = new ArrayList<>();
        List<ScheduleResult> results = new ArrayList<>();
        
        algorithms.add(new FCFS());
        algorithmNames.add("FCFS");
        
        algorithms.add(new SJF(false));
        algorithmNames.add("SJF (Non-preemptive)");
        
        algorithms.add(new SJF(true));
        algorithmNames.add("SJF (Preemptive)");
        
        algorithms.add(new RoundRobin());
        algorithmNames.add("Round Robin (Q=" + timeQuantum + ")");
        
        algorithms.add(new PriorityScheduling(false));
        algorithmNames.add("Priority (Non-preemptive)");
        
        algorithms.add(new PriorityScheduling(true));
        algorithmNames.add("Priority (Preemptive)");

        for (SchedulingAlgorithm algorithm : algorithms) {
            results.add(algorithm.schedule(new ArrayList<>(processList), timeQuantum));
        }

        comparisonPanel.displayFullComparison(results, algorithmNames, processList);
        tabbedPane.setSelectedIndex(1);
    }
}