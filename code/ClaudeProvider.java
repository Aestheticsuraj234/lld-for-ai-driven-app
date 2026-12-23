import java.util.List;

public class ClaudeProvider implements LLMProvider {
    public String getName() { return "claude"; }

    public String reply(List<Message> history) {
        String last = history.get(history.size() - 1).getText();
        return "[Claude] Reply to: " + last;   // real app: call the Claude API here
    }
}
