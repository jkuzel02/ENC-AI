# 06 — BDI, Procedural Reasoning Systems, and Jason

> **BDI in 20 seconds:** Instead of planning every tiny step from scratch like a puzzle solver, a **BDI agent** thinks a bit like a human. It keeps track of three things:
> - **B — Beliefs:** *what I think is true right now* (e.g., "the fridge has beer," "I'm at `(0,0)`").
> - **D — Desires:** *what I'd like to achieve* (e.g., "I want to graduate," "I want to play basketball").
> - **I — Intentions:** *what I actually committed to doing* (e.g., "I'm executing the plan to grab a beer right now").

*Why does this matter?* In the real world, things change while you think. BDI gives an agent a clean loop: **notice the world → pick a goal to commit to → pick a ready-made plan → take one step → re-check if the plan still makes sense.**

---

## 1. Theoretical vs practical reasoning (thinking vs deciding)

The lecture splits reasoning into two types:

- **Theoretical reasoning** updates what you *believe* is true about the world.
- **Practical reasoning** decides what to *do* next (inspired by human decision-making). It has two phases, both under time limits:
  1. **Deliberation — "What do I want?"** (e.g., *"Chci vystudovat"* / "I want to graduate").
  2. **Means-ends reasoning — "How do I get it?"** (e.g., picking or building a plan).

### Desire vs intention (Bratman's basketball example)

- A **desire** is just something you *would like* — a candidate goal competing with other desires.
- An **intention** is a goal you **actually commit to**. Once committed, it:
  - drives your actions toward that target state,
  - sticks around until it's achieved, believed impossible, or no longer justified,
  - stops you from constantly re-debating other options.

In **Bratman's basketball example**: *wanting* to play basketball leaves the decision open; *intending* to play settles the matter so you stop weighing pros and cons and just go play.

---

## 2. BDI building blocks (plain English first, notation second)

An agent stores sets of beliefs `Bel`, desires `Des`, and intentions `Int`. In real code, **intentions are simply selected plans** from a plan library.

| Function | Plain-English job | Formal signature |
|---|---|---|
| `brf(B, percept)` | **Belief revision:** update what I believe using what I just saw. | `brf: 2^(Bel) × Per → 2^(Bel)` |
| `options(B, I)` | **Generate options:** given my beliefs and current commitments, what desires are possible? | `options: 2^(Bel) × 2^(Int) → 2^(Des)` |
| `filter(B, D, I)` | **Commit:** choose which competing desires become active intentions. | `filter: 2^(Bel) × 2^(Des) × 2^(Int) → 2^(Int)` |
| `plan(B, I, Ac)` | **Means-ends:** turn active intentions into a plan using available actions `Ac`. | `plan: 2^(Bel) × 2^(Int) × 2^(Ac) → Plan` |

*(Here `2^(X)` just means "a set/subset of `X`." So `options` takes a set of beliefs and a set of intentions and returns a set of desires.)*

### How do you build a plan? (STRIPS vs plan libraries)

- **STRIPS (Nilsson and Fikes, 1971):** models the world as first-order-logic facts. Each action schema has **preconditions** (must be true before) and **effects**: **Add** facts that become true and **Delete** facts that stop being true. Planning tries to shrink the difference between current state and goal state.
  - *Catch:* sound in theory, often impractical in real life because it gets lost in low-level details.
- **Plan library (what BDI/PRS usually does):** keep pre-written recipes on hand. Check whether a plan's conditions match current beliefs and whether its effects match the goal.

---

## 3. The BDI control loop

Think of the loop as: **Look → Update beliefs → Pick a goal & plan → Do ONE step → Re-check the world.**

```text
B := B0; I := I0
while true do
    v := see()
    B := brf(B, v)
    D := options(B, I)
    I := filter(B, D, I)
    p := plan(B, I, Ac)
    while not (empty(p) or succeed(I,B) or impossible(I,B)) do
        a := hd(p)
        execute(a)
        p := tail(p)
        v := see()
        B := brf(B, v)
        if reconsider(I,B) then
            D := options(B,I)
            I := filter(B,D,I)
        endif
        if not sound(p,I,B) then
            p := plan(B,I,Ac)
        endif
    endwhile
endwhile
```

The inner loop executes one action (`hd(p)`) at a time and stops when the plan is empty, the intention succeeds, or it becomes impossible. If `reconsider()` says to re-think, it refreshes `D` and `I`. If the remaining plan is no longer valid (`not sound`), it replans.

![BDI reasoning cycle](img/bdi-reasoning-cycle.svg)

