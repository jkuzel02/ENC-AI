# 07 — BDI, Procedural Reasoning Systems, and Jason

Sources: the BDI/PRS sections of `class/2026_Lekce_05_CZ_Deterministic_Planovani_BIDI.pdf` and `class/2026_Lekce_06_CZ_Neinformovane_metody_-_BDI_.pdf` (nearly identical and consolidated), `class/2026-ENC-AI-CZ_Seminar_07_BDI_Agenti.md`, and the BDI implementation portion of the Seminar 08 notebooks.

## Theoretical and practical reasoning

Theoretical reasoning affects what the agent believes about the world. Practical reasoning directly leads to actions and is inspired by human decision-making. It has two phases:

1. **Deliberation:** “What do we want to achieve?” For example, “Chci vystudovat” (“I want to study/graduate”).
2. **Means-ends reasoning:** “How do we want to achieve it?” For example, constructing a plan.

Both must fit within time constraints.

An **intention** is a state of the world the agent wants to achieve. It leads to actions intended to reach a target state, persists until achieved, believed impossible, or no longer justified, restricts further deliberation, and influences future thought. A **desire** is a motivational state and a potential candidate for an intention; it must compete with other relevant desires before a decision. Bratman's basketball example distinguishes merely wanting to play from intending to play: intention normally settles the matter and removes the need to keep weighing pros and cons.

## BDI variables and decision functions

The architecture explicitly represents beliefs `B`, desires `D`, and intentions `I`, with sets `Bel`, `Des`, and `Int`. At implementation level, intentions are selected plans from a plan library.

Formal decision functions are:


```text
options: 2^(Bel) × 2^(Int) → 2^(Des)
```


which generates possible desires from current beliefs and intentions;


```text
filter: 2^(Bel) × 2^(Des) × 2^(Int) → 2^(Int)
```


which selects new intentions from competing desires; and


```text
brf: 2^(Bel) × Per → 2^(Bel)
```


which updates beliefs using new percepts `Per`.

Means-ends reasoning determines how to achieve an intention using available actions. Its inputs are the goal/intention, current environment state represented by beliefs, and available actions; its output is a plan whose execution should achieve the goal.

**STRIPS (Nilsson and Fikes, 1971)** represents the world model as a set of first-order-logic formulas. Action schemas contain preconditions and effects: **Add** facts that become true and **Delete** facts that cease to be true. Planning finds differences between current and goal world states and reduces them by applying suitable actions. The slides note that it is sound in principle but often impractical because the algorithm gets lost in low-level details.

The agent planning function is:


```text
plan: 2^(Bel) × 2^(Int) × 2^(Ac) → Plan
```


Plan construction can use preprepared plans or a plan library. When scanning a library, test whether plan conditions match beliefs and whether plan effects match the goal/actions.

## BDI control loop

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

The stages are initialization/perception, deliberation and planning, execution of the first plan action followed by renewed perception, and reconsideration/validity checks. The inner loop stops when the plan is empty, the intention is achieved, or it becomes impossible. Reconsideration can generate new options/intentions; an unsound plan is regenerated.

![BDI reasoning cycle](img/bdi-reasoning-cycle.svg)

### Dedication and reconsideration

| Strategy | Behavior |
|---|---|
| Blind dedication | Continue until the goal is believed achieved. |
| Single-minded dedication | Continue until the goal is believed achieved or believed impossible. |
| Open-minded dedication | Retain the goal while believed possible; periodically reassess feasibility in light of circumstances. |

The formal stopping predicates are `succeeded(I,B)` (“I holds assuming B”) and `impossible(I,B)` (“I cannot hold given B”).

Deliberation takes time while the environment changes. Too little reconsideration can preserve an intention that no longer makes sense; constant reconsideration can spend all time deliberating and never execute intentions. `reconsider()` is cheaper than full decision-making but is effective only if it causes an actual intention change.

