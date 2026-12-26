# 01 — Prompt-engineering foundations

## From chatting to engineering

A naive approach treats an LLM as a person in a conversation: “Napiš mi něco o Pythonu.” An engineering approach treats a prompt like a function call with parameters:

```text
input data + instruction logic + constraints -> structured output (for example JSON)
```

Prompt engineering is not a search for magic words. It is the systematic design of input for a nondeterministic system to maximize the probability of the desired output.

## Six prompt components

| Component | Purpose |
|---|---|
| Persona/role | Specifies who the model should act as and narrows the plausible response space. |
| Context/state | Supplies input data, history, and knowledge. |
| Instruction/task | States the exact action with clear verbs. |
| Constraints | States what must not be done; these can be as important as the task. |
| Examples/few-shot | Demonstrates input → output mappings for in-context learning. |
| Output format | Requires a syntax such as JSON, Markdown, or XML. |

![Prompt components](img/prompt-anatomy.svg)

For example, a concrete version of “Udělej review tohoto kódu” would contain:

- **Persona/role:** “You are a senior Java developer specializing in application security.”
- **Context/state:** “Review the following Java code, including its imports and related classes: `<code>{{INPUT}}</code>`.”
- **Instruction/task:** “Identify security vulnerabilities such as SQL injection, unsafe deserialization, and broken access control.”
- **Constraints:** “Do **NOT** comment on formatting, naming, or general style. Report only security issues.”
- **Output format:** “Return a JSON array of objects with `severity` (`low`, `medium`, or `high`) and `line` (the integer line number), for example `[{"severity":"high","line":42}]`.”

For editing, a vague request such as “improve this text” is not enough. Specify the audience, the desired change, what must remain unchanged, and the required output format. For example:

> “Rewrite the following customer message for a formal business audience. Preserve all facts and the original meaning, correct grammar, make it concise, and return only the revised message: `<message>{{INPUT}}</message>`.”

This makes the result checkable: meaning, tone, grammar, and format can be evaluated separately.

The vague prompt “Vytvoř tréninkový plán” does not define the patient, the task, or the output. A concrete prompt-engineering version would be:

- **Persona/role:** “You are a physiotherapist specializing in post-ACL (anterior cruciate ligament) recovery.”
- **Context/state:** “The patient is a 30-year-old man, four weeks after ACL surgery, with a sedentary job.”
- **Instruction/task:** “Create a mobility-focused weekly training plan.”
- **Constraints:** “No jumps or deep squats; keep each session to 20 minutes.”
- **Output format:** “Return a Markdown table with columns Day, Exercise, Repetitions, and Note.”

If few-shot examples are used, include one patient input and its expected table.

## Under the hood

### Tokenization and attention

#### Tokenization

- **Token ≠ word.** The model does not see raw text such as `"jablko"`; it sees a vector of numeric token IDs, e.g. `[4521, 12, 99]`.
- **Numbers and code:** `9.11` may be tokenized as `9`, `.`, `11` and `9.9` as `9`, `.`, `9`. Because of that, models often **wrongly** claim `9.11 > 9.9` (comparing `11 > 9`).
- *Mathematical clarification:* as decimal numbers, **`9.11 < 9.9`** (`9.9 = 9.90`). Splitting numbers into separate tokens causes models to make this comparison error.

#### Self-attention

- In the Transformer architecture (Vaswani et al., 2017), the model does **not** read text linearly like a human.
- **Self-attention:** instead of processing each token in isolation, every token is compared against all other tokens in the context to decide how much information to borrow from each one.
- Formula:

```text
Attention(Q, K, V) = softmax(Q Kᵀ / √dₖ) V
```

