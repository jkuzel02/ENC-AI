# 10 — Multiagent reinforcement learning (theory)

> **MARL** (*Multi-Agent Reinforcement Learning*) = **multiple RL / Q-learning agents** learning **at the same time in the same environment** (cooperating, competing, or both).

## 1. Q-learning and `ε`-greedy

A **Q-learning agent** is a player that learns by trial and error using a **cheat-sheet table `Q(state, action)`**:

- **Rows** = states (where I am), **columns** = actions (buttons I can press), **cells** = *"how good is pressing this button here?"*
- It repeats **3 steps** over and over:

  1. **Pick a button** — usually the highest number in the row, *sometimes* a random one (`ε`-greedy) to explore.
  2. **See what happens** — the reward received (`r`) and the next state (`s'`).
  3. **Update that cell** — nudge it slightly (`α`) toward `r + γ × (best number in the new row)`.

Why **model-free**? It does *not* know the transition chances (`P`) or rewards (`R`) ahead of time (unlike MDPs in [07-stochastic-decision-making.md](07-stochastic-decision-making.md)) — it builds the cheat sheet just by playing:

```text
Q_new(s_t, a_t) ← (1 - α)·Q(s_t, a_t) + α·[r_t + γ·max_a Q(s_(t+1), a)]
```

- **`α` (`0 < α ≤ 1`):** learning rate (how fast old estimates get replaced).
- **`γ` (`0 ≤ γ < 1`):** discount factor (`γ = 0` = myopic / ignores future rewards).
- **`ε`-greedy:** explore randomly with probability `ε`; exploit best `Q` with probability `1 - ε`.

## 2. Scaling MARL: JAL vs Shared Policy

| Approach | Core idea | Main tradeoff |
|---|---|---|
| **Joint-Action Learning (`JAL`)** | Treat all `n` agents as one central agent with `A_1 × … × A_n` | Action space explodes as **`|A|^n`** (e.g., `4^5 = 1,024`) |
| **Shared policy / self-play** | Agents act from **local** observations using one shared Q-table/network | Branching stays **`|A|`**, *but* loses global info and role specialization |

![MARL scaling](img/marl-scaling.svg)

- **DQN (Deep Q-Network):** approximates `Q_θ` with a neural network; uses **experience replay** (decorrelates samples) and a **target network `θ^-`** (stabilizes training).
- **Evolutionary optimization:** evolves network weights using total episode return as fitness (good for sparse rewards & parallelism).

## 3. Core MARL theory challenges

- **Credit assignment:** with a shared team reward, agents that did the wrong thing still get positive reward if teammates succeeded.
- **Non-stationarity:** from one agent's view, other agents keep changing their policies, so the environment looks non-Markov.
- **Optimality criteria:**
  - **Nash equilibrium:** no agent gains by changing *only its own* strategy.
  - **Pareto optimum:** can't improve one agent without hurting another.
  - **Social welfare:** `Σ U_i` (total score — can hide inequality).
  - **Social fairness:** `Π U_i` (rewards balanced/equal shares).

## 4. Test-me Questions

1. What do `α`, `γ`, and `ε` do in **Q-learning**? What happens if `γ = 0`?
2. Why does **Joint-Action Learning (`JAL`)** blow up with more agents (`|A|^n`), and how does a **shared policy** fix it?
3. Explain **credit assignment** and **non-stationarity** in MARL.
4. Tell apart **Nash equilibrium**, **Pareto optimum**, **social welfare**, and **social fairness**.

---

## Sources

- `class/2026-ENC-AI_Seminar_09_-_MARL.ipynb.zip` (theory extracted; Level-Based Foraging code/lab protocol omitted).
