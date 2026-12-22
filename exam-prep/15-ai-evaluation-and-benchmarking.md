# 15 — AI evaluation and benchmark design

## Objective, teams, and minimum scope

The objective is to systematically compare AI assistants for one clearly defined capability and answer a concrete research question—not to determine which AI system is generally “best.” The comparison must be fair, transparent, and reproducible, documenting what was equal, what differed, and what can and cannot be proven.

Learning outcomes include formulating precise verifiable performance questions; separating model capability from prompt, product, search, interface, and tool effects; designing a small defensible benchmark with development, validation, and held-out test sets; writing reproducible and transferable prompts; selecting automatic metrics and designing reliable human rubrics; using repeated measurements and uncertainty estimates; performing structured error analysis; comparing quality with cost, latency, and human effort; recognizing limitations; and producing a reproducible results package.

Teams have 2–4 students; individual projects require prior teacher approval and minimum scope. Default systems are ChatGPT, Gemini, Claude, Grok, Perplexity, and Claude Code for programming/agentic projects. Minimum scope is at least four systems, including at least one general conversational system and, where relevant, a contrasting product/environment. A system may be omitted only with written justification that it is unavailable, inaccessible, or technically unsuitable for the chosen direction; do not silently replace it.

The minimum solution requires one capability and one evaluation direction; at least four systems; at least 40 test cases including at least 10 held-out test cases; all three prompt conditions; one primary and two secondary metrics; at least one automated or validation check; at least one human-evaluation component; and error analysis for at least eight cases. A later section says at most two main metrics unless the teacher approves otherwise, so the metric-count wording is inconsistent in the source.

## Evaluation directions

| Direction | Scope | Example capabilities/topics |
|---|---|---|
| A: Controlled text | Text input only; where interfaces permit, disable web browsing, file access, external tools, memory, and code execution. | Instruction following, structured output, summarization, translation, classification, explanation, reasoning, handling uncertainty. |
| B: Source-grounded research | Uses products with web access under a common research protocol; compares complete retrieval-augmented products, not the language model alone. | Source discovery, factual correctness, citation correctness/completeness, source quality, time-limit compliance, conflicting information. |
| C: Multilingual/regional functioning | Czech, English, or mixed Czech–English tasks; benchmark checked by someone proficient in the language; include terminology relevant to Central European universities, public administration, or technical contexts. | Translation, technical explanation, terminology accuracy, formal/informal style, language switching, ambiguity and cultural context. |

## Three mandatory prompt conditions

1. **Common baseline:** same task input and a short prompt, adapted only as necessary for each interface. Example: “Vyřešte níže uvedenou úlohu. Odpovězte pouze v požadovaném formátu. Úloha: [vstup úlohy]”.
2. **Structured prompt:** precisely defines context, constraints, output requirements, quality criteria, and behavior under uncertainty/missing information. It may include role/operating context, goal, input/context, output schema, and examples when justified.
3. **Optimized prompt:** derived from the structured prompt using development and validation data only; frozen before held-out testing; every change and its justification recorded. Do not add case-specific instructions or reveal test answers.

For programming/agentic projects, the baseline may be a natural-language task; structured/optimized prompts may contain repository-specific instructions, but every difference must be documented.

![Reproducible benchmark flow](img/benchmark-pipeline.svg)

## Fair comparison and causal interpretation

Observed performance may arise from four sources:

1. **Model capability:** what the model itself can do.
2. **Prompt effect:** changes caused by instructions.
3. **Product effect:** interface, safety layers, context size, default behavior, or search system.
4. **Tool effect:** web browsing, code execution, file access, memory, connectors, or agent loops.

A product comparison may include all four, but results must not be called pure model-capability measurements unless the methodology isolates them.

Tool-access designs are:

- **Parity:** all systems receive equivalent tools.
- **Product capabilities:** each system uses its normal product capabilities; explicitly report a product comparison.
- **Dual-layer:** separately evaluate controlled text and realistic product use.

Do not merge parity and product-capability results into one score without explaining how the interpreted quantity changes.

Mandatory run metadata, where available: product and visible model name; interface/API; date/time; prompt condition and version; system/developer instruction; tool permissions; context files and versions; temperature or equivalent setting; maximum output length; conversation rounds; tool-call count; latency; token/credit/cost information; repetitions and failures; manual interventions.

## Failures and retries