### How stubborn should the agent be? (dedication strategies)

| Strategy | Real-world feel | When does it stop pursuing a goal? |
|---|---|---|
| **Blind dedication** | *"I never quit!"* | Only when it believes the goal is achieved. |
| **Single-minded dedication** | *"I quit if it's hopeless."* | When achieved **or** believed impossible. |
| **Open-minded dedication** | *"I adapt if things change."* | Keeps the goal while possible, but periodically reassesses feasibility. |

Stopping predicates: `succeeded(I, B)` ("`I` holds assuming `B`") and `impossible(I, B)` ("`I` cannot hold given `B`").

### Bold vs cautious agents (the thinking-vs-acting tradeoff)

Thinking takes time while the world keeps changing:
- **Too little thinking** → wastes time chasing an outdated plan.
- **Too much thinking** → spends all its time deliberating and never acts.
- `reconsider()` is cheaper than full decision-making, and only pays off if it actually causes an intention change.

| Agent style | Behavior | Works best when… |
|---|---|---|
| **Bold agent** | Finishes the whole plan before deliberating again. | The world changes **slowly**. |
| **Cautious agent** | Deliberates after **every single action**. | The world changes **rapidly**. |

Metrics named in the lecture: **boldness** = actions executed before thinking again; **environment-change rate** = changes per agent cycle; **effectiveness** = fulfilled intentions ÷ all intentions.

---

## 4. Procedural Reasoning System (PRS) — BDI in practice

**PRS** (Georgeff et al., 1980s, Stanford) was the first real attempt to build BDI software.
- **Named implementations:** AgentSpeak/Jason, Jam, Jack, JADEX.
- **Real-world applications listed:** **OASIS** (air-traffic control in Sydney), **SPOC** (single-point-of-contact business process coordination), and **SWARMM** (military flight simulator).

### How PRS works

- Sensor data becomes **beliefs** (`B_0`, Prolog-like atoms/formulas).
- A **plan** has three parts: **goal** (what should hold after), **context** (what must be true to start), and **body** (steps — not just linear; can contain subgoals like `Achieve f`, `achieve f or g`, or `keep achieving f until g`).
- An **intention stack** holds currently active goals. Planning looks at the top goal, finds matching plans in the library whose **context** matches current beliefs, and produces the current desires/options.
- **Choosing between plans:** original PRS used **meta-plans** (plans about plans), which were clunky. A modern approach assigns each plan a numeric **expected-gain/utility** value and picks the highest.
- Execution runs the chosen plan immediately, can push subintentions onto the stack, and if a plan fails, picks another option instead of crashing.

### Concrete example: the Jason beer robot

*(This is the easiest way to see all of BDI/PRS working together in one real story.)*

A home robot serves beer to its owner, **maximum 10 beers per day**. It starts with these beliefs and rule:

```text
available(beer,fridge).
limit(beer,10).
too_much(B) :-
    .date(YY,MM,DD)
    & .count(consumed(YY,MM,DD,_,_,_,B),QtdB)
    & limit(B,Limit)
    & QtdB > Limit.
```

When the owner asks for a beer (`+!has(owner,beer)`), the robot picks **one of three plans** depending on its beliefs:

| Plan | Trigger & Context (when it applies) | What it does |
|---|---|---|
| **`@h1`** (normal) | `+!has(owner,beer) : available(beer,fridge) & not too_much(beer)` | Go to fridge, open, get beer, close, go to owner, hand it over, record consumption with date/time. |
| **`@h2`** (empty) | `+!has(owner,beer) : not available(beer,fridge)` | Ask the supermarket to order 5 beers, go to/wait at the fridge. |
| **`@h3`** (over limit) | `+!has(owner,beer) : too_much(beer) & limit(beer,L)` | Send the owner a refusal message stating the daily limit. |

**Helper movement plans:** `@m1` does nothing if already at `P`; `@m2` calls `move_towards(P)` and recursively pursues `!at(robot,P)`.

**Recovery plans (reacting to belief changes):**
- `@a1 +delivered(beer,Qtd,OrderId)[source(supermarket)]` → adds `available(beer,fridge)` and retries `!has(owner,beer)`.
- `@a2 +stock(beer,0)` → retracts `available(beer,fridge)`.
- `@a3 +stock(beer,N)` with `N > 0` → restores `available(beer,fridge)`.

*What this shows in action:* plan libraries, contexts, subgoals, belief updates, external communication, daily-limit reasoning, and automatic recovery when the world changes.

---

## 5. AgentSpeak and Jason laboratory (Seminar 07)

