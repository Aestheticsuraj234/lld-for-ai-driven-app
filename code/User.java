import java.util.ArrayList;
import java.util.List;

public class User {
    private final String name;
    private final Plan plan;
    private int messagesToday = 0;
    private final List<Conversation> conversations = new ArrayList<>();

    public User(String name, Plan plan) {
        this.name = name;
        this.plan = plan;
    }

    public Conversation startConversation() {
        Conversation conversation = new Conversation();
        conversations.add(conversation);
        return conversation;
    }

    public String getName() { return name; }
    public Plan getPlan() { return plan; }
    public int getMessagesToday() { return messagesToday; }
    public void incrementMessagesToday() { messagesToday++; }
}
