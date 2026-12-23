# Multi-Model AI Chat App LLD

Simple class notes. Six parts: understand the problem, find the entities, first class diagram, relationships, sequence diagram, write the code.

---

## 1. Understand the Problem

**What we are building:** a chat app like ChatGPT, but with a **model switcher**.

- One app, many AI models: GPT, Claude, Gemini.
- The user picks a model, sends a message and gets a reply.
- Free users can send only a limited number of messages a day.

**Requirements** (nouns in bold, these become our classes):

1. A **user** can start a new **conversation**.
2. A **user** can send a **message** in a **conversation** and get a **reply**.
3. The **user** picks the **model** (GPT, Claude or Gemini) for each **message**.
4. The **conversation** keeps all its **messages** in order.
5. Every **user** has a **plan**: Free (20 messages a day) or Pro (1000 a day).
6. A **message** is rejected if the **user** has reached the daily limit.

**What will change later:**

- New **models** will be added (DeepSeek, Mistral).
- **Plans** and limits will change.

> **Rule:** Find what will change. Put an interface there.

---

## 2. Find the Entities

**Nouns → classes. Verbs → methods.**

| Noun | Becomes | Why |
| --- | --- | --- |
| user | class `User` | Has a name, a plan, a daily count and conversations |
| conversation | class `Conversation` | Holds the list of messages |
| message | class `Message` | Who wrote it and the text |
| reply | a `Message` | A reply is just a message from the assistant |
| model | interface `LLMProvider` | Many models, same job, new ones keep coming |
| plan | enum `Plan` | Fixed values: FREE, PRO, each with a limit |
| who wrote it | enum `Role` | Fixed values: USER, ASSISTANT |

**Verbs → service classes** (classes that do the work):

| Action | Class | Job |
| --- | --- | --- |
| send a message, get a reply | `ChatService` | Runs the steps in order |
| pick the model by name | `ProviderFactory` | Finds the right model |
| check the daily limit | `UsageLimiter` | Checks and counts messages |

- **Why is the model an interface?** GPT, Claude and Gemini do the same job (take the chat history, return a reply) in different ways. An interface lets us add a new model as a new class without touching old code.
- **One class, one job.** That's why the limit check is not inside `ChatService`.

---

## 3. First Class Diagram

Each class with its **fields** and a few **basic methods**. No lines yet.

- `-` means private, `+` means public.

```mermaid
classDiagram
    class User {
        -String name
        -Plan plan
        -int messagesToday
        -List~Conversation~ conversations
        +startConversation() Conversation
    }
    class Conversation {
        -List~Message~ messages
        +addMessage(Message m)
        +getMessages() List~Message~
    }
    class Message {
        -Role role
        -String text
    }
    class Role {
        <<enumeration>>
        USER
        ASSISTANT
    }
    class Plan {
        <<enumeration>>
        FREE
        PRO
        -int dailyLimit
    }
    class LLMProvider {
        <<interface>>
        +getName() String
        +reply(List~Message~ history) String
    }
    class ProviderFactory {
        -Map~String, LLMProvider~ providers
        +register(LLMProvider p)
        +get(String name) LLMProvider
    }
    class UsageLimiter {
        +check(User user)
        +record(User user)
    }
    class ChatService {
        -ProviderFactory factory
        -UsageLimiter limiter
        +send(User user, Conversation c, String model, String text) String
    }
```

---

## 4. Relationships

### Quick definitions

| Relationship | Meaning | Symbol | Simple test |
| --- | --- | --- | --- |
| **Association** | A **knows** B and keeps it as a field | solid arrow `──>` | Is B a field in A? |
| **Dependency** | A **uses** B only inside a method | dashed arrow `- - ->` | Is B just a method parameter? |
| **Aggregation** | A **has** B, but B can live on its own | empty diamond `◇──` | If A is deleted, does B still exist? **Yes** |
| **Composition** | A **owns** B, B is a part of A | filled diamond `◆──` | If A is deleted, does B still exist? **No** |
| **Inheritance** | A **is a** B (extends a class) | solid line, hollow triangle `──▷` | `class A extends B` |
| **Realization** | A **implements** interface B | dashed line, hollow triangle `- -▷` | `class A implements B` |

- The **diamond** always sits on the **owner** side.
- The **triangle** always points at the **parent / interface**.

### Our relationships, and why

| Pair | Relationship | Why this one |
| --- | --- | --- |
| User ◆── Conversation | **Composition** | The user creates the conversation (`startConversation()`). A chat without its user makes no sense. Delete the user → their chats go too. |
| Conversation ◆── Message | **Composition** | Messages are part of one conversation. A message alone has no meaning. Delete the chat → its messages go too. |
| ProviderFactory ◇── LLMProvider | **Aggregation** | Providers are created **outside** (in `Main`) and registered. They exist on their own, so not composition. |
| ClaudeProvider, OpenAIProvider, GeminiProvider - -▷ LLMProvider | **Realization** | Each model **implements** the interface. "Claude **is a** model." |
| User ──> Plan | **Association** | The user keeps a plan as a field. A plan (FREE, PRO) exists for everyone, the user doesn't own it. |
| Message ──> Role | **Association** | The message keeps its role as a field. |
| ChatService ──> ProviderFactory, UsageLimiter | **Association** | Kept as fields and used on every message. Not composition, because they are passed in from outside. |
| ChatService - - -> User, Conversation | **Dependency** | Only passed into `send(...)`. ChatService serves every user, so it doesn't store any one user. |

