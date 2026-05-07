

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;


import java.util.*;

public class RoundRobin implements SchedulingAlgorithm {
    @Override
    public String getAlgorithmName() {
        return "Round Robin";
    }
    
    @Override
    public boolean isPreemptive() {
        return true;
    }
    
    @Override
    public ScheduleResult schedule(List<Process> processes, int timeQuantum) {
        Queue<Process> readyQueue = new LinkedList<>();
        List<Process> allProcesses = new ArrayList<>(processes);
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
        
        while (completed < processes.size()) {
            
            for (Process p : allProcesses) {
                if (p.getArrivalTime() == currentTime) {
                    readyQueue.add(p);
                }
            }
            
            if (readyQueue.isEmpty()) {
                idleTime++;
                currentTime++;
                continue;
            }
            
            Process current = readyQueue.poll();
            
          
            if (!responseTimes.containsKey(current.getPid())) {
                responseTimes.put(current.getPid(), currentTime - current.getArrivalTime());
            }
            
            int execTime = Math.min(timeQuantum, remainingTime.get(current.getPid()));
            
           
            ganttChart.add(new GanttEntry(current.getPid(), currentTime, currentTime + execTime));
            
            remainingTime.put(current.getPid(), remainingTime.get(current.getPid()) - execTime);
            currentTime += execTime;
            
            
            for (Process p : allProcesses) {
                if (p.getArrivalTime() < currentTime && 
                    p.getArrivalTime() >= currentTime - execTime && 
                    p != current && 
                    !readyQueue.contains(p) && 
                    remainingTime.get(p.getPid()) > 0) {
                    readyQueue.add(p);
                }
            }
            
            if (remainingTime.get(current.getPid()) > 0) {
                readyQueue.add(current);
            } else {
                completed++;
                completionTimes.put(current.getPid(), currentTime);
                turnaroundTimes.put(current.getPid(), currentTime - current.getArrivalTime());
                waitingTimes.put(current.getPid(), turnaroundTimes.get(current.getPid()) - current.getBurstTime());
                
                totalTAT += turnaroundTimes.get(current.getPid());
                totalWT += waitingTimes.get(current.getPid());
                totalRT += responseTimes.get(current.getPid());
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