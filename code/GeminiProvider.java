import java.util.List;

public class GeminiProvider implements LLMProvider {
    public String getName() { return "gemini"; }

    public String reply(List<Message> history) {
        String last = history.get(history.size() - 1).getText();
        return "[Gemini] Reply to: " + last;   // real app: call the Gemini API here
    }
}
