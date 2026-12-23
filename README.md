# LLD for an AI-Driven World

Notes and code from the ChaiCode Wednesday webinar **"Low-Level Design for an AI-Driven World"** by Suraj Jha.

AI can write code fast. Deciding *what* to build and *how the pieces fit* is still your job. That's Low-Level Design.

## What's inside

| File | What it covers |
| --- | --- |
| [01-lld-foundations-uml-principles.md](01-lld-foundations-uml-principles.md) | What LLD is, HLD vs LLD, UML classes and the 6 relationships, multiplicity, scope of LLD, SOLID, DRY, KISS, YAGNI, composition over inheritance |
| [02-ai-chat-app-lld.md](02-ai-chat-app-lld.md) | Full LLD of a multi-model AI chat app: requirements, entities, class diagram, relationships (and why), sequence diagram, code |
| [code/](code/) | Runnable Java code for the chat app |

## How to study

1. Read **01** for the basics.
2. Follow **02** step by step: try each step yourself before reading the answer.
3. Run the code in **code/**, then add a new model (DeepSeek) without changing any old file.

## The one rule to remember

> **Find what will change. Put an interface there.**
