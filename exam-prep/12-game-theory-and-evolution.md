# 12 — Game theory and evolutionary strategies

## Iterated Prisoner's Dilemma and cloud computing

The cloud-computing scenario illustrates individual optimization (an agent takes all GPU resources to minimize its own latency), unilateral defection (one agent gains maximum score while the other loses resources), and mutual defection (both overload infrastructure, causing cascading failure and zero scores). It connects to individual versus collective AI alignment and **reward hacking**, iterated interaction, memory, reputation, and trust, and **cheap talk**: natural-language messages from LLM agents may be deceptive rather than verifiable commitments. Architectural limits, coordination rules, and rewards that make long-term cooperation advantageous are needed.

The code applies the same reward function symmetrically to both players:

| Player 1 vs Player 2 | Cooperate `C` | Defect `D` |
|---|---:|---:|
| **C** | `(3,3)` | `(0,5)` |
| **D** | `(5,0)` | `(1,1)` |

![Prisoner’s Dilemma payoffs](img/ipd-payoff-matrix.svg)

For one-shot play, defection strictly dominates cooperation: `5>3` against `C`, and `1>0` against `D`. Thus `(D,D)` is the rational one-shot/Nash outcome.

In an iterated game with an **unknown number of rounds**, retaliation and reciprocity can make cooperation sustainable. If the exact finite horizon is known, backward induction makes defection optimal in the final round, then in every preceding round.

## Basic strategies and interface

| Strategy | Behavior |
|---|---|
| `AlwaysDefect` | Always plays `D`. |
| `AlwaysCooperate` | Always plays `C`. |
| `Random` | Plays `C` or `D` with equal probability. |
| `TitForTat` | Starts with `C`; subsequently repeats the opponent's previous move. |

The required strategy interface is:

- `author_name()` and `strategy_name()` return strings; `strategy_name()` must be unique because tournament scores are aggregated by strategy name;
- `reset()` clears state before each match;
- `last_move(my_move, other_move)` supplies the previous round's moves;
- `play()` returns only `C` or `D`;
- `create_strategy()` constructs an instance.

Tit-for-Tat stores `last_op`; initially `None`, so it cooperates.

## Game engine and deterministic example

`reward(m1,m2)` implements Player 1's payoff; Player 2's score is computed by swapping the moves. Invalid moves produce negative/invalid reward handling, and `play_game` zeros the relevant player's accumulated score and ends the match.

`play_game(s1,s2,iters)` resets both strategies, obtains both moves before updating either strategy, adds both rewards, supplies both moves through `last_move`, optionally prints scores and move histories, and returns `(R1,R2)`.

For the supplied ten-round `TitForTat` versus `AlwaysDefect` match:

```text
Round 1:  TFT=C, AD=D → TFT 0, AD 5
Rounds 2–10: TFT=D, AD=D → each receives 1 per round
```

Therefore:

```text
Score: 9 : 14
TFT moves: CDDDDDDDDD
AD moves:  DDDDDDDDDD
```

## Student strategy exercises

### Tit for Two Tats

Cooperate initially and after a single opponent defection; defect only after the opponent has defected twice consecutively. Reset the consecutive-defection counter after any opponent cooperation:

```text
consecutive_defects = 0 initially
other_move == D → increment
other_move == C → reset to 0
play → D iff consecutive_defects >= 2, otherwise C
```

Expected output is `Úkol 1 uložen do 'strategies/titfortwotats.py'.`

### Custom adaptive strategy

Students may implement **Grim Trigger** (cooperate until the first opponent defection, then defect forever; the source labels this “Pavlov,” but that name should not be confused with the separate WSLS strategy), **Win-Stay, Lose-Shift (WSLS)** (change action when the previous payoff was low, 0 or 1), or an **adaptive probabilistic strategy** (estimate opponent defection frequency and adjust personal defection probability). The skeleton records both players' histories, cooperates on the first move, and otherwise remains a placeholder until completed.

The interface unit test `test_strategy(module_path)` checks that author and strategy names are strings, `reset()` works, and first and second moves are valid `C`/`D`, including after an opponent `D`. It tests interface correctness, not strategic quality. Expected output is a success line for each tested module.

## Round-robin tournament

`tournament(strategies, iters_mean=200, iters_range=50, repeats=10)` plays every **ordered** pair of distinct strategies, repeats each pairing ten times, uses a random match length from 175 through 225 rounds, accumulates scores by strategy name, breaks the repeat loop early if both match scores are zero, loads every non-`__` Python module in `strategies/`, and prints strategies sorted by descending total score. There is no fixed ranking because custom strategies and random match lengths affect the result. Duplicate strategy names would merge their scores, which is why the interface requires unique names.

## Evolutionary population simulation

Initially there are ten individuals of each loaded strategy; with the six generated modules, this means 60 individuals. `simulate_evolution(..., max_gen=12, encounters=10)` is called with twelve generations. Each individual plays eleven randomly selected opponents (`encounters + 1`), each for 200 rounds; opponents are deep-copied. The opponent index is sampled from the entire population, so self-matches are possible; a self-match adds both `sc1` and `sc2` to that individual's score. Scores from both sides of each encounter are accumulated, strategy counts are recorded before reproduction, and reproduction probabilities are proportional to scores:


```text
p_i=(score_i)/(Σ(j) score_j).
```


If total score is zero, probabilities are uniform. A new population of the same size is sampled with replacement using `np.random.choice`. A plot shows each strategy's population count over generations.

The practical implication is that relative fitness can favor cooperative clusters such as Tit-for-Tat, but `AlwaysDefect` can exploit purely cooperative populations and destabilize them. Exact extinction/dominance results depend on the student's custom strategy and stochastic simulation.

## Analytical and submission questions

- Why was Tit-for-Tat successful in Axelrod's tournaments despite not maximizing every individual match score? It combines initial cooperation, retaliation, and forgiveness, supporting stable mutual cooperation and resisting exploitation.
- What happens if both players know the game lasts exactly 100 rounds? Backward induction leads to defection in the final round and therefore every earlier round.
- Which strategies became extinct or dominant, and what effect does `AlwaysDefect` have on cooperative populations? Results must come from the actual simulation; `AlwaysDefect` can invade cooperative clusters.
- Self-reflection asks for the custom strategy's idea, tournament/evolution result, and a possible improvement.
- Submission is the completed notebook plus `strategies/moje_strategie.py`.

## Scenario, implementation, and submission details

- The scenario concerns **Agent Alfa and Agent Beta** managing cloud resources during an e-shop **Black Friday**. Each seeks to minimize its own microservice latency and maximize its performance score; mutual defection blocks database tables and causes a cascading cloud failure.
- Cell 2 creates `strategies/` and an empty `strategies/__init__.py`; Cell 4 writes `always_defect.py`, `always_cooperate.py`, `random.py`, and `titfortat.py`.
- Notebook implementation detail: `reward(m1,m2)` returns `-1` if `m1` is invalid; if `m1` is valid but `m2` is invalid, it returns `5`. `play_game` zeros the player whose reward is negative and breaks before adding the current round's rewards.
- The source links Axelrod's 1980s tournament article: https://www.jstor.org/stable/173638.
- Download the completed notebook with **File → Download → Download .ipynb** and submit it together with `strategies/moje_strategie.py` to the university information system.

### Strategy interface detail

- Cell 7 marks `author_name()` and `strategy_name()` as **static methods**.

---

## Sources

- `class/2026_ENC_AI_Seminar_06_Veznovo_Dilema_Lab_Worksheet.ipynb.zip` (cells 1–17).
