# 02 — Advanced prompt engineering and agentic patterns

## Alignment and diversity

### RLHF & mode collapse

- **What is RLHF?** *Reinforcement Learning from Human Feedback* — humans rate model replies so the AI learns to give safe, helpful answers.
- **The catch (mode collapse):** humans tend to upvote **familiar, predictable** answers (*typicality bias*).
  - So the model stops taking creative risks and keeps giving the **same safe, stereotypical answer** over and over.
  - Its creative knowledge isn't erased — it's just pushed down behind that one safe default.
- **Simple example:** ask *"Tell me a joke about coffee"* 10 times → you get almost the same safe joke every time.

### Verbalized Sampling (VS)

- **The fix (no retraining):** instead of asking for *one* answer, ask for **several answers with their probabilities** (e.g., *"Give me 5 jokes and estimate each probability"*).
- **Why it works:** listing options + probabilities pulls out the diverse ideas the model still knows instead of repeating only #1.
- **Reported gains:** **1.6–2.1×** more diversity and ~**66.8%** recovered creativity (variants: VS-CoT, VS-Multi).

![Mode collapse vs Verbalized Sampling](img/mode-collapse-vs-vs.svg)

![Verbalized Sampling variants](img/vs-variants.svg)

## Five advanced prompt strategies

Five **independent** tricks for fixing generic answers — pick the one that fits your problem (no need to use all five together):

1. **Constraint stacking:** **Layer several strict rules at once** when an answer feels *too shallow or generic*, so the model cannot take lazy shortcuts:

    For example, ask it to:

    - rewrite a paragraph at 5th-grade readability,
    - include 2 senior-engineer insights,
    - add new info in every sentence,
    - and end with 1 clear takeaway.

2. **Reversal prompts:** Use this when you want *sharper, less fluffy explanations* by triggering **self-critique through contrast**:

    1. Ask for the *worst possible* explanation of vector embeddings first.
    2. Then have it *rewrite it well* and **explain exactly what changed and why**.

3. **Perspective swap:** Use this when an answer feels *one-sided or stuck in tunnel vision*:

    Have the model critique a marketing funnel as:

    - a behavioral psychologist,
    - a data analyst,
    - and a CMO (Chief Marketing Officer).

    Eventually merge all three views into one action plan.

4. **Scaffolding:** Use this when a task is *too big to solve well in one jump*, so the model **plans before building**:

    Tell it to:

    1. **list the steps** for a SaaS onboarding system,
    2. **identify key decisions** for each step,
    3. and **only then build** the final system **from that plan**.

5. **High-resolution objective:** Use this when the model keeps *guessing* what you want because your goal is **too vague**.

    Spell out exact:

    - audience,
    - context,
    - deliverables,
    - and limits.

    E.g., a landing-page hero for mid-level fintech PMs who failed with 3 tools, including promise, proof, mechanism, and CTA (call to action), in max 38 words.

![Five advanced prompt strategies](img/five-prompt-strategies.svg)

## Role-based patterns

- **Software developer — Refactorer:**

  - Input is old, poorly readable legacy code.
  - Instructions improve:

    1. cleanliness and performance,
    2. preserve the public API,
    3. and add Python type hints.

  - Output includes code and a change log explaining what and why changed.

- **Test-first generator / TDD (Test-Driven Development):**

  - Generate Pytest unit tests first, including edge cases from a specification, and in a new prompt generate code that passes them.
  - Separating test and code generation reduces the chance that the model bends tests to fit its own faulty implementation.

- **QA — Fuzzer:**

  - Generate 20 inputs that could break a web form with `Name` and `Age`, including:
  
    - SQL injection,
    - XSS (cross-site scripting),
    - integer overflow,
    - emoji,
    - and empty values.

- **QA — Edge Case Detector:** analyze business logic for failures involving:

  - concurrency,
  - network outages,
  - and invalid dates.

- **Researcher — Reviewer #2:** act as a critical academic reviewer.

    Find:

    - logical leaps,
    - unsupported claims,
    - and stylistic defects

    Eventually identify the reasons for rejection.

![Role-based prompting patterns](img/role-based-patterns.svg)

## Models, routing, and pipelines

There is no single universal “ruler” model: each provider has strengths. A **router** can use a small, cheap model such as GPT-4o-mini or Llama 3 8B to classify intent. A simple greeting can be answered by the cheap model; a complex request such as “write a React application” can be routed to Claude 3.5.

