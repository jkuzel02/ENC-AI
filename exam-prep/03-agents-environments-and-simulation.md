# 03 — Agents, environments, simulation, and problem formulation

## Agent types

| Type | Defining behavior | Source example |
|---|---|---|
| Simple reflex | Reacts directly to current percepts; ignores past and future. Uses condition–action rules. | Thermostat turns on heating when temperature falls. |
| Model-based reflex | Maintains an internal environment model and uses previous states for partial observability. | Mobile robot remembers room position after temporary signal loss. |
| Goal-based | Uses percepts/state plus a long-term goal; plans actions toward it. | Autonomous vehicle plans a route to its destination. |
| Utility-based | Distinguishes how preferable competing goal-satisfying outcomes are. | *Added example (outside `class/`):* Navigation/autonomous vehicle chooses among routes reaching the same destination by balancing travel time, safety, and fuel/energy cost. *(Source gap: Lecture 3 duplicates the goal-based definition and supplies no utility example.)* |
| Learning | Improves from experience and feedback, optimizing behavior over time. | Chess program improves from lost games. |

Additional review categories are random agents, reflex agents without a plan, and goal-/utility-oriented agents with a plan. Agents obtain information through **sensors** and affect the environment through **effectors/actuators**.

![Five agent types](img/agent-types.svg)

## Essential elements and environment properties

Five key elements needed for agent activity are perception, actions, goals, an environment model, and decision-making. An **environment** is everything surrounding the agent with which it can interact through sensors/perception and effectors/actions.

1. **Observability**
   - **Fully observable:** all relevant information is available; reduces the need for internal state and uncertainty handling. *Example:* chess.
   - **Partially observable:** only limited percepts are available; requires both internal state and uncertainty handling. *Example:* poker.

2. **Stochasticity**
   - **Deterministic:** predictable action result; agents need less uncertainty handling. *Example:* Rubik's cube.
   - **Stochastic:** probabilistic result; agents must handle uncertainty. *Example:* dice game.

3. **Sequentiality**
   - **Episodic:** each decision (episode) is independent of previous and future ones; the agent only needs to react to the current situation, with no need to remember past actions or plan ahead across episodes. *Examples:* a vacuum cleaner cleaning rooms independently (Lecture 3), or image analysis / component-sorting robot from the classification table below.
   - **Sequential (non-episodic):** current actions change future states, constraints, and available options, so a choice made now has lasting consequences and the agent must think ahead (plan). *Examples:* autonomous vehicle decisions affecting later driving, chess, poker, or medical diagnosis.

4. **Dynamism**
   - **Static:** environment does not change during decision-making; decision time is not limited and future-state estimation is unnecessary. *Example:* Sudoku (noted below).
   - **Dynamic:** environment can change while the agent reasons; decision time is limited and future states must be estimated. *Example:* autonomous driving.

5. **Granularity**
   - **Discrete:** states, steps, and moves are divided into clearly separated, countable units; the decision process is generally simpler because the state/action space can be enumerated or searched directly. *Example:* chess (moves restricted to fixed board squares).
   - **Continuous:** states and/or actions vary smoothly without clearly separated steps (for example, continuous position and control parameters such as yaw, pitch, and roll); the decision process is more complex. *Example:* drone flight in open space.

    > A continuous environment can be approximated as discrete by choosing a **sampling resolution** (for example, dividing 3D airspace into 1 m cubic cells vs. larger street-level cells). Coarser resolution shrinks the state space and speeds up computation, but loses detail; finer resolution is more accurate but more expensive. *(See also the delivery-drone simplification section below.)*

A further **semi-dynamic** category changes with time, but changes depend on agent actions. Decision time need not be limited, but future states must be estimated; inventory and stock examples are given. Granularity can also be changed by sampling size/resolution.

![Environment properties comparison](img/environment-properties.svg)

### Source classification table

| Environment | Observability | Stochasticity | Sequentiality | Dynamics | Granularity |
|---|---|---|---|---|---|
| Chess without clock | Full | Deterministic | Sequential | Static | Discrete |
| Chess with clock | Full | Deterministic | Sequential | Semi-dynamic | Discrete |
| Poker | Partial | Stochastic | Sequential | Static | Discrete |
| Backgammon | Full | Stochastic | Sequential | Static | Discrete |
| Taxi control | Partial | Stochastic | Sequential | Dynamic | Continuous |
| Medical diagnosis | Partial | Stochastic | Sequential | Dynamic | Continuous |
| Image analysis | Full | Deterministic | Episodic | Semi-dynamic | Continuous |
| Component-sorting robot | Partial | Stochastic | Episodic | Dynamic | Continuous |
| Washer control | Partial | Stochastic | Sequential | Dynamic | Continuous |
| Interactive English teacher | Partial | Stochastic | Sequential | Dynamic | Discrete |

