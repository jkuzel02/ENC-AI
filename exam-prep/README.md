# ENC-AI exam preparation

This directory contains a concise, non-redundant set of notes based on the materials in `class/`. The notes are written in English; Czech source terminology is retained where it helps connect the notes to the lectures.

## How to use these notes

Start with **01** for course administration and then follow the numbered notes in order. Each note has a specific job, so repeated lecture material is not copied from file to file. Use the cross-links when moving between related topics.

Formulas use plain Unicode/text or fenced blocks so they remain readable without a LaTeX renderer.

The notes are intended to support an oral exam: they emphasize definitions, comparisons, algorithms, connections between topics, and the distinction between source claims and reconstructed or unclear material. They are not an official statement of the teacher's exam expectations.

## Contents and reading order

| Order | Note | Main contents | Primary sources |
|---:|---|---|---|
| 01 | [Course, assessment, and project administration](01-course-and-project-administration.md) | Brief grading overview, completed project milestones, course context | Lectures 1–8 opening/admin sections |
| 02 | [Prompt-engineering foundations](02-prompt-engineering-foundations.md) | Prompt components, tokenization/attention, reasoning strategies, hallucinations, token economics | Lecture 1 |
| 03 | [Advanced prompt engineering and agentic patterns](03-advanced-prompt-engineering-and-agents.md) | Advanced prompting, role patterns, routing, ReAct, agent risks, prompt libraries | Lecture 2 |
| 04 | [Agents, environments, simulation, and problem formulation](04-agents-environments-and-simulation.md) | Agent types, environment properties, simulation, problem formulation | Lecture 3, with Lecture 4 foundations |
| 05 | [Uninformed search and deterministic planning](05-uninformed-search.md) | Transition systems, BFS, DFS, DLS, IDS, BIDI, UCS | Lectures 4–6 |
| 06 | [Informed search and heuristics](06-informed-search.md) | Heuristics, greedy search, A*, branching factor, relaxation, meta-rules | Lecture 6 |
| 07 | [BDI, Procedural Reasoning Systems, and Jason](07-bdi-prs-and-jason.md) | BDI/PRS, AgentSpeak, Jason, cleaning robots, BDI implementation | Lectures 5–6, Seminars 7–8 |
| 08 | [Stochastic decision-making](08-stochastic-decision-making.md) | Expected utility, decision networks, variable elimination, MDPs | Lecture 7 |
| 09 | [Multi-agent systems and structured handoffs](09-multi-agent-systems.md) | MAS interaction, communication, protocols, ReAct and handoffs | Lecture 8, Seminar 4 |
| 10 | [Prompt sampling and structured-reasoning laboratory](10-prompt-sampling-lab.md) | Softmax/temperature/Top-p, prompt experiments, few-shot calibration, CoT | Seminar 3 |
| 11 | [Vacuum World and agent architectures](11-vacuum-world-and-agent-architectures.md) | PEAS, simulator, reflex/model-based agents, Monte Carlo evaluation | Seminar 5 and Ex variant |
| 12 | [Game theory and evolutionary strategies](12-game-theory-and-evolution.md) | Iterated Prisoner's Dilemma, strategies, tournaments, evolution | Seminar 6 |
| 13 | [Gold Miners II and BDI team extensions](13-gold-miners-bdi.md) | Gold Miners environment, fatigue, local maps, coordination | Seminar 8 variants |
| 14 | [Multiagent reinforcement learning](14-multiagent-reinforcement-learning.md) | Q-learning, JAL, shared policies, Level-Based Foraging | Seminar 9 |
| 15 | [AI evaluation and benchmark design](15-ai-evaluation-and-benchmarking.md) | Benchmark methodology, metrics, judging, reproducibility, worksheet A–O | Assignment and student worksheet |
| 16 | [Linear algebra, NumPy, and AI tutoring](16-linear-algebra-and-ai-tutoring.md) | NumPy, matrix complexity, einsum, interactive tutoring | AI Powered seminar |
| 17 | [AI news and industry context](17-ai-news-and-industry-context.md) | Time-sensitive news and market claims | Lectures 2, 3, 6, 7, 8 |

## Diagrams

Each diagram is a simple visual summary. SVGs are in `img/`; matching source files use the same base name in `drawio/`. Diagrams are added where they clarify a concept, not merely to reach a per-note quota.