- *How to read the formula:*
  - **Three vectors per token:**
    - **Query (`Q`)** — what the token is looking for
    - **Key (`K`)** — what the token advertises about itself
    - **Value (`V`)** — the information it passes along
  - **Steps:**
    1. **`Q Kᵀ`** — matrix multiplication of `Q` (`n × dₖ`) and transposed `Kᵀ` (`dₖ × n`).
       - `n` — number of tokens in the context
       - `dₖ` — length (dimension) of each Query/Key vector
       - Flipping `K` makes the inner dimensions match.
       - Produces an `n × n` grid of dot products (`qᵢ · kⱼ`) scoring how well token `i`'s Query matches token `j`'s Key.
    2. **`/ √dₖ` and `softmax`** — scales the scores down so they stay numerically stable, then turns each row into weights between `0` and `1` that sum to `1`.
    3. **`× V`** — combines the Value vectors using those weights, so each token mixes in the most relevant context.
       - Example: in *"The dog chased the ball because **it** was red"*, `it` gives high weight to `ball`.

    ![Self-attention step by step](img/tokenization-attention.svg)

- **Note on the diagram:**
  - The numbers in `Q` and `Kᵀ` are **made-up toy values** picked so you can verify the dot products by hand. In a real Transformer, `Q`, `K`, and `V` are computed by multiplying the token embeddings `X` by **learned weight matrices** (`W_Q`, `W_K`, `W_V`) adjusted during training.
  - Only 4 selected tokens (`dog`, `chased`, `ball`, `it`) are shown so the `4 × 4` example stays readable.
    - **In LLMs / Transformers:** articles and other words (`"The"`, `"the"`, `"because"`, `"was"`, `"red"`) are **kept** during tokenization and vectorization; self-attention simply assigns them low weight when they are not relevant.
    - **In classical NLP** (Natural Language Processing — e.g., Bag-of-Words, TF-IDF = Term Frequency–Inverse Document Frequency): common words like `"the"` are often removed beforehand as **stop words**.

