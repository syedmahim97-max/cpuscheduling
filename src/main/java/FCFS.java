

import java.util.*;
import java.util.stream.Collectors;

public class FCFS implements SchedulingAlgorithm {
    @Override
    public ScheduleResult schedule(List<Process> processes, int timeQuantum) {
        List<Process> sortedProcesses = processes.stream()
            .sorted(Comparator.comparingInt(Process::getArrivalTime))
            .collect(Collectors.toList());
        
        List<GanttEntry> ganttChart = new ArrayList<>();
        Map<Integer, Integer> completionTimes = new HashMap<>();
        Map<Integer, Integer> turnaroundTimes = new HashMap<>();
        Map<Integer, Integer> waitingTimes = new HashMap<>();
        Map<Integer, Integer> responseTimes = new HashMap<>();
        
        int currentTime = 0;
        double totalTAT = 0;
        double totalWT = 0;
        double totalRT = 0;
        double idleTime = 0;
        
        for (Process p : sortedProcesses) {
            
            if (p.getArrivalTime() > currentTime) {
                idleTime += p.getArrivalTime() - currentTime;
                currentTime = p.getArrivalTime();
            }
            
           
            responseTimes.put(p.getPid(), currentTime - p.getArrivalTime());
            
            
            ganttChart.add(new GanttEntry(p.getPid(), currentTime, currentTime + p.getBurstTime()));
            
            
            completionTimes.put(p.getPid(), currentTime + p.getBurstTime());
            turnaroundTimes.put(p.getPid(), completionTimes.get(p.getPid()) - p.getArrivalTime());
            waitingTimes.put(p.getPid(), turnaroundTimes.get(p.getPid()) - p.getBurstTime());
            
            totalTAT += turnaroundTimes.get(p.getPid());
            totalWT += waitingTimes.get(p.getPid());
            totalRT += responseTimes.get(p.getPid());
            
            currentTime += p.getBurstTime();
        }
        
        
        int processCount = processes.size();
        double avgTAT = processCount > 0 ? totalTAT / processCount : 0;
        double avgWT = processCount > 0 ? totalWT / processCount : 0;
        double avgRT = processCount > 0 ? totalRT / processCount : 0;
        double throughput = currentTime > 0 ? (double)processCount / currentTime : 0;
        double busyTime = currentTime - idleTime;
        double cpuUtilization = currentTime > 0 ? busyTime / currentTime : 0;
        
        return new ScheduleResult(
            ganttChart, completionTimes, turnaroundTimes, waitingTimes, responseTimes,
            avgTAT, avgWT, avgRT, throughput, cpuUtilization, idleTime, busyTime
        );
    }
}