| Topic | Diagram |
|---|---|
| 02 — Prompt components | [prompt-anatomy.svg](img/prompt-anatomy.svg) |
| 02 — Self-attention step by step | [tokenization-attention.svg](img/tokenization-attention.svg) |
| 02 — API message roles | [api-roles.svg](img/api-roles.svg) |
| 02 — Zero-shot vs Few-shot | [zero-vs-few-shot.svg](img/zero-vs-few-shot.svg) |
| 02 — Chain-of-Thought vs Tree-of-Thought | [cot-vs-tot.svg](img/cot-vs-tot.svg) |
| 02 — Prompt decomposition / chaining | [prompt-decomposition.svg](img/prompt-decomposition.svg) |
| 02 — Hallucination vs grounded answer | [hallucinations.svg](img/hallucinations.svg) |
| 02 — Token economics, context, latency & caching | [token-economics.svg](img/token-economics.svg) |
| 03 — Mode collapse vs Verbalized Sampling | [mode-collapse-vs-vs.svg](img/mode-collapse-vs-vs.svg) |
| 03 — Verbalized Sampling variants | [vs-variants.svg](img/vs-variants.svg) |
| 03 — Five advanced prompt strategies | [five-prompt-strategies.svg](img/five-prompt-strategies.svg) |
| 03 — Role-based prompting patterns | [role-based-patterns.svg](img/role-based-patterns.svg) |
| 03 — Model routing & multi-model pipeline | [model-routing-pipeline.svg](img/model-routing-pipeline.svg) |
| 03 — Prompt chain vs Agent | [prompt-chain-vs-agent.svg](img/prompt-chain-vs-agent.svg) |
| 03 — ReAct agent loop | [react-loop.svg](img/react-loop.svg) |
| 03 — Multi-agent software team & HITL | [multi-agent-team.svg](img/multi-agent-team.svg) |
| 04 — Agent types | [agent-types.svg](img/agent-types.svg) |
| 04 — Environment properties comparison | [environment-properties.svg](img/environment-properties.svg) |
| 04 — Agent–environment loop | [agent-environment-loop.svg](img/agent-environment-loop.svg) |
| 04 — Problem formulation (TSP) | [problem-formulation.svg](img/problem-formulation.svg) |
| 05 — Transition systems in 3 steps | [transition-system.svg](img/transition-system.svg) |
| 05 — Reachable state space (graph view) | [reachable-state-space.svg](img/reachable-state-space.svg) |
| 05 — 2×2+1 sliding-block plan | [sliding-block-plan.svg](img/sliding-block-plan.svg) |
| 05 — Uninformed search comparison | [uninformed-search-comparison.svg](img/uninformed-search-comparison.svg) |
| 06 — A* evaluation function | [astar-heuristic.svg](img/astar-heuristic.svg) |
| 07 — BDI reasoning cycle | [bdi-reasoning-cycle.svg](img/bdi-reasoning-cycle.svg) |
| 07 — AgentSpeak plan anatomy | [agentspeak-plan.svg](img/agentspeak-plan.svg) |
| 08 — Decision-network elements | [decision-network-elements.svg](img/decision-network-elements.svg) |
| 09 — MAS interaction channels | [mas-interaction-channels.svg](img/mas-interaction-channels.svg) |
| 09 — Contract Net Protocol | [contract-net-protocol.svg](img/contract-net-protocol.svg) |
| 10 — Temperature and sampling | [temperature-sampling.svg](img/temperature-sampling.svg) |
| 11 — Vacuum World and patrol route | [vacuum-world.svg](img/vacuum-world.svg) |
| 12 — Prisoner’s Dilemma payoffs | [ipd-payoff-matrix.svg](img/ipd-payoff-matrix.svg) |
| 13 — Gold Miners collection cycle | [gold-miners-environment.svg](img/gold-miners-environment.svg) |
| 14 — MARL scaling | [marl-scaling.svg](img/marl-scaling.svg) |
| 15 — Reproducible benchmark flow | [benchmark-pipeline.svg](img/benchmark-pipeline.svg) |
| 16 — Matrix multiplication | [matrix-multiplication.svg](img/matrix-multiplication.svg) |

## Source inventory and coverage map

Every file supplied in `class/` is accounted for below. Duplicate files are mapped to the same note rather than producing duplicate study material.

