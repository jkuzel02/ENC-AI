# 14 — Multiagent reinforcement learning

## MDP, Q-learning, and exploration

An **MDP (Markov Decision Process)** is `(S,A,P,R)`, where `S` is a finite state set, `A` is an action set possibly state-dependent, `P_a(s,s')` is transition probability satisfying the Markov condition, and `R_a(s,s')` is immediate reward. A policy `π(s,a)` gives action probabilities. The objective is expected discounted return with `γ∈[0,1)`:

```text
V^π(s) = 𝔼[Σ(t=0..∞) γ^t r_t ∣ s_0=s],
V^(π*)(s) = max_π V^π(s).
```

Action value is:

```text
Q^π(s,a) = Σ(s') P_a(s,s') [R_a(s,s') + γ Σ(a') π(s',a') Q^π(s',a')].
```

Model-free Q-learning uses transitions `(s_t,a_t,r_t,s_{t+1})`:

```text
Q_new(s_t,a_t) ← (1-α) Q(s_t,a_t) + α [r_t + γ max_a Q(s_(t+1),a)].
```

where `α∈(0,1]` is the learning rate. **`ε`-greedy** chooses a random action with probability `ε` (exploration) and a maximum-Q action with probability `1-ε` (exploitation).

## MARL (Multi-Agent Reinforcement Learning) scaling and solution approaches

| Approach | Central idea | Trade-off |
|---|---|---|
| Joint-Action Learning (JAL) | Model all `n` agents as one central agent with joint actions `A_1×…×A_n`. | Directly supports tabular Q-learning, but joint-action space grows as `|A|^n`. |
| Shared policy / self-play | Agents decide from local observations while sharing the same Q-table or network. | Per-agent action branching is `|A|`, not `|A|^n`; local abstraction loses information and limits role specialization. Useful for training against improving copies in competitive settings. |

For four movement actions, `n=2` gives `4^2=16` joint actions and `n=5` gives `4^5=1024`. Full tabular JAL on a 5×5 grid with five agents is impractical because it must learn over 1,024 joint actions per state and an enormous number of global states, creating severe memory and sample-complexity problems.

![MARL scaling](img/marl-scaling.svg)

Optimality criteria are:

- **Nash equilibrium:** no agent can improve its own utility by unilaterally changing strategy.
- **Pareto optimum:** no alternative strategy profile can improve one agent's utility without harming another.
- **Social welfare:** `Σ_i U_i`.
- **Social fairness:** `Π_i U_i`; with a fixed total and nonnegative utilities, equal allocation is favored, whereas the sum can conceal unequal distribution.

**DQN (Deep Q-Network)** approximates `Q_θ` with a neural network and uses the objective:

```text
𝔼_(s'∼P_a(s,s')) [(R_a(s,s') + γ max_(a') Q_θ⁻(s',a') - Q_θ(s,a))²].
```

Experience replay decorrelates training samples, and a periodically synchronized target network `θ^-` stabilizes targets. **Evolutionary optimization** treats policy/network weights as an individual and uses continuous evolution strategies or differential evolution to optimize them. Total episode return is fitness; this is suitable for parallelization and sparse-reward settings.

## Simplified Level-Based Foraging

Agents have level 1. Object levels are integers in the inclusive range `1… n`, where `n` is the number of agents. An object of level `l` is collected when at least `l` agents simultaneously occupy its cell. Team reward is `+l`; every step costs `-0.1`. Episode ends when all objects are collected or after 500 steps. Thus episode return can be expressed as:

```text
G = Σ(collected objects l) l - 0.1T.
```

State is `(world_map, agent_locations)`. `world_map` is an `h× w` grid where a negative value is agent count, a positive value is object level, and zero is empty. `agent_locations` is an ordered list of `[row,column]` positions. `_update_world` can overwrite negative agent values with remaining object levels, so **`agent_locations` is authoritative for positions**.

Actions are `NORTH = 0`, `SOUTH = 1`, `WEST = 2`, `EAST = 3`. There is no `STAY`; attempting to cross a boundary leaves the agent in place. Agents may share cells.

`reset()` requires `objects + agents <= h*w` and `agents >= 1`. Objects and agents are initially placed on distinct empty cells. Object levels are sampled inclusively from `1..agents`. `reset()` clears state/history and returns deep copies of the world and agent locations.

`perform_actions(actions)` moves every agent using clamped boundary coordinates, counts agents per cell, collects every object whose required agent count is met, adds object levels to reward, rebuilds the displayed world with negative agent counts and remaining objects, returns `reward - 0.1`, world, and agent locations, and stores a deep copy in history. `done()` is true when no objects remain or `steps >= 500`.

Visualization uses `PuOr`: orange/brown for agents, purple for objects; darker shades indicate more agents or higher object levels.

