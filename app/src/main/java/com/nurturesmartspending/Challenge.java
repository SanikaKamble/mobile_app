package com.nurturesmartspending;

public class Challenge {
    private int id;
    private int challengeId;
    private String name;
    private int current;
    private int target;
    private boolean completed;
    private int rewardPoints;
    
    public Challenge(int id, int challengeId, String name, int current, int target, boolean completed, int rewardPoints) {
        this.id = id;
        this.challengeId = challengeId;
        this.name = name;
        this.current = current;
        this.target = target;
        this.completed = completed;
        this.rewardPoints = rewardPoints;
    }
    
    public int getId() { return id; }
    public int getChallengeId() { return challengeId; }
    public String getName() { return name; }
    public int getCurrent() { return current; }
    public int getTarget() { return target; }
    public boolean isCompleted() { return completed; }
    public int getRewardPoints() { return rewardPoints; }
    
    public void setCompleted(boolean completed) { this.completed = completed; }
    public void setCurrent(int current) { this.current = current; }
}

