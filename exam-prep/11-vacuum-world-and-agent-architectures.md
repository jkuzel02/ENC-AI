# 11 — Vacuum World and agent architectures

## Vacuum World and PEAS

An agent perceives its environment through **sensors** and acts through **actuators** (Russell & Norvig). The Vacuum World specification is:

| Component | Specification |
|---|---|
| Performance | `+10` for cleaning a dirty cell; `-1` for each movement; `-1` for cleaning an already clean cell; `-5` additionally for hitting a wall. |
| Environment | A `3 × 3` grid with nine cells. Each cell is clean `0` or dirty `1`; agent position is `(r,c) ∈ {0,1,2}²`. |
| Actuators | `UP`, `DOWN`, `LEFT`, `RIGHT`, `CLEAN`, `NOOP`. |
| Sensors | Local percept only: `(r,c,is_dirty)`. The agent cannot directly see other cells' dirt. |

The full state-space size is:


```text
9 agent positions×2^9 dirt configurations
=9×512=4608.
```


The local percept space is smaller: `3×3×2=18` position/dirt observations. NumPy uses `[row,column]`; `r=0` is the top row and `r=2` the bottom row. Thus `UP` decrements `r`, while `DOWN` increments it.

![Vacuum World and patrol route](img/vacuum-world.svg)

## Environment simulator

`VacuumEnvironment3x3` initializes each of the nine cells independently dirty with probability `dirt_probability` (default 0.5), initial agent position uniformly random, and score/step count at zero. `get_percept()` returns `(r,c,bool(grid[r,c]))`; every `step()` increments the step counter.

| Action | State change | Score effect |
|---|---|---|
| `CLEAN` on dirty cell | Sets cell to clean | `+10` |
| `CLEAN` on clean cell | No grid change | `-1` |
| Valid movement | Updates position | `-1` |
| Movement outside grid | Position unchanged | `-1` movement cost plus `-5`, hence **`-6` total** |
| `NOOP` | No state change | `0` |

It returns the new local percept and cumulative score. `is_completely_clean()` tests whether the sum of all grid values is zero.

## Agent implementations

### Simple Reflex Agent

If the current cell is dirty, return `CLEAN`; otherwise randomly choose `UP`, `DOWN`, `LEFT`, or `RIGHT`. It has no internal memory and ignores position when selecting movement. It cleans dirt immediately but has no systematic coverage strategy. Tests require `CLEAN` for a dirty percept and a movement action for a clean percept; expected output is `Test Úkolu 1 proběhl úspěšně.`

### Model-Based Agent

Internal state is `memory_grid`, initially all `None`, plus `target_index`, initially 0. The fixed snake-like patrol path is:

```text
(0,0) → (0,1) → (0,2)
      → (1,2) → (1,1) → (1,0)
      → (2,0) → (2,1) → (2,2)
```

Algorithm:

1. Write `0` into `memory_grid[r,c]` on every percept.
2. If dirty, return `CLEAN` without advancing the patrol target.
3. If clean and at the current target, advance `target_index ← (target_index+1) mod 9`.
4. Move toward the new target, prioritizing row direction before column direction.
5. Return `NOOP` if no direction remains.

Tests: dirty at `(0,0)` gives `CLEAN`; the following clean percept at `(0,0)` advances the target to `(0,1)` and returns `RIGHT`.

**Implementation distinction:** patrol behavior mainly comes from `target_index` and the fixed route. `memory_grid` is not used to choose actions and is set to 0 even on a dirty percept. Thus the agent is stateful, but its “model” is not yet a reliable general world model.

### RandomAgent

Uniformly selects among `UP`, `DOWN`, `LEFT`, `RIGHT`, and `CLEAN`, ignoring the percept. It is the non-reactive baseline.

## Visualization and Monte Carlo benchmark

`run_visual_demo(agent_cls, steps=25, delay=0.3)` creates a random environment and animates the grid with the `YlOrBr` colormap. The robot is drawn in blue; the title shows agent class, step, and score. If the grid becomes completely clean, it prints `Mřížka je zcela čistá!` and stops.

`run_simulation(agent_cls, steps=50, runs=100)` creates a fresh random environment and agent for every run, executes at most 50 actions, stops early when all dirt is gone, records final score, and computes per-episode cleaning ratio:


```text
cleaned_ratio = 1 if initial_dirt == 0 else (initial_dirt - dirt_left) / initial_dirt
```


It returns the **unweighted mean of episode scores** and the **mean of episode cleaning ratios**. The benchmark prints mean score and cleaned percentage for `RandomAgent`, `SimpleReflexAgent`, and `ModelBasedAgent`. No fixed numbers are stored; results vary because runs are not seeded. The model-based patrol should clean more systematically and obtain a higher score than random movement, while the random baseline should generally be weakest.

## Exercises and dynamic-dirt extension

1. **Why does Simple Reflex score below Model-Based even though both clean current dirt immediately?** Both react locally, but only Model-Based systematically covers the grid and advances toward unvisited targets. Simple Reflex can wander, revisit cells, and hit walls, incurring avoidable costs and leaving dirt behind.
2. **Effect of dynamically appearing dirt:** a static patrol and a grid assumed permanently clean become inadequate. The agent must update beliefs when dirt reappears, revisit previously cleaned cells, and possibly change patrol priorities. Cleaning one cell must not be treated as permanent proof that it will remain clean.
3. **State-space size for a `4 × 4` grid:**


```text
16 positions×2^(16) dirt states
=16×65536=1048576.
```


4. **Reflection:** identify the easiest task and explain the simple-reflex agent's appropriate uses and limitations relative to a model-based agent.

The Ex variant adds a probability `p_spawn = 0.05` that, each step, new dirt appears on a randomly selected clean cell. Cell 14 is intentionally blank for the student to implement spawning logic. The challenge compares the fixed-route `ModelBasedAgent` with an agent that maintains and updates a map while continuously patrolling. The analytical implication is that dynamic environments require belief revision and renewed coverage, not merely a fixed clean map and route.

## Lab protocol details

- Both Seminar 5 notebooks are **70-minute Google Colab/Python 3** labs.
- The final protocol requires recording the mean scores and cleaned percentages for `RandomAgent`, `SimpleReflexAgent`, and `ModelBasedAgent` from Cell 12.

---

## Sources

- `class/2026_ENC_AI_Seminar_05_Lab_Worksheet.ipynb.zip` and `class/2026_ENC_AI_Seminar_05_Lab_Worksheet_Ex.ipynb.zip`. The Ex archive is an extended variant, not a duplicate: cells 1–12 have the same technical content, while Ex adds dynamic-dirt challenges in cells 13–15 and moves the final protocol to cell 16.