A four-stage research pipeline is given:

1. Perplexity/Search finds five recent quantum-ML papers, URLs, and summaries.
2. Claude reads PDFs using long context and extracts mathematics into LaTeX.
3. GPT-4o turns the analysis into a readable article with analogies.
4. Gemini Vision interprets attached charts and describes trends.

![Model routing and multi-model pipeline](img/model-routing-pipeline.svg)

*(Time-sensitive provider and market notes were removed per user request.)*

## Prompt chain versus agent

| Prompt/chain | Agent |
|---|---|
| Linear process A → B → C | Cyclic process. |
| Deterministic if temperature is 0 | Has a goal but finds its own path. |
| Fixed sequence | Uses observations to decide whether another action is needed. |

![Prompt chain vs Agent](img/prompt-chain-vs-agent.svg)

The **ReAct loop** is:

```text
Thought -> Action -> Observation -> Thought
```

![ReAct agent loop](img/react-loop.svg)

Thought determines what must be done; Action calls a tool such as Google Search or Python Calculator; Observation is the tool result; the loop repeats until the goal is sufficiently achieved.

Agent components are:

- **Profile/persona:** for example, senior analyst.
- **Memory:** short-term chat history and long-term vector database / RAG (Retrieval-Augmented Generation).
- **Tools:** `search_internet()`, `read_file()`, `execute_python()`.
- **Planning:** decompose tasks into steps, potentially using CoT.

## Multi-agent patterns and risks

Specialization can be better than one general agent. Named frameworks:

- **CrewAI:** role-playing agents; a manager delegates tasks.
- **LangGraph:** a state machine with defined states and transitions.
- **MetaGPT:** a simulated software company: Product Manager → Architect → Engineer → QA.
- **CrewAI software team:** Product Manager creates a specification; Tech Lead designs file structure and technologies; Developer writes code; Code Reviewer checks it and returns it to the Developer if defective, creating a feedback loop.

Agent risks include infinite loops, hallucinated tools or parameters, and destructive actions such as `delete_file()` or `send_email()`. **Human-in-the-loop (HITL)** approval is the stated mitigation for critical actions.

![Multi-agent software team and HITL gate](img/multi-agent-team.svg)

## Advanced recommendations and prompt-library engineering

Ten recommendations:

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

Multi-agent systems are covered in [08-multi-agent-systems.md](08-multi-agent-systems.md); foundational prompt components are in [01-prompt-engineering-foundations.md](01-prompt-engineering-foundations.md).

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

## Test-me Questions

### Getting better answers

1. How can typicality bias during RLHF lead to mode collapse? What happens to the model’s creative knowledge?
2. How would you use Verbalized Sampling to get more varied jokes? What gains does the lecture report?
3. Which of the five advanced strategies fits each problem below? Give a one-line prompt for each.
   - The answer is generic, even though the task is clear.
   - The explanation is vague and needs a critical rewrite.
   - The analysis considers only one viewpoint.
   - The task needs a plan before implementation.
   - The model keeps guessing the audience and deliverables.
4. What should a refactorer preserve and return? Why generate tests before implementation in a test-first workflow?
5. How do a fuzzer and an edge case detector differ? What would Reviewer #2 look for in a paper?

### Models and agents

6. How would a router handle a greeting and a request to build an app? How does routing differ from the four-stage research pipeline?
7. What does each model do in that pipeline, from finding papers to interpreting charts?
8. When can an agent change its next step? How does a fixed prompt chain handle the same task?
9. Walk through one ReAct loop using a calculator. How does the observation affect the next decision?
10. What do profile, short-term and long-term memory, tools and planning each contribute to an agent?
11. How do CrewAI, LangGraph and MetaGPT organize work? In the software team, who handles a failed code review?
12. How can an agent get stuck or invent a tool call? Which actions should require human approval?

### Maintaining a prompt library

13. How would you structure a reusable reviewer prompt? Where do the rules, task, input data and output format belong?
14. How would you adjust temperature for factual work and brainstorming? When would you use a negative constraint or split a prompt into smaller steps?
15. How would you organize and version a prompt library? How can a Golden Dataset and automated evaluations show whether a change improved accuracy?

---

## Sources

- `class/2026_Lekce_02_Pokrocile_techniky.pdf`
