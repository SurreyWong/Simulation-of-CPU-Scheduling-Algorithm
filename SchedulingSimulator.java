/* Group Members : Wong Wai Yee (1221303660) 
 *                 Nur Ilham Damia Binti Tuah (1211103797)
 *                 Amirah Aisyah Binti Azman (1221305806)
 *                 Ahmad Muhaimin Luqman Bin Husini (1221303795)
 * Tutorial Group : T10L
 * Group Number 8
*/
                
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.LinkedList;

public class SchedulingSimulator extends JFrame {

    private JComboBox<String> algorithmComboBox;
    private JComboBox<Integer> processCountComboBox;
    private JButton nextButton, solveButton;
    private JTable inputTable, scheduleTable; // Added scheduleTable
    private DefaultTableModel tableModel, scheduleTableModel; // Added scheduleTableModel
    private JTextArea ganttChartTextArea; // Added Gantt chart text area
    private boolean solved = false; // Flag to check if solved

    static class Process {
        String id;
        int burstTime;
        int arrivalTime;
        int startTime;
        int completionTime;
        int priority;
        int originalBurstTime;
        int remainingTime;

        Process(String id, int arrivalTime, int burstTime, int priority) {
            this.id = id;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
            this.priority = priority;
            this.originalBurstTime = burstTime; 
        }

        public String getProcessId() {
            return id;
        }

        public int getArrivalTime() {
            return arrivalTime;
        }

        public int getPriority() {
            return priority;
        }

        public int getBurstTime() {
            return burstTime;
        }
    }