A **bold agent** deliberates only after finishing the current plan and is efficient when the world changes slowly. A **cautious agent** deliberates after every individual action and is better when the environment changes rapidly. Boldness is the number of actions before thinking again; environment-change rate is the number of changes per agent cycle; effectiveness is fulfilled intentions divided by all intentions.

## Procedural Reasoning System (PRS)

PRS originated with Georgeff et al. in the 1980s at Stanford and was the first attempt to implement BDI. Implementations named include AgentSpeak/Jason, Jam, Jack, and JADEX. Applications listed are OASIS (air-traffic control in Sydney), SPOC (single-point-of-contact organization of business processes), and SWARMM (military flight simulator).

Sensor data are processed into beliefs; desires are desired goals/states; intentions are selected plans from a library used to trigger actions. A PRS plan contains a **goal** (condition that should hold after execution), **context** (condition required to start), and **body** (actions). The body is not merely a linear sequence: it may contain goals such as `Achieve f`, `achieve f or g`, and `keep achieving f until g`.

The initial PRS state contains beliefs `B_0`, first-order Prolog atoms/formulas, a goal, and a top-level goal. The intention stack contains currently pursued/in-progress goals. Planning takes the goal at the top of the stack, searches the plan library for matching goals, checks which matching plans have contexts satisfied by current beliefs, and produces the current desires/options.

Original PRS used meta-plans (plans about plans that modify intentions), which were cumbersome. A modern approach assigns each plan a numeric expected-gain/utility value and chooses the maximum. Execution immediately runs the selected plan; execution may add subintentions to the stack; if the current plan fails, another available option is chosen rather than crashing.

### Jason beer-robot example

Initial beliefs and a rule are:

```text
available(beer,fridge).
limit(beer,10).
too_much(B) :-
    .date(YY,MM,DD)
    & .count(consumed(YY,MM,DD,_,_,_,B),QtdB)
    & limit(B,Limit)
    & QtdB > Limit.
```

The owner should not consume more than 10 beers per day. Main plans are:

- **`@h1`:** if beer is available and the daily limit is not exceeded, achieve `has(owner,beer)`: go to the fridge, open it, get beer, close it, go to the owner, hand in beer, and record consumption with date/time.
- **`@h2`:** if beer is not available, send the supermarket a request to order five beers and go to/wait at the fridge.
- **`@h3`:** if the daily limit is exceeded, construct and send the owner a refusal message stating the limit.

Movement plans: `@m1` does nothing if already at `P`; `@m2` uses `move_towards(P)` and pursues `!at(robot,P)` otherwise. Recovery plans add `available(beer,fridge)` and retry the original goal `!has(owner,beer)` when a supermarket delivery arrives, retract `available(beer,fridge)` when `stock(beer,0)` contradicts prior belief, and add it when `stock(beer,N)`, `N>0`, contradicts the absence of beer. The example demonstrates plan libraries, contexts, subgoals, belief updates, external communication, daily-limit reasoning, and recovery.

## AgentSpeak and Jason laboratory

Source: `class/2026-ENC-AI-CZ_Seminar_07_BDI_Agenti.md`. The exercise estimates 80 minutes and requires Java JRE/JDK and the Jason distribution.

### Setup and project structure

- Jason older than 3.2 includes jEdit with native AgentSpeak/Jason project support. An Eclipse module exists but is no longer developed; the worksheet recommends jEdit. Newer Jason versions can use Visual Studio Code according to the Jason tutorial.
- In jEdit, open `Plugins → Plugin Options → Jason` and set paths to `jason.jar` and `ant-libs`, then use the green arrow. For newer versions, run `jason mars.mas2j`; the executable is in `bin`.
- A `.mas2j` file defines the system name, communication infrastructure (the worksheet uses `Centralised`; Jason also supports JADE), main environment class, agent list, and optionally agent parameters.

### `cleaning-robots` environment

The example is a 7×7 grid with two robots: one collects garbage and one remains in the center and burns garbage brought to or located at its position.

