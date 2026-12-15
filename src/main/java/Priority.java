public enum Priority {
    LOW(5), MEDIUM(10), HIGH(20), URGENT(30);
    private final int rewardPoints;
    Priority(int rewardPoints) { this.rewardPoints = rewardPoints; }
    public int getRewardPoints() { return rewardPoints; }
}
