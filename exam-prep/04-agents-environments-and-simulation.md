# 04 — Agents, environments, simulation, and problem formulation

Source: `class/Lekce_03-Uvod_do_agentu_a_Vlastnosti_prostredi.pdf`; repeated agent/environment material in Lecture 4 is consolidated with the fuller Lecture 3 definitions.

## Agent types

| Type | Defining behavior | Source example |
|---|---|---|
| Simple reflex | Reacts directly to current percepts; ignores past and future. Uses condition–action rules. | Thermostat turns on heating when temperature falls. |
| Model-based reflex | Maintains an internal environment model and uses previous states for partial observability. | Mobile robot remembers room position after temporary signal loss. |
| Goal-based | Uses percepts/state plus a long-term goal; plans actions toward it. | Autonomous vehicle plans a route to its destination. |
| Utility-based | Distinguishes how preferable competing goal-satisfying outcomes are. | The extracted Lecture 3 text duplicates the goal-based definition and supplies no clear utility example; this is a source gap. |
| Learning | Improves from experience and feedback, optimizing behavior over time. | Chess program improves from lost games. |

Additional review categories are random agents, reflex agents without a plan, and goal-/utility-oriented agents with a plan. Agents obtain information through **sensors** and affect the environment through **effectors/actuators**.

## Essential elements and environment properties

Five key elements needed for agent activity are perception, actions, goals, an environment model, and decision-making. An **environment** is everything surrounding the agent with which it can interact through sensors/perception and effectors/actions.

| Property | Distinction | Consequence and examples |
|---|---|---|
| Observability | Fully observable: all relevant information available; partially observable: only limited percepts. | Full observability reduces the need for internal state/uncertainty handling; partial observability requires both. Chess versus poker. |
| Stochasticity | Deterministic: predictable action result; stochastic: probabilistic result. | Deterministic agents need less uncertainty handling; stochastic agents must handle it. Rubik's cube versus dice game. |
| Sequentiality | Episodic: actions depend only on the current episode; sequential: current actions affect future situations. | Vacuum cleaner cleaning rooms independently versus autonomous vehicle decisions affecting later driving. |
| Dynamism | Static: environment does not change during decision-making; dynamic: it can change while the agent reasons. | Static: decision time is not limited and future-state estimation is unnecessary. Dynamic: decision time is limited and future states must be estimated; autonomous driving is the source example. |
| Granularity | Discrete: separated steps/states; continuous: smooth without clear steps. | Discrete is generally simpler; continuous is more complex. Chess versus drone flight. |

A further **semi-dynamic** category changes with time, but changes depend on agent actions. Decision time need not be limited, but future states must be estimated; inventory and stock examples are given. Granularity can also be changed by sampling size/resolution.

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

Simulation provides safe, controlled testing without damage or high real-world cost, skill improvement without real-world interaction, reproducible conditions for comparing agent performance, testing of static/dynamic and deterministic/nondeterministic environments, and fast iteration for development and training.

```text
repeat
    for each agent:
        Percept[agent] <- Get-Percept(agent, state)
    for each agent:
        Action[agent] <- Program[agent](Percept[agent])
    state <- Update-Fn(actions, agents, state)
until termination(state)
```

All percepts are collected before actions; the environment state is then updated. The evaluation extension initializes one score per agent, initially zero, computes `scores <- Performance-Fn(scores, agents, state)` after each state update, stops on `termination(state)`, and returns scores.

![Agent–environment loop](img/agent-environment-loop.svg)

## Problem formulation

A precise formulation defines the inputs and conditions needed to solve the problem:

| Element | Meaning/example |
|---|---|
| Initial state | Starting environment; chess piece positions. |
| Possible actions | Actions available to the agent; Sudoku numbers inserted into empty cells according to rules. |
| Transition function | Resulting state after an action; chess movement rules. |
| Goal state | Desired state; traveling-salesperson visits all cities and returns. |
| Success criterion | Assesses goal achievement and solution quality; TSP minimizes total distance. |
| Constraints | Additional conditions; meeting scheduling must respect participants' availability. |

A **well-defined problem** clearly specifies all key elements. Sudoku has a partially filled grid, insertion into empty cells, a correctly filled grid as goal, and satisfaction of all rules as criterion. TSP has city locations/distances, possible routes, visits to all cities, and minimum route length. An **ill-defined problem** leaves elements vague: “Find the best business idea” does not define business type, resources, or whether “best” means immediate profit, rapid wealth, long-term sustainability, financial success, social impact, or growth speed.

| Problem type | Knowledge/implication | Example and listed algorithms |
|---|---|---|
| Single-state | Complete state/environment knowledge and exact action effects; any action sequence's resulting state can be computed. | Welding robot with sensors/protective cage; Dijkstra, A*. |
| Multi-state | Unknown current state due to partial observability/uncertainty; agent may occupy several possible states. | Diagnosis from fever/cough: influenza, pneumonia, COVID; Minmax, POMDP. |
| Stochastic | One action has multiple probabilistic outcomes; choose to minimize risk or maximize expected benefit. | Crop selection under uncertain weather/yield; MDP, Q-learning, Monte Carlo tree search. |
| Exploratory | Environment and action effects initially unknown; active exploration and learning required. | Exploration robot; Random Walk, Thompson Sampling, Upper Confidence Bound. |

The search-problem data structure is:

```text
Problem:
    Initial-State
    Operators
    Goal-Test
    Path-Cost-Function
```

A `Problem` instance is input to a search algorithm; the output is a solution. Search algorithms and their evaluation are covered in [05-uninformed-search.md](05-uninformed-search.md) and [06-informed-search.md](06-informed-search.md). The vacuum-world PEAS specification is in [11-vacuum-world-and-agent-architectures.md](11-vacuum-world-and-agent-architectures.md).

## Additional agent and simulation details

- **Environment dynamics:** static example: Sudoku, where the environment does not change by itself, only through the player's actions. In the semi-dynamic inventory example, stock decreases only when the agent/customer places an order; time matters because the agent must decide when to order.
- **Simulation functions:** `Run-Environment` takes `state` (initial state), `Update-Fn` (function modifying the environment), `agents`, and `termination` (end predicate). `Run-Eval-Environment` additionally takes `Performance-Fn` and returns scores.
- **Decision-making and planning:** decision-making is the choice of a concrete action at a given moment. Random agents choose completely at random; reflex agents use the current state, possibly the past, without a plan; goal-/utility-oriented agents use a plan. Creating a plan requires a problem model and a planning algorithm. Discrete-environment models include a transition system, MDP, and POMDP.
