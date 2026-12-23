public class Main {
    public static void main(String[] args) {
        ProviderFactory factory = new ProviderFactory();
        factory.register(new ClaudeProvider());
        factory.register(new OpenAIProvider());
        factory.register(new GeminiProvider());

        ChatService chat = new ChatService(factory, new UsageLimiter());

        User aman = new User("Aman", Plan.FREE);
        Conversation convo = aman.startConversation();

        System.out.println(chat.send(aman, convo, "claude", "Explain recursion"));
        System.out.println(chat.send(aman, convo, "gpt", "Give me an example"));
        System.out.println("Messages in chat: " + convo.getMessages().size());
        System.out.println("Messages today: " + aman.getMessagesToday());

        // Free plan: 20/day. 2 used, 18 more succeed, the 21st is rejected.
        for (int i = 0; i < 18; i++) chat.send(aman, convo, "gemini", "msg " + i);
        try {
            chat.send(aman, convo, "gemini", "one too many");
        } catch (IllegalStateException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
        try {
            chat.send(new User("Zed", Plan.PRO), convo, "mistral", "hi");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
        System.out.println("Messages today: " + aman.getMessagesToday());
    }
}
