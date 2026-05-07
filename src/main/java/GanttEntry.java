

public class GanttEntry {
    private final int pid;
    private final int startTime;
    private final int endTime;
    
    public GanttEntry(int pid, int startTime, int endTime) {
        this.pid = pid;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public int getPid() { return pid; }
    public int getStartTime() { return startTime; }
    public int getEndTime() { return endTime; }
}