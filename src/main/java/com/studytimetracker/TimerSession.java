package com.studytimetracker;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class TimerSession implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int plannedDuration; // in minutes
    private String description;
    private transient List<Duration> pausePeriods = new ArrayList<>();
    private transient LocalDateTime pauseStart;
    private transient boolean isPaused = false;

    public TimerSession(int plannedDuration, String description) {
        this.startTime = LocalDateTime.now();
        this.plannedDuration = plannedDuration;
        this.description = description;
    }

    public void pause() {
        if (!isPaused) {
            pauseStart = LocalDateTime.now();
            isPaused = true;
        }
    }

    public void resume() {
        if (isPaused) {
            LocalDateTime resumeTime = LocalDateTime.now();
            pausePeriods.add(Duration.between(pauseStart, resumeTime));
            isPaused = false;
        }
    }

    public void endTimer() {
        this.endTime = LocalDateTime.now();
        if (isPaused) {
            // If ending while paused, add the final pause period
            LocalDateTime resumeTime = LocalDateTime.now();
            pausePeriods.add(Duration.between(pauseStart, resumeTime));
            isPaused = false;
        }
    }

    public boolean isPaused() {
        return isPaused;
    }

    public long getTotalPauseDurationSeconds() {
        return pausePeriods.stream()
                .mapToLong(Duration::getSeconds)
                .sum();
    }

    public LocalDate getDate() {
        return startTime.toLocalDate();
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public int getPlannedDuration() {
        return plannedDuration;
    }

    public int getActualDurationMinutes() {
        if (endTime == null) return 0;
        
        Duration totalDuration = Duration.between(startTime, endTime);
        long totalSeconds = totalDuration.getSeconds() - getTotalPauseDurationSeconds();
        return (int) (totalSeconds / 60);
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        String base = String.format("%s - %d minutes (%s)", 
                startTime.toLocalTime().toString().substring(0, 5),
                plannedDuration, description);
        
        if (getActualDurationMinutes() != plannedDuration) {
            base += String.format(" [Actual: %d mins]", getActualDurationMinutes());
        }
        
        if (!pausePeriods.isEmpty()) {
            base += String.format(" [Paused %d times]", pausePeriods.size());
        }
        
        return base;
    }
    
    // Custom serialization methods
    private void writeObject(java.io.ObjectOutputStream out) throws java.io.IOException {
        out.defaultWriteObject();
        // Serialize pause periods as seconds
        out.writeInt(pausePeriods.size());
        for (Duration duration : pausePeriods) {
            out.writeLong(duration.getSeconds());
        }
    }
    
    private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {
        in.defaultReadObject();
        // Deserialize pause periods
        pausePeriods = new ArrayList<>();
        int size = in.readInt();
        for (int i = 0; i < size; i++) {
            long seconds = in.readLong();
            pausePeriods.add(Duration.ofSeconds(seconds));
        }
    }
}