### Final class diagram

```mermaid
classDiagram
    direction LR
    class User {
        -String name
        -Plan plan
        -int messagesToday
        +startConversation() Conversation
    }
    class Conversation {
        -List~Message~ messages
        +addMessage(Message m)
    }
    class Message {
        -Role role
        -String text
    }
    class LLMProvider {
        <<interface>>
        +getName() String
        +reply(List~Message~ history) String
    }
    class ProviderFactory {
        +register(LLMProvider p)
        +get(String name) LLMProvider
    }
    class UsageLimiter {
        +check(User user)
        +record(User user)
    }
    class ChatService {
        +send(User user, Conversation c, String model, String text) String
    }

    User "1" *-- "*" Conversation : owns
    Conversation "1" *-- "*" Message : owns
    User --> Plan
    Message --> Role
    ProviderFactory o-- LLMProvider : holds
    LLMProvider <|.. ClaudeProvider
    LLMProvider <|.. OpenAIProvider
    LLMProvider <|.. GeminiProvider
    ChatService --> ProviderFactory
    ChatService --> UsageLimiter
    ChatService ..> User
    ChatService ..> Conversation
```

**Read it as sentences:**

- A User **owns** many Conversations.
- A Conversation **owns** many Messages.
- Claude, GPT and Gemini **are** LLMProviders.
- The ProviderFactory **holds** the LLMProviders.
- The ChatService **uses** the ProviderFactory and the UsageLimiter.

### Same class diagram in JojoPen

JojoPen draws boxes and arrows, so each class is a box and each relationship is a labelled arrow.

- `->` solid arrow: **uses**, **owns**, **holds** or **has a**
- `-.->` dashed arrow: **implements** (realization) or **works with** (dependency)

```jojopen
title: AI chat app - class diagram
direction: right

group Entities {
  User [document]
  Conversation [document]
  Message [document]
  Plan [rounded]
  Role [rounded]
}

group Services {
  ChatService
  ProviderFactory
  UsageLimiter
}

group Models {
  LLMProvider [rounded, "LLMProvider (interface)"]
  ClaudeProvider
  OpenAIProvider
  GeminiProvider
}

ChatService -> ProviderFactory: uses
ChatService -> UsageLimiter: uses
ChatService -.-> User, Conversation: works with
ProviderFactory -> LLMProvider: holds
ClaudeProvider, OpenAIProvider, GeminiProvider -.-> LLMProvider: implements
User -> Conversation: owns
Conversation -> Message: owns
User -> Plan: has a
Message -> Role: has a
```

---

## 5. Sequence Diagram (Behaviour)

The class diagram shows **what exists**. It does not show **what happens, in what order**.

- **Class diagram** = structure (the pieces)
- **Sequence diagram** = behaviour (who calls whom, step by step)

### Why we need it

The requirement says *"Reject a message if the daily limit is reached."* But it does not say:

- **When** to check the limit (before or after calling the model?)
- **Who** checks it (`ChatService`, `User` or `UsageLimiter`?)
- Is the user's message **saved** if the model name is wrong?
- Does a **failed** message use up the daily limit?

Requirements give the **rules** (what). The sequence diagram shows **our decisions** (how and in what order). Without it, the AI guesses.

### How we decided the order

1. **Check first, change later.** All checks (limit, model name) happen before anything is saved. A rejected message leaves no half-saved data.
2. **Follow the data.** The model needs the user's message in the history, so save it before calling `reply()`.
3. **Count only success.** Increase the daily count at the very end.

### The diagram: sending one message

```mermaid
sequenceDiagram
    participant Main
    participant ChatService
    participant UsageLimiter
    participant ProviderFactory
    participant Conversation
    participant LLMProvider

    Main->>ChatService: send(user, convo, "claude", text)
    ChatService->>UsageLimiter: check(user)
    alt limit reached
        UsageLimiter-->>Main: throw "Daily limit reached"
    end
    ChatService->>ProviderFactory: get("claude")
    alt unknown model
        ProviderFactory-->>Main: throw "Unknown model"
    end
    ChatService->>Conversation: addMessage(USER, text)
    ChatService->>LLMProvider: reply(history)
    LLMProvider-->>ChatService: reply
    ChatService->>Conversation: addMessage(ASSISTANT, reply)
    ChatService->>UsageLimiter: record(user)
    ChatService-->>Main: reply
```

### How to read a sequence diagram

| Part | What it means |
| --- | --- |
| **Boxes at the top** (participants) | The objects taking part: `Main`, `ChatService`, `UsageLimiter`... |
| **Vertical line under each box** (lifeline) | That object over time |
| **Time** | Goes **top to bottom**. Higher arrows happen first |
| **Solid arrow** `->>` | A method call. `ChatService->>UsageLimiter: check(user)` means ChatService calls `check(user)` on UsageLimiter |
| **Dashed arrow** `-->>` | A value coming back (a return) or an error being thrown |
| **`alt` box** | Happens **only if** the condition is true. `alt limit reached` = only when the limit is reached |

