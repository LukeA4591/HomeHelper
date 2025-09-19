package nz.ac.canterbury.seng302.homehelper.model.activity;

import java.math.BigDecimal;
import java.time.Instant;

public class LiveUpdateDTO {

    private long userId;
    private long renovationId;

    private ActivityType activityType;
    private Instant timestamp;

    private long taskId;
    private long expenseId;

    public LiveUpdateDTO(long userId, long renovationId, ActivityType activityType, Instant timestamp) {
        this.userId = userId;
        this.renovationId = renovationId;
        this.activityType = activityType;
        this.timestamp = timestamp;
    }


    // Getters and Setters

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public long getRenovationId() { return renovationId; }

    public void setRenovationId(long renovationId) { this.renovationId = renovationId; }

    public ActivityType getActivityType() { return activityType; }
    public void setActivityType(ActivityType activityType) { this.activityType = activityType; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }

    public Long getExpenseId() { return expenseId; }
    public void setExpenseId(Long expenseId) { this.expenseId = expenseId; }
}


