public class ChatService {
    private final ProviderFactory factory;
    private final UsageLimiter limiter;

    public ChatService(ProviderFactory factory, UsageLimiter limiter) {
        this.factory = factory;
        this.limiter = limiter;
    }

    public String send(User user, Conversation conversation, String model, String text) {
        limiter.check(user);                                          // 1. check the limit
        LLMProvider provider = factory.get(model);                    // 2. find the model

        conversation.addMessage(new Message(Role.USER, text));        // 3. save user message
        String reply = provider.reply(conversation.getMessages());    // 4. get the reply
        conversation.addMessage(new Message(Role.ASSISTANT, reply));  // 5. save the reply

        limiter.record(user);                                         // 6. count it
        return reply;
    }
}
