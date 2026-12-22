# 13 — Gold Miners II and BDI team extensions

Core BDI logic, AgentSpeak plans, cleaning robots, and reasoning cycles are in [07-bdi-prs-and-jason.md](07-bdi-prs-and-jason.md); this note covers the Gold Miners II environment and its extensions.

## Gold Miners II environment

The default competitive environment is a `12 × 12` grid with 150 steps and a shared depot at `(6,6)`. Approximately 12% of cells are obstacles: `int(144×0.12)=17`. There are 28 gold units, potentially stacked on cells. At most six miners per team plus an optional leader participate. Team scores increase only when carried gold is dropped at the depot.

Actions through `do(...)` are:

```text
pick, drop, up, down, left, right
```

Movement cannot leave the grid or enter an obstacle. `pick` requires gold at the current cell and carrying fewer than three units. `drop` at the depot scores one point per unit; dropping elsewhere returns gold to the grid. Leaders have no physical grid position and cannot perform these actions.

![Gold Miners collection cycle](img/gold-miners-environment.svg)

### Fatigue

With fatigue disabled, failure probability is zero. Otherwise:


```text
p_(fatigue)(c)=0.1+(0.4)/(3)clamp(c,0,3),
```


where `c` is carried gold.

| Carried gold | Percept/action failure probability |
|---:|---:|
| 0 | 0.1 |
| 1 | 0.233333… |
| 2 | 0.366666… |
| 3 | 0.5 |

Fatigue can fail actions and, after the initial step, whole percepts. Initialization percepts are guaranteed. Failure counters are stored as `percept_fails` and `action_fails`.

### Percepts

Initialization percepts are:

```text
gsize(sim_id,W,H)
depot(sim_id,x,y)
steps(sim_id,max_steps)
```

Ongoing miner percepts are `pos(x,y,current_step)`, `carrying_gold(n)`, `container_has_space` (only when `n<3`), and `cell(x,y,type)` for the in-bounds 3×3 neighborhood. Cell types are `obstacle`, `gold`, `enemy`, `ally`, or `empty`. A percept failure is represented by `None`.

## Local map and belief-base extensions

`LocalWorldModel` stores the depot, known obstacles and gold, ally positions and enemy cells, and visited cells. `update_cell` only updates obstacle/gold/enemy information: obstacle adds an obstacle and removes gold; gold adds gold and removes obstacle; empty/ally/enemy removes gold, with enemy adding an enemy and the other types removing it. It does **not** update `allies` or `visited`. `visited` is updated from `pos` percepts in `MinerArch.perceive`, and allies are updated from `tell ally_pos` messages; `cell(...,ally)` does not populate `allies`. `is_obstacle` treats known obstacles and out-of-bounds positions as blocked.

`UniqueBelsBB` keeps only one current belief for selected functors, normally `pos` and `carrying_gold`. `DiscardBelsBB` additionally rejects `cell` beliefs because those facts are already maintained in `LocalWorldModel`. Discarding `cell` beliefs does **not** discard map knowledge; the persistent map is in `MinerArch.model`.

`MinerArch` overrides mail processing to drain **all** messages in one cycle. Special `tell cell(x,y,type)` messages update the local map; `tell ally_pos(x,y)` records the sender's position; other messages use standard processing. On percept failure (`None`), it returns without changing the map: missing perception does not mean obstacles or gold disappeared. `cell` percepts update the map but are not added to the belief base. Only newly discovered gold generates `gold_found`. Default `AgArch` would process only one message per cycle; with five teammates broadcasting simultaneously, `MinerArch` can process all five immediately.

`GoldPriorityAgent` overrides `select_event` so the first `gold_found` event anywhere in the queue is selected; otherwise selection remains FIFO.

Procedural internal actions are:

- `ObstacleAction(x,y)`: checks the local map.
- `NextStepBFSAction(tx,ty,out_dir)`: performs breadth-first search from the current position, avoids known obstacles and out-of-bounds cells, tracks the first direction of a shortest path, binds `out_dir` or compares it with a constant, and returns `False` if position is unknown, already at target, or no path is known.

## Reference `dummy` team

`DummyDecisionAction` chooses commands in this order:

