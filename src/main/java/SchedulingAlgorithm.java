

import java.util.List;

public interface SchedulingAlgorithm {
    ScheduleResult schedule(List<Process> processes, int timeQuantum);
    default String getAlgorithmName() { return this.getClass().getSimpleName(); }
    default boolean isPreemptive() { return false; }
}