| Source file in `class/` | Coverage / relationship |
|---|---|
| `Lekce_01_-_Prompt_Engineering.pdf` | Notes 01 and 02; repeated administrative material is consolidated in 01. |
| `2026_Lekce_02_Pokrocile_techniky.pdf` | Notes 03 and 17; market/provider news is in 17. |
| `Lekce_03-Uvod_do_agentu_a_Vlastnosti_prostredi.pdf` | Notes 04 and 17; news items are in 17. |
| `2026_Lekce_04_Agent_Decision_Making.pdf` | Notes 01, 04, and 05; repeated agent/transition-system material is consolidated. |
| `2026_Lekce_05_CZ_Deterministic_Planovani_BIDI.pdf` | Notes 01, 05, and 07; repeated search and BDI sections are consolidated. |
| `2026_Lekce_06_CZ_Neinformovane_metody_-_BDI_.pdf` | Notes 01, 05, 06, 07, and 17; uninformed/informed search and BDI are separated logically. |
| `2026_Lekce_07_CZ_Stochasticke_prostredi.pdf` | Notes 01, 08, and 17. |
| `2026_Lekce_08_CZ_MAS.pdf` | Notes 01, 09, and 17. |
| `Seminar_3_(Lab_notebook).md` | Note 10; same seminar content as the PDF. |
| `Seminar_3_(Lab_notebook).pdf` | Note 10; duplicate format of the Markdown seminar, not a separate topic set. |
| `2026-ENC-AI_Seminar_04_(Lab_worksheet).pdf` | Note 09; ReAct and handoff worksheet. |
| `2026-ENC-AI_Seminar_04_(Lab_worksheet).zip` | Note 09; Markdown copy of the same Seminar 4 worksheet. |
| `2026-ENC-AI-CZ_Seminar_07_BDI_Agenti.md` | Note 07; AgentSpeak/Jason laboratory. |
| `2026_ENC_AI_Seminar_05_Lab_Worksheet.ipynb.zip` | Note 11; base Vacuum World notebook. |
| `2026_ENC_AI_Seminar_05_Lab_Worksheet_Ex.ipynb.zip` | Note 11; extended variant with dynamic-dirt challenge. |
| `2026_ENC_AI_Seminar_06_Veznovo_Dilema_Lab_Worksheet.ipynb.zip` | Note 12; Iterated Prisoner's Dilemma and evolution. |
| `2026_ENC_AI_Seminar_08_Gold_Miners_II.ipynb.zip` | Notes 07 and 13; core BDI is in 07, Gold Miners extension in 13. |
| `2026_ENC_AI_Seminar_08_Gold_Miners_II_ST.ipynb.zip` | Notes 07 and 13; substantively duplicate variant with minor wording differences. |
| `2026-ENC-AI_Seminar_09_-_MARL.ipynb.zip` | Note 14; Multiagent reinforcement learning. |
| `2026-ENC-AI_Seminar_09_-_MARL.ipynb(1).zip` | Note 14; duplicate archive of the same notebook. |
| `CZAI_Assignment_1.pdf` | Note 15; benchmark assignment methodology. |
| `2026-AI-Student-worksheet.md` | Notes 01 and 15; project worksheet and reporting structure A–O. |
| `2026_AI_Seminar_AI_Powered_CZ.pdf` | Note 16; linear algebra, NumPy, tutoring, and course format. |

## Coverage and source conventions

- **Complete source accounting:** all 23 files above are represented. Repeated lecture sections and duplicate formats/archives are consolidated deliberately.
- **No silent omissions:** where a source contains an exercise or analytical question, the relevant note records what it asks and what distinction it assesses. Full practical exercises are not reproduced by default.
- **No unnecessary practice set:** no `practice/` directory was created because the source notes already contain the relevant analytical questions and the user did not request practical examples. A simple practice subdirectory can be added later only if it is clearly useful.
- **Extraction limitations:** PDF text extraction does not preserve every diagram, formula image, or table cell. Where this affects the material, the notes mark formulas as reconstructed or identify the source gap instead of inventing missing content.
- **Source claims:** news, market, product, and administrative claims come from the lecture materials. Note 17 is explicitly time-sensitive and unverified; technical notes also flag likely source errors or inconsistent wording.
- **Source integrity:** `class/` was treated as read-only. The notes were created only in `exam-prep/`; `proj/` and `tasks/` were not accessed.