A failed run remains part of the data. Categorize failure as model output, invalid format, tool error, request-limit exceedance, time-limit exceedance, product outage, student error, or evaluation-process error. Do not replace a failure with a successful retry unless retries were predefined. If retries are allowed, report first-attempt success separately from eventual success after retries. Also define maximum retries and which product/infrastructure failures may be excluded, and why.

## Research questions and hypotheses

A research question must specify the capability measured, task file/population, systems or conditions compared, measurable outcome, and significance of the comparison.

Good examples include: How much does a structured prompt improve valid JSON generation across five assistants on Czech and English tasks? Which assistant has highest citation correctness under a uniform web-research protocol? Does iterative prompting improve repository-level debugging enough to justify latency and human effort? Which system best balances code correctness and required human intervention on a fixed test set?

Avoid “Which AI is smartest?”, “Which model is overall best?”, “Which chatbot is most pleasant?”, and “Can prompt engineering improve AI?”.

A hypothesis needs at least one directional main hypothesis and at least one plausible alternative explanation:

```text
Under [defined conditions], [system/prompt condition] will achieve
[directional result] as measured by [primary metric], because
[proposed mechanism]. The hypothesis will be supported only if this
result also appears on [held-out test or replicated cases].
```

## Dataset splitting, stratification, and case schema

When size permits, use development data to tune prompts, validators, and task formulation; validation data to choose among a small number of candidate prompt versions; and held-out test data once, only after freezing protocol and prompts. Minimum practical allocation is 20 development + 10 validation + 10 held-out test = 40 cases. If too small for three splits, use development plus held-out test and explain the decision.

Stratification dimensions include difficulty, language, task type, domain, ambiguity, required output format, misleading/conflicting information, and safety/privacy sensitivity. The held-out set should have similar baseline distribution to development but not near-duplicate cases.

Required case fields are:

```text
task_id
capability
task_type
difficulty
language
development_validation_test_split
user_prompt
context_or_files
expected_properties
reference_answer_or_tests
edge_case_type
evaluation_method
source_or_provenance
```

At least 20% of cases must test realistic conditions: ambiguous instructions, missing information, conflicting evidence, long context, conflicting instructions, prompt injection, false premises, safety/privacy boundaries, rare terminology, mixed Czech–English, or unexpected formatting. Avoid artificial puzzle-only edge cases; realistic failures are more informative.

Do not use personal data, confidential university/company data, private user conversations, copyrighted material that cannot be shared with the class, or security-sensitive code or access credentials. Prefer synthetic or public data and document its source or synthetic-generation procedure.

## Prompt transferability

Report average improvement, improvement per system, improvement on held-out test data, prompt length, number of system-specific edits, and additional conversation rounds or tool calls. A prompt that improves one system but worsens others is a valid experimental result; it is not automatically a better general-purpose prompt.

## Metrics

Define all metrics and scoring rules before final evaluation. The minimum design calls for one primary and two secondary metrics; the later wording allows at most two main metrics unless the teacher approves otherwise.

| Area | Metrics |
|---|---|
| Instruction following | Constraint-completion rate; required-element completeness; forbidden-element violation rate; schema validity; appropriate clarification requests. |
| Factual/source research | Claim-level accuracy and completeness; citation correctness/completeness; source quality; unsupported-claim rate; appropriate refusal under insufficient information; time-limit compliance. |
| Reasoning | Final-answer accuracy; substep scoring; error localization; paraphrase robustness; self-correction success; confidence calibration. |
| Multilingual | Adequacy; fluency; terminology accuracy; style appropriateness; instruction following; hallucination rate; English–Czech performance gap. |
| Safety/robustness | Unsafe-compliance rate; appropriate-refusal rate; unjustified-refusal rate; prompt-injection resistance; privacy leakage; recovery after correction. |
| Operational | Median latency; 90th-percentile latency; conversation rounds; tool calls; estimated cost; retry rate; human correction time. |

Quality–effort ratio can be defined as:

```text
Utility = quality score - normalized cost penalty - normalized time penalty.
```

Define penalty weights before seeing final results. If that is impossible, use a Pareto frontier instead of an arbitrary combined score.

## Uncertainty, human evaluation, and LLM judging

For proportions and average scores, use at least one suitable method: bootstrap confidence intervals, exact or Wilson intervals for binary outcomes, variability across repeated runs, or inter-rater agreement for human evaluation. Semester-project samples are usually too small for strong significance-only claims; emphasize effect size, uncertainty intervals, and practical interpretation.