- Because every token is compared with every other token, standard Transformers have **quadratic computational cost `O(n²)`** in context length, which is why the context window is limited.
- Transformers are flagged for deeper coverage as a separate topic.
  > In decoder-only models, causal masking prevents a token from attending to future tokens. For practical context-window and placement advice (*Lost in the Middle*), see [Token economics, context, latency, and caching](#token-economics-context-latency-and-caching) below.

### API roles

API roles separate the instructions and history supplied to the model; they are not simply three interchangeable text boxes.

- **System message:** establishes invariant behavior, role, and constraints. It has highest weight, but should still be treated as instructions that can conflict with other instructions rather than as a guarantee of safety.
- **User message:** supplies the current task, input data, and user-specific context.
- **Assistant message:** contains previous model output for conversation history, or a **prefill** that steers the beginning of the next response.

Because the API is **stateless**, every request sends the full message list:
- **In a chat app (e.g., ChatGPT):** the provider injects a hidden `System` message behind the scenes, then resends the prior `User`/`Assistant` turns and your new `User` message together.
- **In the API directly:** you supply the `System` message yourself to set the role, rules, and constraints.

A useful design separates instructions from data using explicit delimiters such as `<instructions>...</instructions>` and `<data>...</data>`. This reduces, but does not eliminate, prompt-injection risk: untrusted text inside data must never be treated as a new system instruction. Role labels also do not make a model truthful; they only shape the context and behavior.

![API message roles](img/api-roles.svg)

## Reasoning strategies

| Strategy | Principle | Appropriate use |
|---|---|---|
| Zero-shot | Relies on knowledge learned during training. | General knowledge and creative writing. |
| Few-shot / in-context learning | Supplies examples directly in the prompt. | Specific formatting, domain language, and classification. |

For models such as Claude or GPT, 1–3 examples may suffice; too many examples can overfit the example format.

![Zero-shot vs Few-shot](img/zero-vs-few-shot.svg)

### Chain-of-Thought (CoT)

- **Core idea:** make the model write out intermediate steps *before* giving the final answer (one linear path).
- **Why it helps:** the model generates one token at a time, so writing steps gives it extra “working space” instead of guessing the final answer in one jump.
- **Two ways to trigger it:**
  - **Zero-shot CoT:** add a phrase like *“Let's think step by step.”*
  - **Manual CoT:** include few-shot examples that show the full reasoning process, not just the final answer.
- **Quick example:** Roger has 5 balls, loses 2, then buys 2 cans of 3 balls each. Jumping straight to an answer can wrongly give `6`; writing steps (`5 − 2 = 3`, `2 × 3 = 6`, `3 + 6 = 9`) gets `9`.

### Tree-of-Thought (ToT)

- **Core idea:** instead of following one path, explore **several** possible next steps like branches of a tree.
- **How it works:**
  1. Generate multiple candidate next steps.
  2. Evaluate each branch (self-evaluation by the model or an external script).
  3. Pick the best branch — and **backtrack** if a branch looks wrong.
- **Best for:** complex coding, strategic planning, and creative scenarios where the first idea may fail.

![Chain-of-Thought vs Tree-of-Thought](img/cot-vs-tot.svg)

### Prompt decomposition vs chaining

They are closely related, **not** identical:
- **Decomposition** is the *design* step: splitting one complex task into smaller subtasks.
- **Chaining** is the *execution* step: running those subtasks as separate prompts, passing the output of one into the next (for example: extract key facts → check them against the source → write a summary from the checked output).

This reduces the cognitive load of any single generation step.

![Prompt decomposition and chaining](img/prompt-decomposition.svg)

## Hallucinations

A **hallucination** is a factually incorrect or fabricated claim presented with confidence — information that is **not grounded in the provided context or verifiable facts**, even though it sounds fluent and plausible. Models are trained to predict the most probable next token, not to verify truth; fluency is optimized rather than factual accuracy. Missing context, high temperature, and excessively long generated sequences increase the risk.

Mitigations are partial, not guarantees:

1. **Grounding:** answer only from supplied text, such as `<CONTEXT>`, and prohibit external knowledge.
2. **Lower temperature:** approximately 0.0–0.2 for factual, logical, and coding tasks.
3. **Self-correction:** use a second prompt or agent to check support; return `UNSUPPORTED` when support is absent.
4. **Citations:** require sources in RAG (Retrieval-Augmented Generation) systems.

![Hallucination vs grounded answer](img/hallucinations.svg)

## Token economics, context, latency, and caching

- Input tokens are usually 3–10× cheaper than output tokens. Save cost by keeping instructions concise without losing clarity, limiting output with `max_tokens`, and using links instead of copied text when web/RAG access is available.
- **Context windows & API pricing (as of 2026-12-22, outside `class/`):** per **1M tokens**:

    | Provider & model | Context window | Input / 1M | Output / 1M | Output speed (approx.) | Typical TTFT (time to first token) | Notes |
    |---|---|---|---|---|---|---|
    | **OpenAI** `gpt-6.3-astra` | 1.05M | $8.00 | $40.00 | ~50+ tok/s | high (50–140s+ on max reasoning) | Short rate ≤272k input; long context doubles rate. |
    | **OpenAI** `gpt-6.2-sol` | 1.05M | $2.00 | $10.00 | ~50–77 tok/s | ~1.0–4.8 s (higher w/ high effort) | Balanced flagship; Batch API −50%. |
    | **OpenAI** `gpt-6.1-terra` | 1.05M | $1.00 | $5.00 | faster than Sol | low–medium (effort-dependent) | Fast visual / computer use. |
    | **OpenAI** `gpt-6-luna` | 1.05M | $0.10 | $0.50 | high throughput | sub-second to ~1–2 s | High-volume automation. |
    | **Anthropic** `claude-fable-5-2` | 1M | $8.00 | $40.00 | ~50–120 tok/s | high on long reasoning | Top reasoning & long-horizon agents. |
    | **Anthropic** `claude-opus-5-6` | 1M | $4.00 | $20.00 | ~50–120 tok/s | high (50–140s+ on max reasoning) | Long-running agentic coding. |
    | **Anthropic** `claude-sonnet-5-6` | 1M | $2.00 | $10.00 | ~67+ tok/s | ~4.0–4.6 s (low effort; higher on max) | Everyday balance; Batch API −50%. |
    | **Anthropic** `claude-haiku-5-5` | 1M | $0.10 (≤100k) | $0.50–$5.00 | high throughput | low (interactive) | High-volume / latency-sensitive. |
    | **Google** Gemini 4 Carbon / Neon / 3.1 Pro | 1M+ | $2.00–$4.00 | $12.00–$20.00 | moderate–high | effort-dependent | Frontier reasoning; higher rate past 128k–200k. |
    | **Google** Gemini Flash (3.5 / 3.8 / 4 Hydrogen) | 1M | $0.75–$1.50 | $3.75–$7.50 | ~100–300+ tok/s | low (<1 s typical) | Flat pricing up to 1M context. |
    | **Google** Gemini 3.1 Flash-Lite | 1M | $0.25–$0.30 | $1.50–$2.50 | very high | sub-second typical | High-throughput extraction/tagging. |

  - Notice the pattern still holds: **output tokens cost ~5× input tokens** across almost all current tiers (and caching/batching cut repeat costs dramatically).
  - *Speed & TTFT caveat:* input processing speed isn't published as a fixed tok/s rate — it shows up as **TTFT**. Exact latency fluctuates heavily with load, prompt length, and **reasoning/thinking effort** (low vs max). Live benchmarks: [Artificial Analysis](https://artificialanalysis.ai/).
- Primacy and recency effects favor instructions at the beginning and end. Place key data early and repeat the key instruction at the end.
- **TTFT** is time to first token; total generation time is the complete generation duration.
- Prompt caching for repeated large contexts, such as an entire book, is named for Anthropic and DeepSeek, with claimed savings up to 90% cost and 80% latency (not universal guarantees).

![Token economics, context, latency, and caching](img/token-economics.svg)

## Test-me Questions

### Designing a prompt

1. Why is a prompt like a function call? What can you control when the model’s output is nondeterministic?
2. Turn “Review this code” into a prompt using all six components. What does each component contribute?
3. How would you make “Improve this text” specific enough to check the result? What should the model preserve?

### Tokens, attention and API roles

4. Why can a word contain several tokens? How could tokenization lead a model to compare `9.11` and `9.9` incorrectly?
5. What do the query, key and value vectors do? How does the model get them from token embeddings?
6. In `softmax(Q Kᵀ / √dₖ) V`, what does each step do? What do the rows and columns of the `n × n` score matrix represent?
7. Why does attention cost `O(n²)`? What does causal masking block? How does a Transformer handle common words like “the” compared with a bag-of-words model?
8. What belongs in System, User and Assistant messages? How does a stateless API carry a conversation forward, and what is a prefill?
9. Why separate instructions from data with tags? What risk remains when the data contains instructions?

### Reasoning and reliability

10. When would you use zero-shot or few-shot prompting? What can happen if you give too many examples?
11. How do you prompt for Chain-of-Thought with and without examples? Why might intermediate steps help with the ball-counting problem?
12. How does Tree-of-Thought evaluate branches and backtrack? When would that help?
13. For a fact-checked summary, which part is decomposition and which part is chaining?
14. What is a hallucination? What raises the risk, and how can grounding, temperature, a second check and citations help?

### Cost and context

15. Which tokens usually cost more? How would you reduce the bill for a long input and a verbose answer?
16. Where would you put key data and instructions in a long prompt to reduce the “Lost in the Middle” effect?
17. How does time to first token differ from total generation time? When can caching reduce cost and latency?

---

## Sources

- `class/Lekce_01_-_Prompt_Engineering.pdf`
  - “Pokročilý Prompt Engineering”
  - “Anatomie Promptu”
  - “Pod kapotou” (slides 20–21)
  - “Strategie Usuzování”
  - “Halucinace”
  - “Optimalizace”