| Action | Effect |
|---|---|
| `next(slot)` | Move agent to the next position. |
| `moveTowards(x,y)` | Move one position closer to coordinates `(x,y)`. |
| `pick(garb)` | Pick up garbage; may fail. |
| `drop(garb)` | Put garbage down. |
| `burn(garb)` | Burn garbage at agent `r2`'s location. |

Percepts are `pos(R,X,Y)` for robot `R` at `(X,Y)` and `garbage(R)` when garbage is at the robot's position.

The Java environment implements Jason's `Environment` class, typically using `GridWorldModel` for grids. Important methods are `init(String[])`, `executeAction(String ag, Structure action)`, and `updatePercepts()`. `init` initializes the environment; `executeAction` processes an agent action and its parameters; `updatePercepts` updates percepts sent to agents and is called after action processing. Cartago is mentioned as another environment framework but is not needed for the exercise.

### AgentSpeak beliefs, rules, and plans

An AgentSpeak program consists of rules, initial beliefs, plans, and goals. AgentSpeak is an interpreted language for BDI agents with syntax and unification similar to Prolog. Jason is its interpreter and also supports simple simulated environments.

Rules express relationships between beliefs or general world information:

```prolog
at(P) :- pos(P,X,Y) & pos(r1,X,Y).
```

AgentSpeak uses `&` between atoms rather than Prolog's comma, but rule use still performs unification and inference similarly to Prolog. Rules and other initial atoms form the initial belief set. Beliefs change during simulation and are automatically updated when the agent learns from the environment or another agent. A belief can have a source annotation:

```prolog
likes(peter, music)[source(martin)].
```

This means the agent believes Peter likes music because Martin told it; annotations can be unified like beliefs.

Every plan has the form:

```text
trigger : context <- body
```

1. **Trigger:** determines when the plan can activate. `+` means a belief was added, `-` removed, no prefix denotes a belief, `!` (for example `+!`) an achievement goal, and `?` a query goal. Examples are `+garbage(r1)` and `+!check(slots)`. Unification binds variables in the trigger for use in context and body.
2. **Context:** the condition after `:` must hold for plan applicability. For example, `+!ensure_pick(S) : garbage(r1)` requires garbage at `r1`. `not` means the agent does not believe the condition is true; `~` means the agent believes it is false.
3. **Body:** the sequence of actions after `<-`. Environment actions have no prefix, such as `pick(garb)`; internal agent actions begin with a dot, such as `.print("Hello world")`. Special actions include `!` or `?` before a plan to add a plan/query plan, `+`/`-` to add/remove beliefs, `-+` as a belief-update shortcut, and `?` to query the belief base.

![AgentSpeak plan anatomy](img/agentspeak-plan.svg)

A **query plan** is useful when required information is not directly in beliefs. For example, an agent in a living room wanting to know whether there is beer in the fridge must first move there. A context merely tests existing beliefs; a query plan is triggered to obtain information through further reasoning or action.

The practical tasks are to add another burning robot, make the cleaning robot carry garbage to the nearest burning robot, and add more cleaning robots while observing system behavior. Optional study opens `blocks-world`, a well-commented block-tower-building system. The checklist covers editor paths, successful compilation/visualization, understanding `init`/`executeAction`/`updatePercepts`, and the robot modifications. Final questions concern environment versus internal actions, plan context when false, and query plans versus context checks.

## BDI implementation in the Seminar 08 notebooks

The notebooks separate reusable agent reasoning (`BDIAgent`) from environment state and dynamics (`Environment`, `GridWorldModel`). Agents must not directly mutate internal environment state.

### Logic and belief representation