These are the source deck's classifications.

## Real-world environments and simplification

A real-world environment is characterized as continuous + stochastic + dynamic + sequential + partially observable. Two deployment strategies are modifying the environment to a simpler form (for example, a production line that eliminates most random influences on a robotic arm) or simplifying the problem formulation to reduce state space and computational complexity.

The autonomous delivery-drone exercise classifies the environment as partially observable, stochastic, sequential, dynamic, and continuous. Actions include yaw around the vertical axis, pitch forward/backward, roll sideways, and forward/backward, lateral, and vertical movement; action parameters are continuous.

Simplification techniques include discretizing the environment into a grid (for example 1 m cubic cells), changing resolution (streets rather than cubes), ignoring some real obstacles such as rooftop antennas, ignoring stochastic influences such as random wind gusts, simplifying the action space to a few basic actions, and ignoring environment dynamics not caused by the agent such as wind changes or flying birds.

## Simulation and performance evaluation

Why simulate environments before deploying agents?

- **Safe testing:** controlled environment with no risk of real-world damage or high cost.
- **Skill improvement:** agents can learn and improve without interacting with the real world.
- **Reproducibility:** repeatable conditions make comparing different agents fair.
- **Variety of environments:** test across static/dynamic and deterministic/nondeterministic setups.
- **Fast iteration:** rapid repeated runs speed up development and training.

### Basic simulation loop (`Run-Environment`)

Inputs: initial `state`, `Update-Fn` (environment transition function), `agents`, and `termination` (stopping predicate).

```text
procedure Run-Environment(state, Update-Fn, agents, termination)
  repeat
    for each agent in agents do
      Percept[agent] ← Get-Percept(agent, state)
    end
    for each agent in agents do
      Action[agent] ← Program[agent](Percept[agent])
    end
    state ← Update-Fn(Action, agents, state)
  until termination(state)
```

> **Why two loops?** Every agent perceives the **same** current `state` before any action is chosen. Then all actions are computed, and only afterward does `Update-Fn` advance the environment to the next state.

### Performance evaluation (`Run-Eval-Environment`)

Adds one extra input (`Performance-Fn`) and a `scores` vector (one entry per agent, initialized to `0`):

```text
function Run-Eval-Environment(state, Update-Fn, agents, termination, Performance-Fn)
  scores ← [0, ..., 0]   // one score per agent
  repeat
    for each agent in agents do
      Percept[agent] ← Get-Percept(agent, state)
    end
    for each agent in agents do
      Action[agent] ← Program[agent](Percept[agent])
    end
    state ← Update-Fn(Action, agents, state)
    scores ← Performance-Fn(scores, agents, state)
  until termination(state)
  return scores
```

![Agent–environment loop](img/agent-environment-loop.svg)

## Problem formulation

A precise formulation defines the inputs and conditions needed to solve the problem:

| Element | Meaning/example |
|---|---|
| Initial state | Starting environment; chess piece positions. |
| Possible actions | Actions available to the agent; Sudoku numbers inserted into empty cells according to rules. |
| Transition function | Resulting state after an action; chess movement rules. |
| Goal state | Desired state; traveling-salesperson visits all cities and returns. |
| Success criterion | Assesses goal achievement and solution quality; TSP (Traveling Salesman Problem) minimizes total distance. |
| Constraints | Additional conditions; meeting scheduling must respect participants' availability. |

A **well-defined problem** clearly specifies all key elements. Sudoku has a partially filled grid, insertion into empty cells, a correctly filled grid as goal, and satisfaction of all rules as criterion. TSP has city locations/distances, possible routes, visits to all cities, and minimum route length. An **ill-defined problem** leaves elements vague: “Find the best business idea” does not define business type, resources, or whether “best” means immediate profit, rapid wealth, long-term sustainability, financial success, social impact, or growth speed.

![Problem formulation using TSP](img/problem-formulation.svg)

| Problem type | Knowledge/implication | Example and listed algorithms |
|---|---|---|
| Single-state | Complete state/environment knowledge and exact action effects; any action sequence's resulting state can be computed. | Welding robot with sensors/protective cage; Dijkstra, A*. |
| Multi-state | Unknown current state due to partial observability/uncertainty; agent may occupy several possible states. | Diagnosis from fever/cough: influenza, pneumonia, COVID; Minimax, POMDP (Partially Observable Markov Decision Process). |
| Stochastic | One action has multiple probabilistic outcomes; choose to minimize risk or maximize expected benefit. | Crop selection under uncertain weather/yield; MDP (Markov Decision Process), Q-learning, Monte Carlo tree search. |
| Exploratory | Environment and action effects initially unknown; active exploration and learning required. | Exploration robot; Random Walk, Thompson Sampling, Upper Confidence Bound. |

The search-problem data structure is:

```text
Problem:
    Initial-State
    Operators
    Goal-Test
    Path-Cost-Function
```

A `Problem` instance is input to a search algorithm; the output is a solution. Search algorithms and their evaluation are covered in [04-uninformed-search.md](04-uninformed-search.md) and [05-informed-search.md](05-informed-search.md).

## Additional agent and simulation details

- **Environment dynamics:** static example: Sudoku, where the environment does not change by itself, only through the player's actions. In the semi-dynamic inventory example, stock decreases only when the agent/customer places an order; time matters because the agent must decide when to order.
- **Decision-making and planning:** decision-making is the choice of a concrete action at a given moment. Random agents choose completely at random; reflex agents use the current state, possibly the past, without a plan; goal-/utility-oriented agents use a plan. Creating a plan requires a problem model and a planning algorithm. Discrete-environment models include a transition system, MDP, and POMDP.

## Vacuum World, PEAS, and agent architectures (theory)

In the **3×3 Vacuum World** (Russell & Norvig):
- **Performance:** `+10` clean dirty cell, `-1` move or clean clean cell, `-5` extra for hitting a wall (`-6` total).
- **Environment:** `3×3` grid; each cell is clean (`0`) or dirty (`1`); position `(r, c)`.
- **Actuators:** `UP`, `DOWN`, `LEFT`, `RIGHT`, `CLEAN`, `NOOP`.
- **Sensors:** **local percept only** — `(r, c, is_dirty)`.

State-space vs percept-space size:
- **3×3 full states:** `9 × 2^9 = 4,608` (vs only `3×3×2 = 18` local percepts).
- **4×4 full states:** `16 × 2^16 = 1,048,576`.

![Vacuum World and patrol route](img/vacuum-world.svg)

| Agent | Internal state? | How it picks actions | Strength / weakness |
|---|---|---|---|
| **Random** | No | Uniform random action, ignores percept | Weakest baseline |
| **Simple Reflex** | No | Dirty → `CLEAN`; else random move | Reacts locally, but wanders, revisits cells, hits walls |
| **Model-Based** | Yes (`target_index`, `memory_grid`) | Follows fixed snake patrol, cleans dirty cells | Systematic coverage, higher score |

- **Static vs dynamic dirt:** if dirt can reappear dynamically (e.g., `p_spawn = 0.05` per step), a fixed route assuming cleaned cells stay clean forever fails — the agent must **revise beliefs** and keep revisiting cells.

## Test-me Questions

### Agents and environments

1. How do sensors and actuators connect an agent to its environment? What five elements does the agent need to act?
2. How do random, simple reflex and model-based reflex agents choose an action? Which could handle a temporary loss of position data, and why?
3. Two routes reach the same destination. How would a goal-based agent and a utility-based agent choose between them? How could a learning agent improve over time?
4. What is the difference between choosing an action now and planning ahead? What does an agent need to create a plan?
5. Explain the five environment properties using examples from the classification table. How does adding a clock change chess?
6. Why is poker partially observable while backgammon is fully observable? Can both be stochastic?
7. How do static, semi-dynamic and dynamic environments differ? Use Sudoku, inventory and taxi control.

### Simplification and simulation

8. Classify the delivery drone’s environment along all five properties. What do yaw, pitch and roll control? How else can the drone move?
9. How can you simplify the environment itself or the problem model? What do you gain and lose by using larger grid cells or ignoring wind and obstacles?
10. Why simulate before deployment? How do repeated runs help agents learn and make comparisons fair?
11. What inputs does `Run-Environment` need? Why collect every percept before choosing actions? When does the state update and when does the loop stop?
12. What does `Run-Eval-Environment` add? How are scores initialized, updated and returned?

### Problem formulation

13. Define the initial state, actions, transition function, goal, success criterion and constraints for Sudoku or the traveling-salesperson problem.
14. Why is “Find the best business idea” ill-defined? What would you need to specify to compare two ideas?
15. How do single-state, multi-state, stochastic and exploratory problems differ in what the agent knows? Give an example and an algorithm for each.
16. What are the four fields of a `Problem` instance? What does the search algorithm return?

### Vacuum World and PEAS

17. Define **PEAS** for the 3×3 Vacuum World.
18. How big is the full state space for 3×3 vs 4×4 grids?
19. Why does **Simple Reflex** usually score lower than **Model-Based** even though both clean dirty cells immediately?
20. What breaks when **dirt spawns dynamically**?

---

## Sources

- `class/Lekce_03-Uvod_do_agentu_a_Vlastnosti_prostredi.pdf`; repeated agent/environment material in Lecture 4 is consolidated with the fuller Lecture 3 definitions.
- `class/2026_ENC_AI_Seminar_05_Lab_Worksheet.ipynb.zip` and `_Ex` variant (Vacuum World PEAS and theory extracted).
