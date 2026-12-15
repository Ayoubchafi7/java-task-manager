public class RewardSystem {
    private int points;
    private int completedTasks;

    public void award(Task task) {
        if (!task.isDone()) throw new IllegalStateException("task is not completed");
        points += task.getRewardPoints();
        completedTasks++;
    }

    public int getPoints() { return points; }
    public int getCompletedTasks() { return completedTasks; }

    public String getLevel() {
        if (points >= 200) return "Expert";
        if (points >= 100) return "Advanced";
        if (points >= 50) return "Intermediate";
        if (points >= 20) return "Beginner";
        return "Starter";
    }

    public String getBadge() {
        if (completedTasks >= 20) return "Productivity Master";
        if (completedTasks >= 10) return "Focused Worker";
        if (completedTasks >= 5) return "Task Finisher";
        if (completedTasks >= 1) return "First Step";
        return "No badge yet";
    }
}