- `Var(name)` is a logical variable bound during unification; `Var("_")` is an anonymous wildcard not recorded in bindings.
- `Not(pattern)` is **negation as failure**: the agent does not believe the condition is provable. `StrongNot(f,args)` is **strong negation**: an explicit negative belief, queried as `~f(args)`.
- `Check` is a Python predicate evaluated over resolved variable bindings. `Belief(functor,args,source)` is an atomic fact with provenance (`percept`, `self`, or sender name). `BeliefPattern` is a query pattern and can also unify the source annotation. `Rule(head,body)` is Prolog-like `head :- body1 & body2 & ...`.
- `deref` follows existing bindings; `substitute` recursively resolves variables in tuples, lists, beliefs, patterns, and sources; `unify` handles equality, variables, and recursive tuple matching and returns bindings or `None`.
- `BeliefBase.add` prevents exact duplicates; `remove` deletes an exact belief; `remove_matching` deletes by pattern; `update`/`-+` removes beliefs with the same functor and arity before adding the new belief.
- Queries evaluate conjunctions left to right while threading bindings. Standard tuple queries use stored beliefs and backward-chaining rules. Rule variables are freshened during query expansion to avoid variable capture. Recursive query depth is capped; `depth > 8` returns no further results.

### Events, plans, and reasoning cycle

Events are `+` (belief added), `-` (belief removed), `+!` (achievement goal added), and `+?` (query goal added). A plan has `trigger : context <- body`; the trigger unifies with an event and the context must have at least one solution in `BeliefBase`. Plans are considered in registration order; the first applicable plan and first context solution are used.

Plan-body steps are `EnvAction` (send an action to the environment and end the current reasoning tick), `InternalCall` (execute a registered procedural action), `BeliefAction` (add/remove/update a belief and generate events), `GoalAction("!")` (add a subgoal), and `GoalAction("?")` (first query beliefs; if unresolved, create a local `+?` event and immediately attempt to find an applicable subplan, pushing it immediately if found; otherwise clear the current intention). Unknown internal actions raise `KeyError`; a failed internal action clears the current intention; an unachievable subgoal clears the current intention. Built-in internal actions include `print`, `send(receiver,performative,content)`, and `broadcast(performative,content)` to other team members.

`AgArch.perceive()` obtains current percepts and computes a diff against previous percepts: removed beliefs generate `-` events and added beliefs generate `+` events. If perception returns `None` because of sensor failure, it returns `[]` and does not erase existing knowledge. Default `check_mail()` processes only one message per cycle. `tell` adds a sender-sourced belief and `+` event; `untell` removes matching sender-sourced beliefs and generates `-` events; `achieve` creates a `+!` event.

`BDIAgent.reasoning_cycle()` performs `check_mail()`, `perceive()`, selects at most one pending event, finds an applicable plan and creates an intention if any, and executes internal/plan steps until one `EnvAction` is performed or `max_internal_steps = 12` is reached. Default event selection is FIFO. Intentions are stacks of plan steps paired with unification environments; remaining steps survive after an environment action, and all steps of one plan share `frame_env`, preserving consistent variable bindings. `_execute_step` ends the tick after an `EnvAction` even if the environment reports action failure.

Each `MASRunner` simulation tick performs `env.update_percepts()`, then `agent.reasoning_cycle()` for each agent, then `env.step_end()` and an optional callback. It routes direct messages by receiver name and broadcasts to teammates excluding the sender. Skipping earlier notebook cells commonly causes `NameError`.

### Cleaning-robot implementation details

The default 7×7 configuration (`seed=42`) has cleaner `r1` at `(0,0)`, burner `r2` at `(3,3)`, and garbage at `(0,2)`, `(2,1)`, `(5,0)`, `(1,5)`, `(6,4)`, `(4,6)`. Pick failure probability is 0.25; width, height, robots, garbage cells, seed, and failure probability are configurable.

`next("slot")` moves left-to-right through rows and wraps to the next row. `move_towards(x,y)` moves one axis-aligned step, changing `x` first and otherwise `y`. `pick("garb")` fails if already carrying or no garbage is present, otherwise has a 25% random failure chance; success removes one garbage unit and sets `carrying=True`. `drop("garb")` creates garbage at the current cell if carrying and clears the flag. `burn("garb")` only works for a burner at a cell containing garbage and increments `burned_total`.

