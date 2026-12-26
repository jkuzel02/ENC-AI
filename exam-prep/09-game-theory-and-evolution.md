# 09 — Game theory and evolutionary strategies (theory)

## 1. Prisoner's Dilemma (PD)

Symmetric payoff matrix (Player 1, Player 2):

| | Cooperate (`C`) | Defect (`D`) |
|---|---:|---:|
| **C** | `(3, 3)` | `(0, 5)` |
| **D** | `(5, 0)` | `(1, 1)` |

![Prisoner’s Dilemma payoffs](img/ipd-payoff-matrix.svg)

- **One-shot game:** defecting strictly dominates (`5 > 3` and `1 > 0`), so **`(D, D)` is the Nash equilibrium**.
- **Known finite horizon (e.g., 100 rounds):** **backward induction** makes `D` optimal in the last round, and therefore in *every* earlier round.
- **Unknown number of rounds (iterated PD):** reciprocity and retaliation make **cooperation sustainable**.
- **AI safety link:** illustrates individual vs collective alignment, **reward hacking**, reputation/trust, and **cheap talk** (LLM messages aren't verifiable commitments).

## 2. Classic strategies

| Strategy | Behavior |
|---|---|
| **Always Defect (`AD`)** | Always plays `D`. |
| **Always Cooperate (`AC`)** | Always plays `C`. |
| **Random** | 50/50 `C` or `D`. |
| **Tit-for-Tat (`TFT`)** | Starts with `C`, then copies opponent's previous move. |
| **Tit for Two Tats** | Defects only after **2 consecutive** opponent defections. |
| **Grim Trigger** | Cooperates until first `D`, then defects **forever** *(note: worksheet mislabels this "Pavlov")*. |
| **Win-Stay, Lose-Shift (`WSLS`)** | Switches move if last payoff was low (`0` or `1`). |

- **Why `TFT` works (Axelrod's tournaments):** initial cooperation + retaliation + forgiveness → resists exploitation while sustaining mutual cooperation.

## 3. Evolutionary dynamics

- Reproduction probability proportional to score: `p_i = score_i / Σ(j) score_j`.
- Cooperative clusters (`TFT`) can thrive, while **`AlwaysDefect`** can invade and exploit purely cooperative populations.

## 4. Minimax (adversarial search)

- **In `class/`:** appears **only once** (`class/Lekce_03-Uvod_do_agentu_a_Vlastnosti_prostredi.pdf`, p. 39, spelled “Minmax”) as an example algorithm for multi-state / partially observable problems alongside POMDP; noted in [03-agents-environments-and-simulation.md](03-agents-environments-and-simulation.md). No detailed coverage exists in `class/`.
- **Quick overview *(outside `class/`, supplementary)*:**
  - **Minimax** *(two-doors analogy)*: pick the move whose **worst case is best for you**, assuming a smart opponent wants to hurt you. Behind **Left door** (`$3`, `$5`), enemy gives you **`$3`** (**MIN**). Behind **Right door** (`$2`, `$9`), enemy gives you **`$2`** (**MIN**). You pick **Left** (**MAX**: `3 > 2`).
  - **Alpha-beta pruning:** stop checking boxes behind a door the moment you see one **worse than what you already guaranteed**. Once Right shows `$2` (worse than Left's `$3`), you don't care if the next box is `$1,000,000` — the enemy would still hand you `$2`, so you skip it! Gives the **exact same move**, just faster.

```text
          MAX (your turn)        → max(3, 2) = 3 (go left!)
         /               \
     MIN                  MIN
    /   \                /   \
   3     5              2     [9]  ← pruned!
```

  *(Formal condition: `alpha` = best score MAX can guarantee so far, `beta` = best score MIN can guarantee so far; prune when `beta ≤ alpha`.)*

## 5. Test-me Questions

1. Why is `(D, D)` the rational outcome in a **one-shot** Prisoner's Dilemma?
2. What changes when the game lasts an **unknown** number of rounds vs a **known** 100 rounds?
3. Why did **Tit-for-Tat** succeed in Axelrod's tournaments?
4. What is the difference between **Grim Trigger** and **WSLS**? What is **cheap talk**?
5. Where does **Minimax** appear in `class/`? *(Outside `class/`)* What do **MAX**, **MIN**, and **alpha-beta pruning** do?

---

## Sources

- `class/2026_ENC_AI_Seminar_06_Veznovo_Dilema_Lab_Worksheet.ipynb.zip` (theory extracted; lab code/submission omitted).
- `class/Lekce_03-Uvod_do_agentu_a_Vlastnosti_prostredi.pdf`, p. 39 (single “Minmax” mention only; Minimax/alpha-beta overview in Section 4 is supplementary outside `class/`).
