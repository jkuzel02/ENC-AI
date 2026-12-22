# 10 — Prompt sampling and structured-reasoning laboratory

## Softmax, logits, temperature, and nucleus sampling

For vocabulary token `i`, previous tokens `w_(<t)`, and raw logits `z_i`:


```text
P(w_t=i∣ w_(<t))=(exp(z_i/T))/(Σ(j) exp(z_j/T)).
```


A **logit** is an unnormalized real-valued score for each vocabulary token before conversion to probabilities. Temperature rescales logits; it does not change model weights or stored knowledge.

- As `T→0`, the distribution concentrates at `arg max_i z_i`, approaching greedy/deterministic decoding.
- As `T→∞`, the distribution approaches uniformity across vocabulary `V`; token entropy and output variability increase, including hallucination risk.

**Top-p / nucleus sampling** dynamically restricts token candidates to the most probable tokens whose cumulative probability reaches threshold `p`. For example, `p=0.9` means 90% probability mass. The engineering recommendation is to change either temperature **or** Top-p, not both simultaneously: low temperature sharply restricts the distribution before Top-p, making their interaction harder to predict.

| T | Top-p | Intended use | Theoretical behavior | Main risk |
|---:|---:|---|---|---|
| 0.0 | 1.0 | Deterministic code, math, extraction | Greedy argmax; zero entropy | Repeated-token loops. |
| 0.2 | 0.95 | Extraction and refactoring | Low variance | Little alternative creativity. |
| 0.7 | 0.90 | General assistance/conversation | Medium variance; coherence versus lexical diversity | Occasional JSON-format deviations. |
| 1.2 | 0.85 | Creative work and boundary testing | High variance; flattened logit differences and tail sampling | Invalid syntax, hallucination, broken structure. |

![Temperature and sampling](img/temperature-sampling.svg)

## Task 1 — Structured extraction prompt

The initial task is to extract technical requirements, risks, and deadlines from a project document into JSON without adding unsupported information. The vague prompt is refactored using XML/Markdown, system/user separation, a persona, exact output format, and negative constraints.

The reference optimized prompt defines an experienced system architect and technical auditor persona, isolates input in `<input_document>`, and requires these top-level keys:

- `technical_requirements`: array of concrete engineering assumptions;
- `identified_risks`: array of strings summarizing operational/technical risks;
- `deadlines`: array of objects `{"milestone": "string", "date_iso": "YYYY-MM-DD or null"}`.

It prohibits inferring data not explicitly stated, requires valid JSON only, prohibits Markdown code fences, and prohibits introductory or closing conversational text.

The experiment runs original and refactored prompts through API interfaces such as Claude, GPT-4o, Gemini, or Grok at `T=0.2`, five repetitions, and records output-format validation success. It also asks to compare consistency over repetitions and explain how explicit XML boundaries can reduce unintended execution of instructions embedded in data—prompt injection.

## Task 2 — Temperature experiment and defective binary search

Two task types are distinguished:

- **A:** deterministic correction of logical/syntactic algorithm errors;
- **B:** generation of nontrivial graph-algorithm boundary test inputs.

The supplied binary-search code has three defects:

```python
low, high = 0, len(arr)       # high can be len(arr), out of range
low = mid                     # may fail to advance
high = mid                    # may fail to advance
```

The required corrections are:

```python
low, high = 0, len(arr) - 1
# ...
low = mid + 1
# ...
high = mid - 1
```

The array must be sorted. These changes prevent out-of-range access and non-advancing searches.

Measurements are:

1. Run Task A at `T=0.0,0.2,0.7,1.2`, five repetitions each, and compute **Exact Match (EM)**: proportion of outputs exactly matching the expected result.
2. Run Task B at `T=0.0` versus `T=0.8`, and compute lexical diversity:


```text
Distinct-2=(unique bigrams)/(total bigrams).
```


The Python API wrapper in the source is intentionally only a skeleton; students must adapt calls to their selected provider.

## Task 3 — Few-shot calibration and bias

The classification task assigns code-review comments to exactly one of `APPROVED`, `CHANGES_REQUESTED`, or `COMMENT`.

The biased initial prompt has three demonstrations, all `APPROVED`, while the query concerns a potential stack overflow suggesting a change request. This creates a risk of **majority-label bias**.

The calibrated prompt includes one balanced example per class. Each example contains review, intermediate thought, and label:

- positive approval → `APPROVED`;
- critical recursion/stack-overflow defect → `CHANGES_REQUESTED`;
- nonblocking HashSet architecture suggestion → `COMMENT`.

The target review requests a docstring for pointer arithmetic; its expected label is not explicitly printed, although the example logic suggests `COMMENT`.

Evaluation consists of running the unoptimized prompt on ten ambiguous code-review comments and measuring accuracy, running the calibrated prompt on the same cases, reversing the order of few-shot examples, and checking whether output distribution changes—revealing order/**recency bias**. The required final artifact is confusion matrices before and after calibration.

## Task 4 — CoT/scratchpad and RBAC

The comparison is:

```text
Direct prompting:
Input -> Model direct generation -> Final answer
High risk of calculation errors

CoT / Scratchpad:
Input -> Step-by-step <scratchpad> -> Verification -> Final answer
```

The RBAC scenario has user `Dev_04` with role `Developer`, requesting `DB_DROP_TABLE` on `Prod_Database`. Rules are Admin: full rights; Developer: write on Staging and read-only on Prod if `Emergency_Override` is not active; Auditor: read-only everywhere. The active flag is `Emergency_Override`.

Required analysis lists active roles, evaluates applicable rules and conditional flags, formulates intermediate logical deductions, and returns only `ALLOWED` or `DENIED` with a one-sentence formal justification.

**Source ambiguity:** the active override cancels the stated read-only condition but does not explicitly grant `DROP_TABLE`. A safe audit reading is therefore `DENIED` or “policy under-specified”; it should not infer full privileges merely because the read-only restriction disappears.

The experiment runs direct answering versus `<scratchpad>` on five complex RBAC queries, including negative constraints and double negation, and measures accuracy alongside additional latency and token cost.

## Provider recommendations and required outputs

| Source | Recommendation |
|---|---|
| Stanford CS221 | Evaluate on test sets with EM/F1; inspect class distributions in few-shot examples. |
| MIT CSAIL | Decompose tasks into modular pipelines; use strict input/output semantic schemas. |
| Google Research | System instructions for invariant rules; `T=0.0` for JSON/SQL. |
| Anthropic | XML-delimited inputs; output prefilling to enforce syntax. |
| OpenAI | Scratchpad blocks for intermediate reasoning; change only one sampling parameter at a time. |

The required Markdown submission contains: (1) refactored prompt and JSON-validation success rate; (2) temperature dependence of EM and Distinct-2; (3) confusion matrices before/after few-shot calibration; and (4) direct-answer versus scratchpad accuracy comparison.

## Seminar provenance and timing

- The theory section lists **benchmark stability** as a Stanford CS221/MIT CSAIL evaluation goal. Task 4 attributes Chain-of-Thought/Scratchpad to **Google DeepMind, OpenAI, and Anthropic**.
- Suggested timings: theory **10 minutes**; Tasks 1–4: **15, 20, 15, and 20 minutes**; submission/output conditions: **10 minutes**.

### Additional experiment details

- Tasks 2–3 include the `T=0.1` example, biased few-shot query `n>10000`, and calibrated recursion example `n>1000`.

---

## Sources

- `class/Seminar_3_(Lab_notebook).md` and `class/Seminar_3_(Lab_notebook).pdf`. The Markdown and PDF contain the same seminar material; this note consolidates them.
