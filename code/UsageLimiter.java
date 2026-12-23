public class UsageLimiter {
    public void check(User user) {
        if (user.getMessagesToday() >= user.getPlan().getDailyLimit()) {
            throw new IllegalStateException("Daily limit reached");
        }
    }

    public void record(User user) {
        user.incrementMessagesToday();
    }
}