**What is AgentSpeak vs Jason?**
- **AgentSpeak** is the programming language for BDI agents (looks a bit like Prolog, using `&` instead of commas).
- **Jason** is the interpreter/platform that runs AgentSpeak agents inside a simulated environment.

*Source:* `class/2026-ENC-AI-CZ_Seminar_07_BDI_Agenti.md` (estimated 80 min; requires Java JRE/JDK + Jason distribution).

### Setup and `.mas2j` project file

- Jason `< 3.2` bundles **jEdit** with native support (`Plugins → Plugin Options → Jason`, set `jason.jar` and `ant-libs`, hit the green arrow). An Eclipse module exists but is no longer developed; the worksheet recommends jEdit. Newer Jason versions can run `jason mars.mas2j` (executable in `bin`) or use VS Code per the Jason tutorial.
- A `.mas2j` file defines: system name, communication infrastructure (`Centralised` in the lab; Jason also supports `JADE`), main environment class, agent list, and optional parameters.

### Writing an AgentSpeak agent: beliefs, rules, and plans

An AgentSpeak file holds **rules**, **initial beliefs**, **plans**, and **goals**.

- **Rules** connect beliefs:
  ```prolog
  at(P) :- pos(P,X,Y) & pos(r1,X,Y).
  ```
- **Beliefs** update automatically from perception or messages, and can carry a **source annotation**:
  ```prolog
  likes(peter, music)[source(martin)].
  ```
  *(means: I believe Peter likes music because Martin told me.)*
- **Plans** always follow one exact pattern:

```text
trigger : context <- body
```

1. **Trigger** (when this plan can wake up): `+` belief added, `-` belief removed, no prefix = belief, `!` (e.g. `+!`) = achievement goal, `?` = query goal. Example: `+garbage(r1)` or `+!check(slots)`. Unification binds variables for context and body.
2. **Context** (must be true right now to pick this plan): e.g., `+!ensure_pick(S) : garbage(r1)`. `not` = *I don't believe it's true*; `~` = *I believe it's false*.
3. **Body** (what to do):
   - No prefix = **environment action** (e.g., `pick(garb)`).
   - Leading dot `.` = **internal agent action** (e.g., `.print("Hello world")`).
   - Special ops: `!` subgoal, `?` query belief base / query plan, `+`/`-` add/remove belief, `-+` belief update shortcut.

![AgentSpeak plan anatomy](img/agentspeak-plan.svg)

**Context check vs query plan:** a *context* only checks what the agent **already** believes. A **query plan** (`+?`) is for when the agent doesn't know yet and has to *go find out* (e.g., sitting in the living room and needing to walk to the fridge to check for beer).

### The `cleaning-robots` world (7×7 grid)

Two robots: `r1` collects garbage; `r2` stays in the center and burns it.

| Action | Effect |
|---|---|
| `next(slot)` | Move to the next grid cell. |
| `moveTowards(x,y)` | Step one cell closer to `(x,y)`. |
| `pick(garb)` | Pick up garbage (may fail). |
| `drop(garb)` | Put garbage down. |
| `burn(garb)` | Burn garbage at `r2`'s location. |