## Evaluation harness and random baseline

`ExampleAgent` chooses an independent random action `0..3` for every agent. `run_episodes` resets one environment for each episode, repeatedly calls `action(state)`, `perform_actions`, and `agent.reward(r)`, accumulates total return and steps, calls `end_episode()` if the agent provides it, and returns `(env, scores, steps_list)`. It optionally prints mean return and mean steps. `plot_learning_curve` plots raw episode scores and a trailing moving average with partial windows at the beginning.

The standard baseline is a 5×5 grid, 10 objects, 5 agents, and 20 episodes. Expected qualitative result is negative mean return and roughly 300–500 steps. The score decreases on steps without collection because of the `-0.1` cost.

`render_history(max_frames=200)` visualizes only the **last episode**, because each reset clears history, and uses at most the **first 200 stored frames**, not all possible 500 steps. It displays cumulative score and step index. Therefore the animation does not show all twenty episodes.

## Level 1 — Centralized cooperative planner

A naive agent that independently chooses the nearest object can fail for `l>1`: agents disperse instead of gathering enough agents. The required `CooperativePlannerAgent.action(state)` must:

1. Extract every positive `world_map` cell as `(row,column,level)`.
2. Assign at least `level` nearest agents to each prioritized object.
3. Return one valid action `0..3` per agent, in `agent_locations` order.

Expected result is clearly positive mean return and substantially fewer steps than random baseline. Pitfalls are returning `None` when already at the target (a valid movement action is still required) and confusing coordinates: first coordinate is row and controls `NORTH`/`SOUTH`; second is column and controls `WEST`/`EAST`.

The worksheet asks how early arrivals wait until enough agents arrive for an object with level `l>1`. Since there is no `STAY`, a valid implementation must still return a movement action: agents already at the target can move around or return toward the rendezvous point while waiting, rather than returning `None`. The notebook does not prescribe one unique waiting strategy. Other analytical issues are which configurations still waste steps, such as poor target assignments, ties, or distant agents.

## Level 2 — Tabular Joint-Action Q-learning

Defaults are `alpha = 0.1`, `gamma = 0.95`, and `epsilon = 0.2`. Joint actions are generated with `itertools.product(range(4), repeat=a)`. State encoding is:

```text
(
    ordered tuple of all agent positions,
    row-major tuple of (row,column,level) for remaining objects
)
```

`Q` is a `defaultdict(float)`, so unseen state/action pairs initially have value 0.0.

Because `reward(r)` does not receive the next state, the nonterminal update occurs at the start of the next `action(state)` call:

```text
max_next_q = max Q(current_state, joint_action)
Q(previous_state, previous_joint_action)
    ← (1-alpha) * old_Q
      + alpha * (last_reward + gamma * max_next_q)
```

Then choose the next joint action: random with probability `ε`, otherwise maximum Q for the current state, with random tie-breaking among equal maxima. Save current state/action and return the joint action as a list. `end_episode()` performs the terminal update with no future value:

```text
Q_new(s,a) = (1-α)Q(s,a) + αr.
```

then clears previous state/action/reward. Omitting `end_episode()` leaves the final transition without its terminal update; the next episode's initial state can then be incorrectly bootstrapped as though it followed the previous episode, instead of using zero future value.

Training and testing use a 3×3 grid, one object, two agents, random baseline for 30 episodes, JAL training for 500 episodes, a learning-curve moving average window of 25, and trained-agent testing with `epsilon=0` for 30 episodes. Expected result is an increasing moving average and better test score than random. Record the mean reward for `ExampleAgent` and `TabularJALAgent` at `epsilon=0`, and use the learning curve to discuss convergence speed and variance between episodes.

Pitfalls are that plain `max` always chooses the first zero-valued action `(0,0)`, causing repeated north movement into the wall, so ties must be broken randomly; and the update must use the **previous** state/action with the maximum Q of the **current** state.

## Discount-factor experiment

Two separately trained agents use variant A `gamma=0.95` and variant B `gamma=0.0`. Each trains for 500 episodes, plots a 25-episode moving average, and is tested for 30 episodes with `epsilon=0`. With `gamma=0`:

```text
Q_new ← (1-α)Q + αr.
```

so the future-value term disappears. Learning becomes myopic and cannot use future rewards to evaluate longer routes. With `gamma=0.95`, future collection rewards influence current action values.

## Level 3 — Scalable shared policy

Two permitted approaches are a shared tabular policy with local state abstraction or function approximation: DQN with PyTorch or evolutionary neural-network optimization with NumPy/PyTorch.

`SharedPolicyQLearningAgent` requirements are:

- design a compact hashable `_local_state(agent_pos,objects,all_agents)`; an example abstraction is `(sign(dr), sign(dc), level_bucket)` toward a nearest/prioritized object;
- use one shared Q-table for all agents;
- maintain previous local states/actions for every agent;
- update each previous local state/action using its corresponding current local state and the shared global reward;
- select among four local actions using `epsilon=0.15` during training;
- use the supplied terminal update with target just the global reward and no future value;
- test on 5×5 with ten objects and five agents: 300 training episodes, moving-average window 20, and 20 test episodes with `epsilon=0`; record Level 3's mean reward and compare it with Level 1, then briefly evaluate the approach's benefits and limitations.

This reduces action branching from `4^5=1024` to four per agent, but local abstraction sacrifices exact global information and can alias distinct situations.

## Final analytical questions

1. **Credit assignment and non-stationarity:** all agents receive the same global reward. If only two agents collect an object while the other three move incorrectly, the incorrect agents may still receive positive reward, reinforcing bad behavior. From one independent agent's local perspective, transitions and rewards also depend on other agents' hidden actions and changing policies, so the environment appears non-Markov/non-stationary.
2. **Q-table asymptotics and information loss:** JAL has one entry per global state and joint action, hence a factor `4^n`. A loose upper bound for the supplied encoding is:

```text
O((hw)^n (n·hw)^(objects) 4^n).
```

where `(hw)^n` bounds ordered agent-position tuples and `(nhw)^{objects}` bounds object configurations including levels. The exact count depends on object-count and placement constraints. Local abstraction loses exact global positions, complete object layout, other agents' positions/intentions, and fine distance information.
3. **Increasing step penalty from `-0.1` to `-1.5`:** optimal behavior should minimize travel and waiting much more strongly. Direct coordinated paths become more valuable. Over 500 steps, failure to collect anything costs 750 rather than 50, making prolonged waiting or wandering especially costly.
4. **Nash, Pareto, welfare, and fairness:** in a fully cooperative common-payoff setting, a globally optimal cooperative policy cannot be improved by one agent's unilateral deviation, so it satisfies Nash with respect to team utility; global optimality also supports Pareto optimality. Nash equilibrium alone does not generally imply Pareto optimality. If only agents on the object cell receive `+l`, social welfare `Σ_i U_i` may favor high total reward despite inequality, while `Π_i U_i` penalizes unequal or zero allocations and favors fairer distribution.

## Submission checklist

Restart and run the entire notebook without errors; preserve visible baseline, planner, and JAL outputs; preserve JAL and gamma-experiment learning curves; comment out `render_history()` calls before submission to avoid a large `.ipynb`; answer all interpretation questions; submit the notebook. Reflection asks which level helped most, which implementation was hardest, and whether Level 3 should use a shared table or NumPy/PyTorch function approximation.

## MARL laboratory protocol and implementation details

### Seminar setup and scope

- The seminar contains **80 mandatory minutes plus a home extension**. Prerequisites are Python 3—classes, 2D lists, tuples, and dictionaries—and probability basics. Colab provides `random`, `copy`, `collections`, `itertools`, `matplotlib`, and `IPython.display`; `numpy` and `torch` are for extensions. The notebook leaves unresolved whether MDP/Q-learning must be studied beforehand or whether Cells 2–3 suffice; confirm with the teacher. Make a copy, run top-to-bottom, leave worksheet-labelled cells 5 and 7 unchanged, and add code only to TODO cells 12, 15, and 20.
- **Level 3 is a DOMÁCÍ ÚKOL / ROZŠÍŘENÍ**, not part of the mandatory seminar portion. Choose either a shared tabular policy or NumPy/PyTorch function approximation.

### Environment and agent implementation details

- `perform_actions` uses `zip(self.agent_locations, actions)` without action-count or action-value validation. Too few actions drop agents from `agent_locations`; extra actions are ignored; an unknown action value leaves that agent unchanged. Therefore return exactly one valid action `0..3` per agent.
- `ExampleAgent.reward()` and `CooperativePlannerAgent.reward()` are no-ops. `copy.deepcopy()` creates independent copies so agent modifications cannot damage the environment's internal state or history.
- `show()` draws the current static grid; `clear_history()` empties the history; `render_history()` returns `HTML(ani.to_jshtml())` for the last-episode animation.
- Record both mean return and mean steps for the 5×5 random baseline and the Level 1 planner. For the discount experiment, record the mean test return for both `gamma=0.95` and `gamma=0.0`.

---

## Sources

- `class/2026-ENC-AI_Seminar_09_-_MARL.ipynb.zip` and `class/2026-ENC-AI_Seminar_09_-_MARL.ipynb(1).zip`. The two archives contain the same notebook and all 17 cells; only the extracted source filename differs. Cell 17 repeats the same MIT-licensed multiagent-systems course link seven times; that repetition is not reproduced here.
