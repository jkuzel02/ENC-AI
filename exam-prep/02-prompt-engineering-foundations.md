# 02 — Prompt-engineering foundations

Source: `class/Lekce_01_-_Prompt_Engineering.pdf` (especially slides “Pokročilý Prompt Engineering”, “Anatomie Promptu”, “Pod kapotou”, “Strategie Usuzování”, “Halucinace”, and “Optimalizace”).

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

- **Persona/role:** “You are a physiotherapist specializing in post-ACL recovery.”
- **Context/state:** “The patient is a 30-year-old man, four weeks after ACL surgery, with a sedentary job.”
- **Instruction/task:** “Create a mobility-focused weekly training plan.”
- **Constraints:** “No jumps or deep squats; keep each session to 20 minutes.”
- **Output format:** “Return a Markdown table with columns Day, Exercise, Repetitions, and Note.”

If few-shot examples are used, include one patient input and its expected table. The displayed reference solution omits the requested few-shot component; that is a source limitation, not a requirement for a good prompt.

## Under the hood

### Tokenization and attention

- A token is not necessarily a word. The model receives token/vector IDs rather than seeing the original word directly. Numeric text can be split into several tokens.
- The slide's claim that a model would “wrongly” say `9.11 > 9.9` is itself mathematically incorrect: that inequality is true. Tokenization alone does not establish the claimed error.
- Transformers do not process text strictly linearly. Self-attention lets each token weight the relevance of other context tokens. Standard self-attention has quadratic computational cost in context length, contributing to limited context windows.

### API roles

- **System message:** invariant instructions establishing conversation rules; the slides describe it as having highest weight.
- **User message:** variable user input.
- **Assistant message:** previous model output for history, or a prefill used to steer the beginning of a response.

## Reasoning strategies

| Strategy | Principle | Appropriate use |
|---|---|---|
| Zero-shot | Relies on knowledge learned during training. | General knowledge and creative writing. |
| Few-shot / in-context learning | Supplies examples directly in the prompt. | Specific formatting, domain language, and classification. |

For models such as Claude or GPT, 1–3 examples may suffice; too many examples can overfit the example format.

**Chain-of-Thought (CoT)** requires intermediate reasoning before the final answer. Because generation is sequential, intermediate tokens provide computational space rather than immediately emitting a result. Zero-shot CoT uses a phrase such as “Let's think step by step”; manual CoT demonstrates the solution process in examples. The Roger ball example shows why an intermediate calculation can prevent an incorrect direct answer.

**Tree-of-Thought (ToT)** generates several possible next steps, evaluates branches through self-evaluation or an external script, selects the best branch, and supports planning and backtracking. It is intended for complex coding, strategic planning, and creative scenarios.

**Prompt decomposition/chaining** splits an overly complex task into smaller prompts. For example: extract key facts → check them against the source → write a summary from the checked output. This reduces the cognitive load of any single generation step.

## Hallucinations

A hallucination is factually incorrect, confidently phrased information unsupported by the input context or training data. The slides explain that models are trained to maximize token probability, not explicitly truth; fluency is optimized rather than guaranteed factual accuracy. Missing information, high temperature, and excessively long generated sequences can trigger it.

Mitigations are partial, not guarantees:

1. **Grounding:** answer only from supplied text, such as `<CONTEXT>`, and prohibit external knowledge.
2. **Lower temperature:** approximately 0.0–0.2 for factual, logical, and coding tasks.
3. **Self-correction:** use a second prompt or agent to check support; return `NEPODLOŽENO` when support is absent.
4. **Citations:** require sources in RAG systems.

## Token economics, context, latency, and caching

- Input tokens are usually 3–10× cheaper than output tokens in the slides. Save cost by keeping instructions concise without losing clarity, limiting output with `max_tokens`, and using links instead of copied text when web/RAG access is available.
- Context-window values printed in the slides are model/version-specific, not universal current limits: GPT-4o 128k, Claude 3.5 200k, Gemini 1.5 1M–2M.
- Primacy and recency effects favor instructions at the beginning and end. The slides recommend key data early and repeating the key instruction at the end.
- **TTFT** is time to first token; total generation time is the complete generation duration.
- Prompt caching for repeated large contexts, such as an entire book, is named for Anthropic and DeepSeek. The slides claim savings up to 90% cost and 80% latency; these are slide claims, not universal guarantees.

The “Clinic” exercise asks students to find three errors in a medical-summarization prompt and discuss hallucination prevention, but the prompt to analyze is absent from the extracted text. No specific errors can be recovered from that source.

Advanced strategies, agents, and the laboratory's formal sampling experiments are covered in [03-advanced-prompt-engineering-and-agents.md](03-advanced-prompt-engineering-and-agents.md) and [10-prompt-sampling-lab.md](10-prompt-sampling-lab.md).

## Worked examples and reference context

- **CoT example:** Roger starts with 5 balls, loses 2 (`5−2=3`), buys 2 cans containing 3 balls each (`2×3=6`), and finishes with `3+6=9`. The direct-answer error is answering 6 instead of 9.
- **Training-plan reference context:** a 30-year-old man, four weeks after ACL surgery, with a sedentary job. The required Markdown columns are **Day, Exercise, Repetitions, and Note**.

### Further lecture details

- Tokenization vector-ID example: `[4521, 12, 99]`.
