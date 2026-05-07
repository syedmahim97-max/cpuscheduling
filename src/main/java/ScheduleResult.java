

import java.util.List;
import java.util.Map;

public class ScheduleResult {
    private final List<GanttEntry> ganttChart;
    private final Map<Integer, Integer> completionTimes;
    private final Map<Integer, Integer> turnaroundTimes;
    private final Map<Integer, Integer> waitingTimes;
    private final Map<Integer, Integer> responseTimes;
    private final double avgTurnaroundTime;
    private final double avgWaitingTime;
    private final double avgResponseTime;
    private final double throughput;
    private final double cpuUtilization;
    private final double idleTime;
    private final double busyTime;
    
    public ScheduleResult(List<GanttEntry> ganttChart, 
                        Map<Integer, Integer> completionTimes,
                        Map<Integer, Integer> turnaroundTimes,
                        Map<Integer, Integer> waitingTimes,
                        Map<Integer, Integer> responseTimes,
                        double avgTurnaroundTime,
                        double avgWaitingTime,
                        double avgResponseTime,
                        double throughput,
                        double cpuUtilization,
                        double idleTime,
                        double busyTime) {
        this.ganttChart = ganttChart;
        this.completionTimes = completionTimes;
        this.turnaroundTimes = turnaroundTimes;
        this.waitingTimes = waitingTimes;
        this.responseTimes = responseTimes;
        this.avgTurnaroundTime = avgTurnaroundTime;
        this.avgWaitingTime = avgWaitingTime;
        this.avgResponseTime = avgResponseTime;
        this.throughput = throughput;
        this.cpuUtilization = cpuUtilization;
        this.idleTime = idleTime;
        this.busyTime = busyTime;
    }

    
    public List<GanttEntry> getGanttChart() { return ganttChart; }
    public Map<Integer, Integer> getCompletionTimes() { return completionTimes; }
    public Map<Integer, Integer> getTurnaroundTimes() { return turnaroundTimes; }
    public Map<Integer, Integer> getWaitingTimes() { return waitingTimes; }
    public Map<Integer, Integer> getResponseTimes() { return responseTimes; }
    public double getAvgTurnaroundTime() { return avgTurnaroundTime; }
    public double getAvgWaitingTime() { return avgWaitingTime; }
    public double getAvgResponseTime() { return avgResponseTime; }
    public double getThroughput() { return throughput; }
    public double getCpuUtilization() { return cpuUtilization; }
    public double getIdleTime() { return idleTime; }
    public double getBusyTime() { return busyTime; }
}