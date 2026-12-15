public enum Recurrence {
    NONE, DAILY, WEEKLY, MONTHLY;

    public java.time.LocalDate nextDate(java.time.LocalDate date) {
        return switch (this) {
            case DAILY -> date.plusDays(1);
            case WEEKLY -> date.plusWeeks(1);
            case MONTHLY -> date.plusMonths(1);
            case NONE -> date;
        };
    }
}