Percepts: `pos(R,X,Y)` (where robot `R` is) and `garbage(R)` (garbage at `R`'s cell).

**Java environment (`Environment` / `GridWorldModel`):**
- `init(String[])` — sets up the world.
- `executeAction(String ag, Structure action)` — runs an agent's action.
- `updatePercepts()` — sends updated percepts after each action.
- *(Cartago is mentioned as an alternative framework, not needed here.)*

**Lab tasks & checklist:**
- Add another burning robot, make the cleaner carry garbage to the nearest burner, add more cleaning robots and observe. Optional: inspect `blocks-world` (well-commented tower-building demo).
- Learning outcomes: configure jEdit, interpret BDI source code, describe a MAS via `.mas2j`, design behavior changes from percepts/actions.
- Checklist: editor paths, compilation/visualization, `init`/`executeAction`/`updatePercepts`, robot modifications.
- Final questions: environment vs internal actions, what happens when context is false, query plans vs context checks, and reflection on moving from procedural Python to logical AgentSpeak.

---

## 6. How BDI is built in Python (Seminar 08 notebooks)

The notebooks cleanly separate the **brain** (`BDIAgent`) from the **world** (`Environment`, `GridWorldModel`). Agents never directly edit environment internals.

### A. Logic & belief base

| Piece | What it does |
|---|---|
| `Var(name)` / `Var("_")` | Logical variable bound during unification; `"_"` is an anonymous wildcard. |
| `Not(pattern)` | **Negation as failure** — not believed provable. |
| `StrongNot(f, args)` | **Strong negation** — explicit negative belief (`~f(args)`). |
| `Check` | Python predicate checked over resolved bindings. |
| `Belief(functor, args, source)` | Atomic fact with provenance (`percept`, `self`, or sender). |
| `BeliefPattern` | Query pattern (can also unify the source annotation). |
| `Rule(head, body)` | Prolog-like `head :- body1 & body2 & …`. |
| `deref` / `substitute` / `unify` | Follow bindings / replace variables recursively / match terms and return bindings or `None`. |
| `BeliefBase` | `add` (no exact dupes), `remove` (exact), `remove_matching` (pattern), `update`/`-+` (drop same functor/arity then add). |

Queries run left to right threading bindings, freshen rule variables to avoid capture, and cap recursion at `depth > 8`.

### B. Events, plans, and one reasoning tick

- **Events:** `+` (belief added), `-` (belief removed), `+!` (achievement goal), `+?` (query goal). Plans are checked in registration order; first matching trigger + first working context solution wins.
- **Body step types:**
  - `EnvAction` — sends action to environment and **ends the current tick** (even if the environment reports failure).
  - `InternalCall` — runs a registered Python internal action (unknown → `KeyError`; failure → clears current intention). Built-ins: `print`, `send(receiver, performative, content)`, `broadcast(performative, content)`.
  - `BeliefAction` — add/remove/update belief (generates events).
  - `GoalAction("!")` — push achievement subgoal (unachievable → clears current intention).
  - `GoalAction("?")` — query beliefs first; if unresolved, fire local `+?` subplan immediately; else clear current intention.
- **`AgArch.perceive()`:** diffs new percepts vs old (`-` for removed, `+` for added). On sensor failure (`None`), returns `[]` without wiping knowledge.
- **`check_mail()`:** default handles 1 message per cycle (`tell` adds sender-sourced belief + `+`; `untell` removes + `-`; `achieve` creates `+!`).
- **`BDIAgent.reasoning_cycle()`:** `check_mail()` → `perceive()` → pick at most 1 pending event (FIFO) → match plan → run steps until 1 `EnvAction` or `max_internal_steps = 12`. Intentions are stacks of `(step, frame_env)` sharing variable bindings across a plan.
- **`MASRunner` tick:** `env.update_percepts()` → `agent.reasoning_cycle()` for each agent → `env.step_end()` + optional callback. Routes direct messages and broadcasts (excluding sender). *(Skipping earlier notebook cells commonly triggers `NameError`.)*

### C. Cleaning-robot details & multi-robot tasks

- **Default 7×7 grid (`seed=42`):** cleaner `r1` at `(0,0)`, burner `r2` at `(3,3)`, garbage at `(0,2)`, `(2,1)`, `(5,0)`, `(1,5)`, `(6,4)`, `(4,6)`. `pick_fail_prob = 0.25`. Max 200 ticks. Rendering: `G` garbage, `.` empty, robot name, `*` robot on garbage.
- **Actions:** `next("slot")` (row-major wrap), `move_towards(x,y)` (`x` first then `y`), `pick("garb")` (fails if carrying, no garbage, or 25% RNG), `drop("garb")`, `burn("garb")` (burner + garbage only; increments `burned_total`).
- **Percepts:** everyone sees `pos(R,X,Y)` for every robot; `garbage(R)` only at a robot's own cell. `remaining_garbage()` = ground + carried.
- **Cleaner & burner logic:**
  - Cleaner starts with `check(slots)`. On `garbage(r1)` with **`Not(("at","r2"))`**, pauses checking, runs `ensure_pick`, moves to `r2`, drops, advances, resumes. Without `Not(("at","r2"))`, it would pick back up the garbage it just dropped for the burner!
  - Burner on `garbage(r2)` runs `ensure_burn` until `Not(garbage(r2))`. Missing recursion stop condition causes infinite plans (`max_internal_steps = 12` only caps one cycle).
- **Multi-robot extension:** `NearestBurnerAction` queries cleaner position + every `burner(B)` position, computes **Manhattan distance** `d = |CX-BX| + |CY-BY|` (matches axis-aligned `move_towards`; Euclidean would imply illegal diagonals), and binds the nearest burner (returning `False` on empty results instead of indexing `[0]`). `build_general_cleaner` parameterizes the cleaner and derives `at_any_burner`.
- **Tasks 4.1–4.3 & protocol:**
  - Add burner `r3` at `(1,5)`, implement nearest-burner selection, add cleaner `r4` at `(6,6)` (1-cleaner/2-burner and 2-cleaner/2-burner variants).
  - Run B3 with default config and record steps; temporarily toggle `verbose=True` then back to `False`; keep `seed=42` and `pick_fail_prob=0.25` during B4; every robot added to `config_custom` needs a matching `agents_test` instance or it stays inactive.
  - Completion = `zbývá: 0`. Speedup need not be 2× (stochastic pickup failures, differing distances, shared burners, RNG/order effects). Record step counts, compute speedups, and fill section 3–6 tables/questions.

## 7. Gold Miners II and BDI team coordination (theory)

- Competitive `12×12` grid, depot at `(6, 6)`, ~12% obstacles, 28 gold units, up to 6 miners/team (+ optional leader). Points only count when dropped at the depot; max carry = `3`.
- **Fatigue:** higher load lowers depot trips, **but raises action/percept failure probability**:

```text
p_fatigue(c) = 0.1 + (0.4 / 3) · clamp(c, 0, 3)
```

| Carried gold | Failure chance |
|---:|---:|
| 0 | `0.10` |
| 1 | `0.233…` |
| 2 | `0.367…` |
| 3 | `0.50` |

![Gold Miners collection cycle](img/gold-miners-environment.svg)

Key coordination concepts:
- **Separate world map from belief base:** store persistent grid facts (`obstacle`, `gold`, `enemy`) in a `LocalWorldModel` instead of flooding the belief base.
- **Sensor failure handling:** when a percept is `None`, keep existing map knowledge — missing data doesn't mean obstacles/gold vanished.
- **Event priority & mail:** drain **all** teammate messages per cycle (instead of just 1) and prioritize `gold_found` events over FIFO.
- **Carry-limit tradeoff:** carrying more reduces trips to the depot, but increases fatigue failure probability up to `50%`.
- **Centralized leader vs decentralized broadcast:**
  - **Leader:** cleaner task allocation, *but* bottleneck / single point of failure.
  - **Broadcast (`tell` / `achieve` / `untell`):** no single point of failure, *but* risks stale/contradictory beliefs and duplicate targets.

---

## Test-me Questions

### Core BDI concepts

1. What is the difference between **theoretical** and **practical** reasoning? What are the two phases of practical reasoning?
2. Using Bratman's basketball example, explain how a **desire** differs from an **intention**.
3. In plain English, what do `brf`, `options`, `filter`, and `plan` each do inside a BDI agent?
4. How does **STRIPS** represent actions, and why do BDI/PRS systems usually prefer a **plan library** instead?
5. Walk through the BDI control loop in plain words. When does the inner loop stop?
6. Compare **blind**, **single-minded**, and **open-minded** dedication. When is a **bold** agent better than a **cautious** agent?

### PRS and the beer robot

7. What are the three parts of a PRS plan? What lives on the **intention stack**?
8. In the beer-robot example, what decides whether `@h1`, `@h2`, or `@h3` runs? How do the recovery plans handle supermarket deliveries and stock changes?

### AgentSpeak, Jason, and Python implementation

9. Explain `trigger : context <- body` in AgentSpeak. What is the difference between `not` and `~`, and between an environment action and a dot-prefixed internal action?
10. When do you need a **query plan** (`+?`) instead of just a **context** check?
11. In the Python `cleaning-robots` world, why does the cleaner need `Not(("at","r2"))`? Why does `NearestBurnerAction` use Manhattan distance instead of Euclidean distance?
12. Why doesn't doubling the number of cleaners automatically double the speed (`2×` speedup)?

### Gold Miners II coordination

13. What is the tradeoff between carrying **1** vs **3** gold units under fatigue?
14. Why should a **sensor failure (`None`)** *not* erase map beliefs?
15. Compare a **centralized leader** vs **decentralized broadcasting** for team coordination.

---

## Sources

- BDI/PRS sections of `class/2026_Lekce_05_CZ_Deterministic_Planovani_BIDI.pdf` and `class/2026_Lekce_06_CZ_Neinformovane_metody_-_BDI_.pdf` (nearly identical and consolidated).
- `class/2026-ENC-AI-CZ_Seminar_07_BDI_Agenti.md` (AgentSpeak/Jason lab, `cleaning-robots`, `.mas2j`).
- BDI implementation portion of the Seminar 08 notebooks (`2026_ENC_AI_Seminar_08_Gold_Miners_II.ipynb.zip` and `_ST` variant).