Every robot receives `pos(R,X,Y)` for every robot; a robot receives `garbage(R)` only when garbage exists at its own position. `remaining_garbage()` counts garbage on the ground plus garbage currently carried. Rendering uses `G` for garbage, `.` for empty cells, robot names, and `*` when garbage shares a robot's cell.

The baseline cleaner starts with goal `check(slots)`. If no garbage, it advances to the next slot and repeats. If garbage exists and the cleaner is at `r2`, it continues to the next slot; if garbage exists away from `r2`, it pauses exploration. On newly perceived `garbage(r1)` away from `r2`, it recursively ensures pickup, moves to `r2`, drops garbage, advances, and resumes checking. `ensure_pick` repeats while garbage remains and terminates when garbage is gone; `move_to(P)` repeats `move_towards` until `at(P)`. The burner on `garbage(r2)` starts `ensure_burn`, repeatedly burns while garbage remains, and terminates when `Not(garbage(r2))` holds. Simulation runs at most 200 ticks and prints initial/final grids plus burned, remaining, and step counts.

`Not(("at","r2"))` prevents the cleaner from reacting to garbage already dropped at the burner's cell; without it, the cleaner could pick up the burner's garbage again and interfere with burning. Missing recursive termination can cause an infinite plan; `max_internal_steps=12` only limits work per cycle and does not repair an incorrect logical plan.

The multi-robot extension implements `NearestBurnerAction`, a procedural internal action that queries the cleaner's position and every `burner(B)` and its position, computes Manhattan distance `d=|CX-BX|+|CY-BY|`, and binds the nearest burner's name. Empty query results must return `False`, not index `[0]`. `build_general_cleaner` parameterizes the robot name, adds burner beliefs, and derives `at_any_burner` using `burner(B)` and `at(B)`. Tasks add burner `r3` at `(1,5)`, implement nearest-burner selection, and add cleaner `r4` at `(6,6)` in one-cleaner/two-burner and two-cleaner/two-burner variants. Manhattan distance matches `move_towards`; Euclidean distance would imply diagonal movement the environment does not implement. Successful completion is `zbývá: 0`, but speedup need not be exactly 2× because pickup failures are stochastic, distances differ, burners may be shared, and execution order/RNG consumption affect outcomes.

The Gold Miners II environment, local map extensions, and coordinated-team assignment are covered separately in [13-gold-miners-bdi.md](13-gold-miners-bdi.md).

## Additional Jason and laboratory details

### Beer-robot plan triggers and recovery

- `@h1`: `+!has(owner,beer) : available(beer,fridge) & not too_much(beer)`.
- `@h2`: the same trigger with context `not available(beer,fridge)`.
- `@h3`: the same trigger with context `too_much(beer) & limit(beer,L)`.
- Recovery uses `@a1 +delivered(beer,Qtd,OrderId)[source(supermarket)]` to add availability and retry `!has(owner,beer)`, `@a2 +stock(beer,0)` to retract availability, and `@a3 +stock(beer,N)`, `N>0`, to restore it.

### Seminar 07 outcomes and protocol

- Learning outcomes: configure jEdit for AgentSpeak/Jason; analyze and interpret BDI agent source code; describe a MAS using `.mas2j`; design and implement behavior changes based on percepts and defined actions. Download and unpack the official Jason distribution.
- Cleaning-lab protocol: run B3 with the original configuration and record the cleaning-step count; temporarily set `verbose=True` for both agents and then restore `verbose=False`. During B4 tasks, keep `seed=42` and `pick_fail_prob=0.25` unchanged. Every robot added to `config_custom` must also have a matching `agents_test` instance, otherwise it remains inactive.
- Reflection question: what was most difficult when moving from procedural Python to the logical, agent-based approach in AgentSpeak?

### Seminar 08 task protocol

- Tasks 4.1–4.3 require recording step counts for r3-only, nearest-burner, and cleaner variants A/B, computing their speedups, and completing all section 3–6 tables/questions.
