

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



public class SJF implements SchedulingAlgorithm {
    private final boolean preemptive;
    
    public SJF(boolean preemptive) {
        this.preemptive = preemptive;
    }
    
    @Override
    public String getAlgorithmName() {
        return "SJF (" + (preemptive ? "Preemptive" : "Non-preemptive") + ")";
    }
    
    @Override
    public boolean isPreemptive() {
        return preemptive;
    }
    
    @Override
    public ScheduleResult schedule(List<Process> processes, int timeQuantum) {
        if (preemptive) {
            return schedulePreemptive(processes);
        } else {
            return scheduleNonPreemptive(processes);
        }
    }
    
    private ScheduleResult scheduleNonPreemptive(List<Process> processes) {
        List<Process> remainingProcesses = new ArrayList<>(processes);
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
        int completed = 0;
        
        while (completed < processes.size()) {
          
            List<Process> arrived = new ArrayList<>();
            for (Process p : remainingProcesses) {
                if (p.getArrivalTime() <= currentTime) {
                    arrived.add(p);
                }
            }
            
            if (arrived.isEmpty()) {
                idleTime++;
                currentTime++;
                continue;
            }
            

            Process shortest = Collections.min(arrived, Comparator.comparingInt(Process::getBurstTime));
            
           
            responseTimes.put(shortest.getPid(), currentTime - shortest.getArrivalTime());
            
            
            ganttChart.add(new GanttEntry(shortest.getPid(), currentTime, currentTime + shortest.getBurstTime()));
            
            
            completionTimes.put(shortest.getPid(), currentTime + shortest.getBurstTime());
            turnaroundTimes.put(shortest.getPid(), completionTimes.get(shortest.getPid()) - shortest.getArrivalTime());
            waitingTimes.put(shortest.getPid(), turnaroundTimes.get(shortest.getPid()) - shortest.getBurstTime());
            
            totalTAT += turnaroundTimes.get(shortest.getPid());
            totalWT += waitingTimes.get(shortest.getPid());
            totalRT += responseTimes.get(shortest.getPid());
            
            currentTime += shortest.getBurstTime();
            remainingProcesses.remove(shortest);
            completed++;
        }
        
        
        int processCount = processes.size();
        double avgTAT = totalTAT / processCount;
        double avgWT = totalWT / processCount;
        double avgRT = totalRT / processCount;
        double throughput = (double)processCount / currentTime;
        double busyTime = currentTime - idleTime;
        double cpuUtilization = busyTime / currentTime;
        
        return new ScheduleResult(
            ganttChart, completionTimes, turnaroundTimes, waitingTimes, responseTimes,
            avgTAT, avgWT, avgRT, throughput, cpuUtilization, idleTime, busyTime
        );
    }
    
    private ScheduleResult schedulePreemptive(List<Process> processes) {
        List<Process> remainingProcesses = new ArrayList<>(processes);
        List<GanttEntry> ganttChart = new ArrayList<>();
        Map<Integer, Integer> completionTimes = new HashMap<>();
        Map<Integer, Integer> turnaroundTimes = new HashMap<>();
        Map<Integer, Integer> waitingTimes = new HashMap<>();
        Map<Integer, Integer> responseTimes = new HashMap<>();
        Map<Integer, Integer> remainingTime = new HashMap<>();
        
        for (Process p : processes) {
            remainingTime.put(p.getPid(), p.getBurstTime());
        }
        
        int currentTime = 0;
        double totalTAT = 0;
        double totalWT = 0;
        double totalRT = 0;
        double idleTime = 0;
        int completed = 0;
        Process current = null;
        int startTime = 0;
        
        while (completed < processes.size()) {
            
            List<Process> arrived = new ArrayList<>();
            for (Process p : remainingProcesses) {
                if (p.getArrivalTime() <= currentTime && remainingTime.get(p.getPid()) > 0) {
                    arrived.add(p);
                }
            }
            
            if (arrived.isEmpty()) {
                idleTime++;
                currentTime++;
                continue;
            }
            
           
            Process shortest = Collections.min(arrived, 
                Comparator.comparingInt(p -> remainingTime.get(p.getPid())));
            
            if (current != null && shortest != current) {
                
                ganttChart.add(new GanttEntry(current.getPid(), startTime, currentTime));
            }
            
            if (current == null || shortest != current) {
                
                if (!responseTimes.containsKey(shortest.getPid())) {
                    responseTimes.put(shortest.getPid(), currentTime - shortest.getArrivalTime());
                }
                startTime = currentTime;
                current = shortest;
            }
            
            
            remainingTime.put(current.getPid(), remainingTime.get(current.getPid()) - 1);
            currentTime++;
            
            if (remainingTime.get(current.getPid()) == 0) {
                
                ganttChart.add(new GanttEntry(current.getPid(), startTime, currentTime));
                
                completionTimes.put(current.getPid(), currentTime);
                turnaroundTimes.put(current.getPid(), currentTime - current.getArrivalTime());
                waitingTimes.put(current.getPid(), turnaroundTimes.get(current.getPid()) - current.getBurstTime());
                
                totalTAT += turnaroundTimes.get(current.getPid());
                totalWT += waitingTimes.get(current.getPid());
                totalRT += responseTimes.get(current.getPid());
                
                completed++;
                current = null;
            }
        }
        
        
        int processCount = processes.size();
        double avgTAT = totalTAT / processCount;
        double avgWT = totalWT / processCount;
        double avgRT = totalRT / processCount;
        double throughput = (double)processCount / currentTime;
        double busyTime = currentTime - idleTime;
        double cpuUtilization = busyTime / currentTime;
        
        return new ScheduleResult(
            ganttChart, completionTimes, turnaroundTimes, waitingTimes, responseTimes,
            avgTAT, avgWT, avgRT, throughput, cpuUtilization, idleTime, busyTime
        );
    }
}