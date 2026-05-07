

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



public class PriorityScheduling implements SchedulingAlgorithm {
    private final boolean preemptive;
    
    public PriorityScheduling(boolean preemptive) {
        this.preemptive = preemptive;
    }
    
    @Override
    public String getAlgorithmName() {
        return "Priority (" + (preemptive ? "Preemptive" : "Non-preemptive") + ")";
    }
    
    @Override
    public boolean isPreemptive() {
        return preemptive;
    }
    
    @Override
    public ScheduleResult schedule(List<Process> processes, int timeQuantum) {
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
            
            
            Process next = Collections.min(arrived, Comparator.comparingInt(Process::getPriority));
            
            if (preemptive) {
                if (current != null && next != current) {
                    
                    ganttChart.add(new GanttEntry(current.getPid(), startTime, currentTime));
                }
                
                if (current == null || next != current) {
                    
                    if (!responseTimes.containsKey(next.getPid())) {
                        responseTimes.put(next.getPid(), currentTime - next.getArrivalTime());
                    }
                    startTime = currentTime;
                    current = next;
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
            } else {
                
                responseTimes.put(next.getPid(), currentTime - next.getArrivalTime());
                
                
                ganttChart.add(new GanttEntry(next.getPid(), currentTime, currentTime + next.getBurstTime()));
                
                completionTimes.put(next.getPid(), currentTime + next.getBurstTime());
                turnaroundTimes.put(next.getPid(), completionTimes.get(next.getPid()) - next.getArrivalTime());
                waitingTimes.put(next.getPid(), turnaroundTimes.get(next.getPid()) - next.getBurstTime());
                
                totalTAT += turnaroundTimes.get(next.getPid());
                totalWT += waitingTimes.get(next.getPid());
                totalRT += responseTimes.get(next.getPid());
                
                currentTime += next.getBurstTime();
                remainingTime.put(next.getPid(), 0);
                completed++;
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