    // Scheduling algorithm simulator with a graphical user interface (GUI)
    // Developed by Damia
    public SchedulingSimulator() {
        super("Scheduling Algorithm Simulator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initializeUIComponents();
        setVisible(true);
    }

    private void initializeUIComponents() {
        JPanel topPanel = new JPanel();
        algorithmComboBox = new JComboBox<>(new String[] { "Round Robin with Quantum 3", "Preemptive SJF",
                "Non Preemptive SJF", "Non Preemptive Priority" });
        processCountComboBox = new JComboBox<>(new Integer[] { 3, 4, 5, 6, 7, 8, 9, 10 });
        nextButton = new JButton("Set Processes");
        solveButton = new JButton("Solve");

        topPanel.add(new JLabel("Algorithm:"));
        topPanel.add(algorithmComboBox);
        topPanel.add(new JLabel("Process Count:"));
        topPanel.add(processCountComboBox);
        topPanel.add(nextButton);
        topPanel.add(solveButton); // Added Solve button

        add(topPanel, BorderLayout.NORTH);

        String[] columnNames = { "Process ID", "Arrival Time", "Burst Time", "Priority" };
        tableModel = new DefaultTableModel(columnNames, 0);
        inputTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(inputTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        add(bottomPanel, BorderLayout.SOUTH);

        // Create schedule table with columns for Process ID, Arrival Time, Burst Time,
        // Turnaround Time, Waiting Time, and Finishing Time
        String[] scheduleColumnNames = { "Process ID", "Arrival Time", "Burst Time", "Turnaround Time", "Waiting Time",
                "Finishing Time" };
        scheduleTableModel = new DefaultTableModel(scheduleColumnNames, 0);
        scheduleTable = new JTable(scheduleTableModel) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JScrollPane scheduleScrollPane = new JScrollPane(scheduleTable);
        scheduleScrollPane.setPreferredSize(new Dimension(300, 0)); // Set size for the schedule table
        add(scheduleScrollPane, BorderLayout.EAST);

        // Create a text area for the Gantt chart
        ganttChartTextArea = new JTextArea();
        ganttChartTextArea.setEditable(false); // Set as non-editable
        JScrollPane ganttChartScrollPane = new JScrollPane(ganttChartTextArea);
        ganttChartScrollPane.setPreferredSize(new Dimension(300, 150)); // Set preferred size for the Gantt chart area
        add(ganttChartScrollPane, BorderLayout.SOUTH); // Display Gantt chart at the bottom

        nextButton.addActionListener(this::setupProcessInputs);
        // solveButton.addActionListener(e -> solveNonPreemptiveSJF());
        solveButton.addActionListener(e -> {
            String selectedAlgorithm = (String) algorithmComboBox.getSelectedItem();
            switch (selectedAlgorithm) {
                case "Round Robin with Quantum 3":
                solveRoundRobin(3);
                    break;
                case "Preemptive SJF":
                    solvePreemptiveSJF();
                    break;
                case "Non Preemptive SJF":
                    solveNonPreemptiveSJF();
                    break;
                case "Non Preemptive Priority":
                    nonpreemptivePriority();
                    break;
                default:
                    JOptionPane.showMessageDialog(null, "Please select an algorithm.", "Error",
                            JOptionPane.ERROR_MESSAGE);
            }
        });

        algorithmComboBox.addActionListener(e -> updateInputTableColumns());
        updateInputTableColumns();
    }

    private void updateInputTableColumns() {
        String selectedAlgorithm = (String) algorithmComboBox.getSelectedItem();
        if ("Non Preemptive Priority".equals(selectedAlgorithm)) {
            // For Non Preemptive Priority, we need the Priority column
            tableModel.setColumnIdentifiers(new String[]{"Process ID", "Arrival Time", "Burst Time", "Priority"});
        } else {
            // For other algorithms, we do not need the Priority column
            tableModel.setColumnIdentifiers(new String[]{"Process ID", "Arrival Time", "Burst Time"});
        }
        // Clear existing rows to reset table view
        tableModel.setRowCount(0);
    }

    private void setupProcessInputs(ActionEvent event) {
        int processCount = (Integer) processCountComboBox.getSelectedItem();
        tableModel.setRowCount(0); // Clear existing rows
        for (int i = 0; i < processCount; i++) {
            tableModel.addRow(new Object[] { "P" + (i + 1), "", "" });
        }

        // Reset solved flag
        solved = false;
        ganttChartTextArea.setText(""); // Clear Gantt chart
    }
    
    //Round Robin 3 Quantum Logic
    //Developed by Luqman, helped by Wai Yee and Damia
    private void solveRoundRobin(int quantum) {
        if (solved) {
            JOptionPane.showMessageDialog(null, "Already solved. Please set processes again.", "Scheduling Results",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
    
        ArrayList<Process> processes = new ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String id = "P" + (i + 1);
            int arrivalTime = Integer.parseInt((String) tableModel.getValueAt(i, 1));
            int burstTime = Integer.parseInt((String) tableModel.getValueAt(i, 2));
            processes.add(new Process(id, arrivalTime, burstTime, 0)); // add priority as 0
        }
    
        int currentTime = 0;
        int totalWaitingTime = 0;
        int totalTurnAroundTime = 0;
    
        Queue<Process> processQueue = new LinkedList<>(processes);
    
        ArrayList<Process> completedProcesses = new ArrayList<>();
        StringBuilder ganttChart = new StringBuilder();
        StringBuilder finishingTimes = new StringBuilder();
    
        while (!processQueue.isEmpty()) {
            Process currentProcess = processQueue.poll();
    
            if (currentProcess.arrivalTime > currentTime) {
                // If the process hasn't arrived yet, move time forward
                currentTime = currentProcess.arrivalTime;
            }
    
            int executeTime = Math.min(quantum, currentProcess.burstTime);
            currentTime += executeTime;
            currentProcess.burstTime -= executeTime;
    
            totalWaitingTime += currentTime - currentProcess.arrivalTime - executeTime;
            totalTurnAroundTime += currentTime - currentProcess.arrivalTime;
    
            ganttChart.append(" | ").append(currentProcess.id);
            finishingTimes.append("  ").append(currentTime);
    
            if (currentProcess.burstTime > 0) {
                processQueue.offer(currentProcess);
            } else {
                completedProcesses.add(currentProcess);
                scheduleTableModel.addRow(new Object[]{
                        currentProcess.id,
                        currentProcess.arrivalTime,
                        executeTime,
                        currentTime - currentProcess.arrivalTime, // Turnaround Time
                        currentTime - currentProcess.arrivalTime - executeTime, // Waiting Time
                        currentTime // Finishing Time
                });
            }
        }
    
        float avgWaitTime = (float) totalWaitingTime / completedProcesses.size();
        float avgTurnAroundTime = (float) totalTurnAroundTime / completedProcesses.size();
        
        scheduleTableModel.fireTableDataChanged();
        ganttChartTextArea.setText("Gantt Chart:\n" + ganttChart.toString() + "\n\n" + "0" + finishingTimes.toString() +
                "\nAverage waiting time: " + String.format("%.2f", avgWaitTime) +
                "\nAverage turnaround time: " + String.format("%.2f", avgTurnAroundTime));
    
        solved = true;

        scheduleTable.revalidate();
        scheduleTable.repaint();
        ganttChartTextArea.revalidate();
        ganttChartTextArea.repaint();
        
    }
    
    //NonPreemptiveSJF Logic
    //Developed by Damia
    private void solveNonPreemptiveSJF() {
        if (solved) {
            JOptionPane.showMessageDialog(null, "Already solved. Please set processes again.", "Scheduling Results",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        ArrayList<Process> processes = new ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String id = "P" + (i + 1);
            int arrivalTime = Integer.parseInt((String) tableModel.getValueAt(i, 1));
            int burstTime = Integer.parseInt((String) tableModel.getValueAt(i, 2));
            processes.add(new Process(id, arrivalTime, burstTime, 0)); // add priority as 0
        }

        // NonPreemptiveSJF logic
        // Developed by Damia
        processes.sort(Comparator.comparingInt(p -> p.arrivalTime));

        int currentTime = 0;
        int totalWaitingTime = 0;
        int totalTurnAroundTime = 0;
        ArrayList<Process> completedProcesses = new ArrayList<>();
        StringBuilder ganttChart = new StringBuilder(); // Added Gantt chart
        StringBuilder finishingTimes = new StringBuilder(); // Added finishing times

        while (!processes.isEmpty()) {
            Process selected = null;
            for (Process process : processes) {
                if (process.arrivalTime <= currentTime) {
                    if (selected == null || selected.burstTime > process.burstTime) {
                        selected = process;
                    }
                }
            }

            if (selected != null) {
                selected.startTime = Math.max(currentTime, selected.arrivalTime);
                selected.completionTime = selected.startTime + selected.burstTime;
                currentTime = selected.completionTime;
                totalWaitingTime += selected.startTime - selected.arrivalTime;
                totalTurnAroundTime += selected.completionTime - selected.arrivalTime;
                processes.remove(selected);
                completedProcesses.add(selected);

                // Add the process to the schedule table with its details
                scheduleTableModel.addRow(new Object[] {
                        selected.id,
                        selected.arrivalTime,
                        selected.burstTime,
                        selected.completionTime - selected.arrivalTime, // Turnaround Time
                        selected.startTime - selected.arrivalTime, // Waiting Time
                        selected.completionTime // Finishing Time
                });

                // Add the process to the Gantt chart without brackets
                ganttChart.append(" | ").append(selected.id);
                finishingTimes.append("  ").append(selected.completionTime);
            } else {
                currentTime++;
            }
        }

        float avgWaitTime = (float) totalWaitingTime / completedProcesses.size();
        float avgTurnAroundTime = (float) totalTurnAroundTime / completedProcesses.size();

        scheduleTableModel.fireTableDataChanged();
        // Display the Gantt chart with Finishing Time between Gantt chart and averages
        ganttChartTextArea.setText("Gantt Chart:\n" + ganttChart.toString() + "\n\n" + "0" + finishingTimes.toString() +
                "\nAverage waiting time: " + String.format("%.2f", avgWaitTime) +
                "\nAverage turnaround time: " + String.format("%.2f", avgTurnAroundTime));

        // Set solved flag
        solved = true;

        scheduleTable.revalidate();
        scheduleTable.repaint();
        ganttChartTextArea.revalidate();
        ganttChartTextArea.repaint();

    }
    
    //PreemptiveSJF Logic
    //Developed by Amirah, helped by Damia and Wai Yee
    private void solvePreemptiveSJF() {
        if (solved) {
            JOptionPane.showMessageDialog(null, "Already solved. Please set processes again.", "Scheduling Results",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        ArrayList<Process> processes = new ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String id = "P" + (i + 1);
            int arrivalTime = Integer.parseInt((String) tableModel.getValueAt(i, 1));
            int burstTime = Integer.parseInt((String) tableModel.getValueAt(i, 2));
            processes.add(new Process(id, arrivalTime, burstTime, 0));
        }

        processes.sort(Comparator.comparingInt(p -> p.arrivalTime));

        int currentTime = 0;
        int totalWaitingTime = 0;
        int totalTurnAroundTime = 0;
        ArrayList<Process> completedProcesses = new ArrayList<>();
        StringBuilder ganttChart = new StringBuilder();
        StringBuilder timestamps = new StringBuilder(); // StringBuilder for timestamps
        int lastAppendedTime = 0; // Track the last appended time

        String currentProcess = "";
        while (!processes.isEmpty()) {
            Process selected = null;
            int shortestBurstTime = Integer.MAX_VALUE;

            // Find the process with the shortest burst time among those arrived before or at the current time
            for (Process process : processes) {
                if (process.arrivalTime <= currentTime && process.burstTime < shortestBurstTime) {
                    selected = process;
                    shortestBurstTime = process.burstTime;
                }
            }

            if (selected != null) {
                // Update Gantt chart if the selected process is different from the previous one
                if (!selected.id.equals(currentProcess)) {
                    ganttChart.append(" | ").append(selected.id);
                    currentProcess = selected.id;

                    // Update arrival time only if it's different from the last appended time
                    if (currentTime != lastAppendedTime) {
                        timestamps.append(" ").append(currentTime); // Append timestamp
                        lastAppendedTime = currentTime;
                    }
                }

                // Decrement burst time of the selected process
                selected.burstTime--;

                if (selected.burstTime == 0) {
                    selected.completionTime = currentTime + 1; // Adjust to mark the end of the current time unit
                    // Process completed
                    totalWaitingTime += selected.completionTime - selected.arrivalTime - selected.originalBurstTime;
                    totalTurnAroundTime += selected.completionTime - selected.arrivalTime;
                    processes.remove(selected);
                    completedProcesses.add(selected);
                }
            }

            // Move to the next time unit
            currentTime++;
        }
        

    // Calculate waiting and turnaround times and update the schedule table
    scheduleTableModel.setRowCount(0); // Clear existing rows

for (Process p : completedProcesses) {
    int turnaroundTime = p.completionTime - p.arrivalTime;
    int waitingTime = turnaroundTime - p.originalBurstTime;

    // Update the schedule table with the correct values
    scheduleTableModel.addRow(new Object[]{
        p.id,
        p.arrivalTime,
        p.originalBurstTime,
        turnaroundTime,
        waitingTime,
        p.completionTime // Use the corrected completionTime
    });
    }

    // Append the finish time of the last process to the timestamps StringBuilder
        timestamps.append(" ").append(currentTime);

        float avgWaitTime = (float) totalWaitingTime / completedProcesses.size();
        float avgTurnAroundTime = (float) totalTurnAroundTime / completedProcesses.size();
        
        scheduleTableModel.fireTableDataChanged();
        // Display the Gantt chart with averages
        ganttChartTextArea.setText("Gantt Chart:\n" + ganttChart.toString() +
            "\n" + "0" + timestamps.toString() + // Display timestamps below the Gantt chart
            "\nAverage waiting time: " + String.format("%.2f", avgWaitTime) +
            "\nAverage turnaround time: " + String.format("%.2f", avgTurnAroundTime));

    solved = true;

    scheduleTable.revalidate();
    scheduleTable.repaint();
    ganttChartTextArea.revalidate();
    ganttChartTextArea.repaint();

}
    //NonPreemptive Priority Logic
    //Developed by Wai Yee
    private void nonpreemptivePriority() {
        if (solved) {
            JOptionPane.showMessageDialog(null, "Already solved. Please set processes again.", "Scheduling Results",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        ArrayList<Process> processes = new ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String id = "P" + (i + 1);
            int arrivalTime = Integer.parseInt((String) tableModel.getValueAt(i, 1));
            int burstTime = Integer.parseInt((String) tableModel.getValueAt(i, 2));
            int priority = Integer.parseInt((String) tableModel.getValueAt(i, 3));
            processes.add(new Process(id, arrivalTime, burstTime, priority));
        }

        // Sort processes based on arrival time and then priority (ascending order)
        processes.sort(Comparator.comparingInt(Process::getArrivalTime).thenComparingInt(Process::getPriority));

        int currentTime = 0;
        int totalWaitingTime = 0;
        int totalTurnAroundTime = 0;
        ArrayList<Process> completedProcesses = new ArrayList<>();
        StringBuilder ganttChart = new StringBuilder(); // Added Gantt chart
        StringBuilder finishingTimes = new StringBuilder(); // Added finishing times

        // HashMap to store finish time for each process
        HashMap<String, Integer> finishTimeMap = new HashMap<>();

        while (!processes.isEmpty()) {
            Process selected = null;
            for (Process process : processes) {
                if (process.arrivalTime <= currentTime) {
                    if (selected == null || selected.priority > process.priority) {
                        selected = process;
                    }
                }
            }

            if (selected != null) {
                selected.startTime = Math.max(currentTime, selected.arrivalTime);
                selected.completionTime = selected.startTime + selected.burstTime;
                currentTime = selected.completionTime;
                totalWaitingTime += selected.startTime - selected.arrivalTime;
                totalTurnAroundTime += selected.completionTime - selected.arrivalTime;
                processes.remove(selected);
                completedProcesses.add(selected);

                // Add the process to the schedule table with its details
                scheduleTableModel.addRow(new Object[] {
                        selected.id,
                        selected.arrivalTime,
                        selected.burstTime,
                        selected.completionTime - selected.arrivalTime, // Turnaround Time
                        selected.startTime - selected.arrivalTime, // Waiting Time
                        selected.completionTime // Finishing Time
                });

                // Store finish time in the finishTimeMap
                finishTimeMap.put(selected.id, selected.completionTime);

                // Add the process to the Gantt chart without brackets
                ganttChart.append(" | ").append(selected.id);
                finishingTimes.append("  ").append(selected.completionTime);
            } else {
                currentTime++;
            }
        }

        float avgWaitTime = (float) totalWaitingTime / completedProcesses.size();
        float avgTurnAroundTime = (float) totalTurnAroundTime / completedProcesses.size();
        
        scheduleTableModel.fireTableDataChanged();
        ganttChartTextArea.setText("Gantt Chart:\n" + ganttChart.toString() + "\n\n" + "0" + finishingTimes.toString() +
                "\nAverage waiting time: " + String.format("%.2f", avgWaitTime) +
                "\nAverage turnaround time: " + String.format("%.2f", avgTurnAroundTime));

        // Call calculateFinishTime after completing the scheduling algorithm
        calculateFinishTime(completedProcesses, finishTimeMap);

        // Set solved flag
        solved = true;

        scheduleTable.revalidate();
        scheduleTable.repaint();
        ganttChartTextArea.revalidate();
        ganttChartTextArea.repaint();

    
    }

    private void calculateFinishTime(ArrayList<Process> completedProcesses, HashMap<String, Integer> finishTimeMap) {
        // Iterate over the scheduleTableModel and set finish time, waiting time, and
        // turnaround time
        for (int i = 0; i < scheduleTableModel.getRowCount(); i++) {
            String processId = (String) scheduleTableModel.getValueAt(i, 0);
            int arrivalTime = (int) scheduleTableModel.getValueAt(i, 1);
            int finishTime = finishTimeMap.get(processId);
            int burstTime = (int) scheduleTableModel.getValueAt(i, 2);

            int waitingTime = finishTime - arrivalTime - burstTime;
            int turnaroundTime = finishTime - arrivalTime;

            // Set finish time, waiting time, and turnaround time in the scheduleTableModel
            scheduleTableModel.setValueAt(finishTime, i, 5);
            scheduleTableModel.setValueAt(waitingTime, i, 4);
            scheduleTableModel.setValueAt(turnaroundTime, i, 3);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SchedulingSimulator::new);
    }
}