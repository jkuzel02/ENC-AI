# 07 — Stochastic decision-making

## 1. One-shot decisions and Expected Utility

A **stochastic environment** is an environment where luck is involved — the same action does not always give the same result. There are 2 types of variables:

- **Decision variable:** a choice **you** control (e.g., wearing armor, choosing a route).
- **Chance variable:** an event **luck** controls (e.g., whether the robot falls).

Each combination of variables leads to a **possible world `ω`**, which gets a score called **utility `u(ω)`**:

- **Best ending:** *no armor + short + no fall* (`u = 100`).
- **Worst ending:** *no armor + long + fall* (`u = 0`).

Because you don't know which outcome will happen, you choose by **Expected Utility (`EU`)** — the weighted average score (`EU(a) = Σ P(ω | a) · u(ω)`), always picking the **highest `EU`**:

- **Short route with armor:** `0.2×35 + 0.8×95` = **`83`** *(winner)*.
- **Short route no armor:** `0.2×3 + 0.8×100` = **`80.6`**.

![Mail-delivery robot decision tree and Expected Utility](img/robot-decision-tree.svg)

## 2. Single-stage decision networks

Decision trees repeat branches and get huge fast. A **decision network** draws the exact same problem as a compact graph:

- **Rectangle:** decision variable (a choice you control — e.g., wearing armor, route).
- **Ellipse:** chance variable (luck — e.g., falling).
- **Diamond:** utility (the score — e.g., damage, speed, energy combined).

![Mail-delivery robot single-stage decision network](img/robot-decision-network.svg)

In the robot example:

- **Armor** does **not** change the probability of falling — it only affects the **utility** (damage and energy).
- Only the **route** affects fall probability (`short` = 20%, `long` = 1%).
- Decisions are ordered: **armor → route**.

To solve it (**`Value_elimination(DN)`**):

- **1. Prune useless nodes:** drop any node that doesn't affect `Utility` (in the robot network, **none** — all 3 connect to `Utility`).
- **2. Sum out chance nodes:** compute `EU` for every choice combination.
- **3. Pick the best:** highest `EU` wins (`armor = yes, route = short` → **`EU = 83.00`**).

![Value_elimination(DN) in 3 steps](img/value-elimination-steps.svg)

## 3. Sequential decisions and general decision networks

In a general decision network (a DAG), **arrows mean different things depending on the shape they point into**:

- **Into a chance node:** *probabilistic dependence* (e.g., `weather → forecast`).
- **Into a decision node:** *information you know* when deciding (e.g., `forecast → umbrella`).
- **Into a utility node:** *what affects your score* (e.g., `weather` and `umbrella`).

![Umbrella sequential decision network](img/umbrella-decision-network.svg)

A **policy** is a rulebook that tells you what action to take for **every possible observation** (forecast):

- **Optimal umbrella policy:** Sunny → **no** | Cloudy → **no** | Rainy → **yes** (`EU = 32.725`).

To solve larger networks without checking every possible policy, **variable elimination (`VE_DN`)** works **backwards from the last decision** — picking the best choice for each parent combination, replacing that decision with its max score, and repeating.

## 4. Markov decision processes (MDPs)

An **MDP** extends a deterministic transition system ([04-uninformed-search.md](04-uninformed-search.md)) to a **discrete, fully observable, stochastic** process that repeats step after step (like an icy video game):

- **`S` — States:** where I am.
- **`A` — Actions:** what I can do.
- **`P` — Transition chance:** how likely one state transitions to another using a particular action.
- **`R` — Rewards:** how many points I get for that transition.
- **Markov property:** the next step depends **only on the current state and current action**, not on previous ones.
- **Discount factor `γ` (0–1):** shrinks **future** rewards (`γ, γ², γ³…`), so rewards **now** (`γ⁰ = 1`) count more than rewards far in the future.

![Illustrative MDP icy floor game showing states, actions, transition probabilities, and rewards](img/mdp-example.svg)

Two ways to find the optimal policy (`π*`):

- **Value Iteration:** score every state until values stop changing (`≤ ε` or after a fixed number of iterations), *then* pick the best action. *(Source error: slide prints `≥ ε` instead of `≤ ε`.)*
- **Policy Iteration:** start with a random policy → score it (solves linear equations) → tweak bad actions → repeat until nothing changes. *(Source error: slide mixes up `R(s, a)` and `R(s, π(s))` in the evaluation pseudocode.)*

| | Value Iteration | Policy Iteration |
|---|---|---|
| **Convergence speed** | Lower | Higher |
| **Large state spaces** | **Better** | Worse (solves linear equations) |
| **Values** | Approximate | Exact |
| **Work per iteration** | Lower | Higher |

## 5. Test-me Questions

1. What makes an environment **stochastic**? What is the difference between a **decision variable** and a **chance variable**?
2. What are a **possible world `ω`** and **utility `u(ω)`**? In the robot example, which ending has `u = 100` and which has `u = 0`?
3. How do you compute **Expected Utility (`EU`)**? Why does *armor + short route* (`83`) beat *no armor + short route* (`80.6`)?
4. In a decision network, what do a **rectangle**, an **ellipse**, and a **diamond** represent? Does wearing armor change fall probability?
5. What are the 3 steps of **`Value_elimination(DN)`**? Why can't any node be pruned in the robot network?
6. In the umbrella network, what do arrows into a **chance** node, a **decision** node, and a **utility** node mean?
7. What is a **policy** in the umbrella network, and what is the optimal umbrella policy?
8. What do **`S`, `A`, `P`, `R`**, the **Markov property**, and the **discount factor `γ`** mean?
9. Compare **Value Iteration** vs **Policy Iteration** — which converges faster, and which is better for a **large** state space (and why)?
10. Which two small typos appear in Lecture 7's MDP pseudocode?

---

## Sources

- `class/2026_Lekce_07_CZ_Stochasticke_prostredi.pdf`, especially “Rozhodování ve stochastickém prostředí”, “Jednostupňové rozhodovací sítě”, “Rozhodovací síť”, and “Markovův rozhodovací proces”.
