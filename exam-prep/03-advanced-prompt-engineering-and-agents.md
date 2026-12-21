# 03 — Advanced prompt engineering and agentic patterns

Source: `class/2026_Lekce_02_Pokrocile_techniky.pdf`.

## Alignment and diversity

RLHF can make models safer but may reduce output diversity. The slides describe **mode collapse**: repeated safe, stereotypical answers caused by raters' typicality bias. Raters prefer familiar, readable, predictable answers, so the reward model overweights already likely outputs and the probability distribution narrows.

**Verbalized sampling (VS)** is a prompting method requiring no additional training. It asks for multiple answers together with probabilities, approximating the full distribution rather than one answer. The slides claim restored diversity of 1.6–2.1× and approximately 66.8% of creativity while preserving or improving quality; these are source claims. VS-based CoT and Multi variants are mentioned as ways to increase diversity further.

## Five advanced prompt strategies

| Strategy | Idea | Source example |
|---|---|---|
| Constraint stacking | Layer several constraints to force higher-quality reasoning. | Rewrite for fifth-grade readability, include two senior-engineer insights, ensure each sentence adds new information, and put one main message in the last line. |
| Reversal prompts | Generate a bad answer first, then improve it and explain changes. | Give the worst possible explanation of vector embeddings, rewrite it well, and highlight what changed and why. |
| Perspective swap | Use multiple expert viewpoints. | Explain improvement of a marketing funnel from a behavioral psychologist, data analyst, and CMO; combine into one action plan. |
| Scaffolding | Decompose work and make the model plan before answering. | Break down SaaS onboarding steps, list decisions for each step, then create the final system. |
| High-resolution objective | Remove ambiguity through precise audience, context, deliverables, and limits. | Landing-page hero for mid-level fintech product managers who failed with three tools; include promise, proof, mechanism, CTA; maximum 38 words. |

## Role-based patterns

- **Software developer — Refactorer:** input is old, poorly readable legacy code; instructions improve cleanliness and performance, preserve the public API, and add Python type hints; output includes code and a change log explaining what and why changed.
- **Test-first generator / TDD:** generate Pytest unit tests, including edge cases, from a specification; in a new prompt generate code that passes them. Separating test and code generation reduces the chance that the model bends tests to fit its own faulty implementation.
- **QA — Fuzzer:** generate 20 inputs that could break a web form with `Name` and `Age`, including SQL injection, XSS, integer overflow, emoji, and empty values.
- **QA — Edge Case Detector:** analyze business logic for failures involving concurrency, network outages, and invalid dates.
- **Researcher — Reviewer #2:** act as a critical academic reviewer; find logical leaps, unsupported claims, and stylistic defects, and identify reasons for rejection.

## Models, routing, and pipelines

The slides reject one universal “ruler” model: each provider has strengths. A **router** can use a small, cheap model such as GPT-4o-mini or Llama 3 8B to classify intent. A simple greeting can be answered by the cheap model; a complex request such as “write a React application” can be routed to Claude 3.5.

A four-stage research pipeline is given:

1. Perplexity/Search finds five recent quantum-ML papers, URLs, and summaries.
2. Claude reads PDFs using long context and extracts mathematics into LaTeX.
3. GPT-4o turns the analysis into a readable article with analogies.
4. Gemini Vision interprets attached charts and describes trends.

Provider and market slides are time-sensitive and are collected in [17-ai-news-and-industry-context.md](17-ai-news-and-industry-context.md).

## Prompt chain versus agent

| Prompt/chain | Agent |
|---|---|
| Linear process A → B → C | Cyclic process. |
| Deterministic if temperature is 0 | Has a goal but finds its own path. |
| Fixed sequence | Uses observations to decide whether another action is needed. |

The **ReAct loop** is:

```text
Thought -> Action -> Observation -> Thought
```

![ReAct agent loop](img/react-loop.svg)

Thought determines what must be done; Action calls a tool such as Google Search or Python Calculator; Observation is the tool result; the loop repeats until the goal is sufficiently achieved.

Agent components are:

- **Profile/persona:** for example, senior analyst.
- **Memory:** short-term chat history and long-term vector database/RAG.
- **Tools:** `search_internet()`, `read_file()`, `execute_python()`.
- **Planning:** decompose tasks into steps, potentially using CoT.

## Multi-agent patterns and risks

Specialization can be better than one general agent. Frameworks named in the slides:

- **CrewAI:** role-playing agents; a manager delegates tasks.
- **LangGraph:** a state machine with defined states and transitions.
- **MetaGPT:** a simulated software company: Product Manager → Architect → Engineer → QA.
- **CrewAI software team:** Product Manager creates a specification; Tech Lead designs file structure and technologies; Developer writes code; Code Reviewer checks it and returns it to the Developer if defective, creating a feedback loop.

Agent risks include infinite loops, hallucinated tools or parameters, and destructive actions such as `delete_file()` or `send_email()`. **Human-in-the-loop (HITL)** approval is the stated mitigation for critical actions.

## Advanced recommendations and prompt-library engineering

The slides give ten recommendations:

1. Version prompts in Git; a prompt is code.
2. Separate data from instructions using XML tags such as `<data>...</data>` to mitigate prompt injection.
3. Enforce machine-readable JSON/XML structure.
4. Test with evals and a “Golden Dataset”; measure accuracy when prompts change.
5. Put rules in System and the task in User.
6. Put important instructions at the end of long contexts (“Needle in Haystack”).
7. Prefer three small prompts over one giant “God Prompt”.
8. Use negative constraints, such as “Do not apologize” or “Do not explain”.
9. Use temperature 0.0 for code/facts and 0.7+ for brainstorming.
10. Require HITL before agent actions.

A prompt repository is organized as:

```text
prompts/
├── system/
│   └── reviewer.md
├── agents/
│   └── coder.md
└── README.md
```

Organize by system role, domain, and version; use Markdown with separate XML input tags; version templates through Git tags and pull requests; CI can run `pytest evals/` and `python eval.py` to track quality/evals automatically.

Further-study references named in the lecture include *Attention Is All You Need* (2017), *Chain-of-Thought Prompting Elicits Reasoning in Large Language Models* (2022), OpenAI Cookbook, Anthropic Prompt Engineering Guide/resources/tutorial, `Skills.google`, Antonio Gulli's *Agentic Design Patterns*, and LangChain/LangSmith for tracing.

The ReAct/handoff laboratory and its analytical questions are in [09-multi-agent-systems.md](09-multi-agent-systems.md); foundational prompt components are in [02-prompt-engineering-foundations.md](02-prompt-engineering-foundations.md).

## Prompt-library template

The lecture displays this template:

```markdown
# Role: Code Reviewer
## Instructions
Review code inside: <code>{{INPUT}}</code>
## Rules
- Focus on safety
```

### Further lecture details

- Stanford: mode collapse leaves rich, diverse **pretrained knowledge intact**, which verbalized sampling accesses.
- The high-resolution-objective example includes a **“guaranteed result”**; Reviewer #2 helps improve argumentation before publication.
