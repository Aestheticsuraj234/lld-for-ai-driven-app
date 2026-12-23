import java.util.HashMap;
import java.util.Map;

public class ProviderFactory {
    private final Map<String, LLMProvider> providers = new HashMap<>();

    public void register(LLMProvider provider) {
        providers.put(provider.getName(), provider);
    }

    public LLMProvider get(String name) {
        LLMProvider provider = providers.get(name);
        if (provider == null) {
            throw new IllegalArgumentException("Unknown model: " + name);
        }
        return provider;
    }
}