### Read it as steps

1. `Main` calls `send(...)` on `ChatService`.
2. `ChatService` asks `UsageLimiter` to check the limit. **If** the limit is reached, an error goes back and nothing else happens.
3. `ChatService` asks `ProviderFactory` for the "claude" model. **If** the name is unknown, an error goes back and nothing else happens.
4. `ChatService` saves the user's message in the `Conversation`.
5. `ChatService` asks the `LLMProvider` for a reply, passing the full history.
6. The reply comes back.
7. `ChatService` saves the reply in the `Conversation`.
8. `ChatService` tells `UsageLimiter` to count the message.
9. The reply goes back to `Main`.

### Same flow in JojoPen

JojoPen has no lifelines, so the sequence is drawn as a top-down flow of the same steps. The two checks are diamonds (decisions).

```jojopen
title: AI chat app - send a message
direction: down

Send message [ellipse]
Limit reached? [diamond]
Throw limit error
Model known? [diamond]
Throw unknown model
Save user message
Get model reply
Save reply
Count message
Return reply [ellipse]

Send message -> Limit reached?
Limit reached? -> Throw limit error: yes
Limit reached? -> Model known?: no
Model known? -> Throw unknown model: no
Model known? -> Save user message: yes
Save user message -> Get model reply -> Save reply -> Count message -> Return reply
```

### How many sequence diagrams?

- One for each **important flow** (a method with several steps or failure cases).
- Here, "send a message" is the only one. Simple methods like `addMessage` don't need one.

### What to give the AI

| Give | Tells the AI |
| --- | --- |
| Requirements | What to build |
| Class diagram | Which classes, fields and methods exist |
| Sequence diagram | How the main method works, step by step, including errors |
| Rules | Java version, no `if/else` on the model name, no extra classes |

---

## 6. Write the Code

One folder, one file per class. Run with:

```bash
javac *.java
java Main
```

**How one message flows inside `ChatService.send()`:**

1. Check the daily limit
2. Find the model by name
3. Save the user's message
4. Get the reply from the model
5. Save the reply
6. Count the message

**Role.java**

```java
public enum Role {
    USER, ASSISTANT
}
```

**Plan.java**

```java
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
```

**Message.java**

```java
public class Message {
    private final Role role;
    private final String text;

    public Message(Role role, String text) {
        this.role = role;
        this.text = text;
    }

    public Role getRole() { return role; }
    public String getText() { return text; }
}
```

**Conversation.java**

```java
import java.util.ArrayList;
import java.util.List;

public class Conversation {
    private final List<Message> messages = new ArrayList<>();

    public void addMessage(Message message) {
        messages.add(message);
    }

    public List<Message> getMessages() {
        return messages;
    }
}
```

**User.java**

```java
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

    public Plan getPlan() { return plan; }
    public int getMessagesToday() { return messagesToday; }
    public void incrementMessagesToday() { messagesToday++; }
}
```

**LLMProvider.java**

```java
import java.util.List;

public interface LLMProvider {
    String getName();
    String reply(List<Message> history);
}
```

**ClaudeProvider.java**

```java
import java.util.List;

public class ClaudeProvider implements LLMProvider {
    public String getName() { return "claude"; }

    public String reply(List<Message> history) {
        String last = history.get(history.size() - 1).getText();
        return "[Claude] Reply to: " + last;   // real app: call the Claude API here
    }
}
```

**OpenAIProvider.java**

```java
import java.util.List;

public class OpenAIProvider implements LLMProvider {
    public String getName() { return "gpt"; }

    public String reply(List<Message> history) {
        String last = history.get(history.size() - 1).getText();
        return "[GPT] Reply to: " + last;      // real app: call the OpenAI API here
    }
}
```

**GeminiProvider.java**

```java
import java.util.List;

public class GeminiProvider implements LLMProvider {
    public String getName() { return "gemini"; }

    public String reply(List<Message> history) {
        String last = history.get(history.size() - 1).getText();
        return "[Gemini] Reply to: " + last;   // real app: call the Gemini API here
    }
}
```

**ProviderFactory.java**

```java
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
```

**UsageLimiter.java**

```java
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
```

**ChatService.java**

```java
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
```

**Main.java**

```java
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
    }
}
```

**Output**

```
[Claude] Reply to: Explain recursion
[GPT] Reply to: Give me an example
Messages in chat: 4
Messages today: 2
```

Two models answered in the **same conversation**.

### Adding a new model (DeepSeek)

Only **one new class** and **one line** in `Main`. Nothing else changes.

```java
import java.util.List;

public class DeepSeekProvider implements LLMProvider {
    public String getName() { return "deepseek"; }

    public String reply(List<Message> history) {
        String last = history.get(history.size() - 1).getText();
        return "[DeepSeek] Reply to: " + last;
    }
}
```

```java
factory.register(new DeepSeekProvider());
```