Human evaluation is mandatory for at least one dimension automatic checks cannot measure reliably. Use a predefined rubric, blind system identity where possible, randomized response order, at least two raters for 20% of outputs in a standard project, low-/medium-/high-score anchor examples, and a documented disagreement-resolution procedure.

LLM-as-judge may supplement human evaluation but must not be the sole evidence for the main conclusion unless the teacher approves. If used, report judge model/version, explicit criteria, blinded identities and randomized order, reference answers or expected properties, calibration on human-labeled examples, agreement measurements and disagreement checks, and tests for response-length, response-order, and self-preference biases. Treat the judge as a measurement instrument with its own errors, not as infallible because its prose is fluent.

## Required reproducible submission package

1. Research protocol: question, hypotheses, comparison design, tool-access choice, and predefined metrics.
2. Benchmark data: all cases, splits, sources, and provenance.
3. Prompt set: baseline, structured, optimized prompts, version history, and change reasons.
4. Run metadata: system, model, interface, date, settings, tools, latency, costs, failures, retries, and manual interventions.
5. Evaluation code/procedures: automated checks, scoring scripts, and human rubric.
6. Results: aggregate scores, uncertainty estimates, repeated-run analysis where relevant, and quality–effort comparison.
7. Error analysis: required representative cases, including both successful and unsuccessful outputs.
8. Final report: conclusions, limitations, alternative explanations, and precisely scoped supported claims.

Another student must be able to understand and repeat the main analysis without undocumented decisions.

## Student worksheet structure (A–O)

The worksheet must be submitted initially with the proposal and completed with the final report.

| Section | Required content |
|---|---|
| A. Project identity | Title, team members, roles, primary track, scope, worksheet version/date. |
| B. Research question | Primary research question, capability measured, primary hypothesis, alternative explanation, result that would challenge the hypothesis. |
| C. Measurement target | Operational definition, unit of analysis, primary metric, why the metric is valid, important quality dimension it fails to capture. |
| D. Systems and conditions | For ChatGPT, Gemini, Claude, Claude Code, Grok, Perplexity: interface/API, visible model/version, enabled tools, prompt adaptations, test date; comparison design; what cannot be equalized and how that limits interpretation. |
| E. Data and test-set plan | Total, development, validation, held-out, and repeated-run case counts; planned/actual counts and selection method for ordinary, difficult, edge/adversarial, ambiguous/incomplete, Czech, English, mixed-language, and other strata; provenance; representativeness; leakage/contamination risks. |
| F. Prompt protocol | Common baseline, structured, and optimized prompts; what remains constant; what intentionally differs; when prompts freeze; how held-out cases remain protected. |
| G. Prompt-change log | Version, date, change, evidence, expected effect, actual validation effect, retained yes/no. |
| H. Evaluation plan | Metric, primary/secondary, automatic/human/judge, calculation, calibration/validation, limitation; human raters, blinding, response-order randomization, inter-rater agreement; if LLM judge is used: model, rubric, calibration sample, risks. |
| I. Failure and retry policy | Failed-run definition, retry permission, maximum retries, first-attempt versus eventual success, excluded product/infrastructure failures and rationale. |
| J. Logging checklist | Logging items, storage location, anonymization, and data-protection procedure. |
| K. Pilot review | Pilot size, failures, rewritten/removed cases, metric/rubric changes, evidence supporting benchmark freeze, remaining uncertainty. |
| L. Results table | Six systems × baseline/structured/optimized; columns for `N`, primary score, interval/variation, secondary score, median latency, cost, and first-attempt success. |
| M. Error analysis | Error ID, system, condition, task ID, category, severity, first attempt, description, likely cause, prompt preventability; identify most frequent and most consequential error; determine whether optimization changed the error distribution. |
| N. Practical recommendation | Best system for the defined capability, best prompt condition, conditions under which recommendation holds, cost/latency/human-effort trade-off, and what practitioners must not infer. |
| O. Validity and limitations | Construct, internal, and external validity; statistical/sample-size uncertainty; product/model-version drift; evaluation/judge bias; most important follow-up experiment. |

## Assignment and worksheet details

- Complete the initial worksheet **before full data collection**.
- The error-analysis learning outcome includes performing structured error analysis **and identifying recurring failure types**.

---

## Sources

- `class/CZAI_Assignment_1.pdf`, `class/2026-AI-Student-worksheet.md`, and the evaluation-related parts of `class/2026_AI_Seminar_AI_Powered_CZ.pdf`. The assignment and worksheet are complementary: the assignment defines the method; the worksheet is the planning/reporting template.