1. At depot while carrying gold → `drop`.
2. At carry limit → BFS toward depot.
3. Standing on known gold with space → `pick`.
4. Known gold exists with space → BFS toward nearest gold by Manhattan distance.
5. Otherwise → random non-obstacle direction.

Missing position/carrying percepts or failed BFS produce a random-direction fallback.

`create_dummy_team` builds six `GoldPriorityAgent` miners with `MinerArch`, `DiscardBelsBB`, `obstacle`, `next_step`, and `decide` internal actions, and a recursive `work` goal plan: decide → `do(command)` → repeat `work`. It uses no inter-agent communication and does not coordinate exploration; each miner relies on its own map.

## Fatigue and carry-limit experiment

`run_match` returns `scores`, `remaining_gold`, and `fatigue_stats = {percept_fails, action_fails}`. The experiment compares `carry_limit=1` against `carry_limit=3` for seeds `123`, `124`, and `125`, with fatigue both enabled and disabled.

- Larger loads reduce depot trips.
- Larger loads increase action/percept failure probability up to 0.5.
- The worksheet specifically asks how the score ratio between `limit=1` and `limit=3` changes when fatigue is disabled. Record the measured scores for seeds 123–125 with fatigue both `True` and `False`, compute the ratios, and compare them rather than inferring the result from one run.
- A single seed is insufficient because gold, obstacles, and starting positions are random.
- Other relevant map factors are depot distance, gold density and location, obstacle/path length, starting positions, and opposing-team competition.

`remaining_gold` sums gold left on the grid; it does not include gold still carried at the end.

## Custom coordinated-team assignment

Requirements are a unique `TEAM_PREFIX`, six miners and optionally one leader, use of `LocalWorldModel` and `send`/`broadcast`, and performatives:

- `tell`: share gold, obstacles, or positions;
- `achieve`: assign a goal/task;
- `untell`: retract stale information such as already-collected gold.

Broadcast content must be a tuple with the functor first. Avoid multiple miners targeting the same gold. Choose and justify a carrying limit. Test against `dummy` on seeds `101`–`105` with fatigue enabled.

A centralized leader can allocate work but is a coordination bottleneck/single point of failure. Decentralized broadcasting distributes knowledge but can produce stale or contradictory beliefs and duplicated targets when perception is unreliable. Fatigue directly affects perception/actions; message delivery itself is not assigned a failure probability.

## Final analytical questions

1. Distinguish `+`, `+!`, and `+?` using concrete B1–B6 examples.
2. Explain why remaining plan steps survive an environment action and why steps share `frame_env`: execution is paused, not discarded; shared bindings preserve consistent variables throughout the plan.
3. If `ensure_pick` has an empty context and `pick_fail_prob=0`, the recursive plan remains applicable even when no garbage exists; pickup/goal recursion cannot terminate logically. `max_internal_steps=12` only limits work per cycle and does not fix the plan.
4. Compare centralized leadership with broadcast map sharing under fatigue up to 0.5.
5. Reflection prompts ask for the most useful BDI concept, the largest B4/B7 obstacle, and the first improvement possible with another 30 minutes.

## Gold Miners lab protocol

- The lab takes **80 minutes plus follow-up team work**. Use Google Colab Python 3 and only the Python standard library. Save a copy and execute top-to-bottom. `B1`, `B2`, `B5`, and `B6` are read-only; `B3` is an example where only `verbose` may change; edit `B4` and `B7`. After changes, restart and rerun from `B1`; before submission, use **Restart and run all** and verify that `B1`–`B7` run without errors.
- For each of the six fatigue/carry-limit runs, record `remaining_gold` and `percept_fails`/`action_fails` alongside both scores. The custom team may be completed alone or by a team of up to four students; apply `TEAM_PREFIX` to all new classes and functions.

---

## Sources

- `class/2026_ENC_AI_Seminar_08_Gold_Miners_II.ipynb.zip` and `class/2026_ENC_AI_Seminar_08_Gold_Miners_II_ST.ipynb.zip`. The notebooks are substantively duplicates: same BDI code, environments, exercises, and questions. Notebook/archive names differ, and extracted cell 5 slightly rewords the B3 instruction (one says to record the cleaning-step count; the other says to focus on that count for the given implementation). Code cell 6 is identical.
