import java.util.List;

public interface LLMProvider {
    String getName();
    String reply(List<Message> history);
}
