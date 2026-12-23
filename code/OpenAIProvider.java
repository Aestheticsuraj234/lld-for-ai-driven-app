import java.util.List;

public class OpenAIProvider implements LLMProvider {
    public String getName() { return "gpt"; }

    public String reply(List<Message> history) {
        String last = history.get(history.size() - 1).getText();
        return "[GPT] Reply to: " + last;   // real app: call the GPT API here
    }
}
