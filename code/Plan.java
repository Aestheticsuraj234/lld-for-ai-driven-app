public enum Plan {
    FREE(20), PRO(1000);

    private final int dailyLimit;

    Plan(int dailyLimit) {
        this.dailyLimit = dailyLimit;
    }

    public int getDailyLimit() {
        return dailyLimit;
    }
}
