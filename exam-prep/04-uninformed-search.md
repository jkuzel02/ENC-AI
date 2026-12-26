# 04 — Uninformed search and deterministic planning

## Transition systems and plans

Think of a **transition system** as a map of every possible situation a discrete world can be in (**states**), connected by arrows showing which situations can turn into which (**transitions**). Before an agent can plan ahead, it needs this map.

It is easiest to understand in **three layers**, adding one piece at a time:

1. **Basic transition system — `(S, T)`** *(what can happen, without actions yet)*
   - `S` is a finite, nonempty set of **states** (snapshots of the world).
   - `T ⊆ S × S` is a binary relation of allowed **transitions**: if `(s_i, s_j) ∈ T`, you can move from `s_i` to `s_j`.

2. **Agent transition system — `(S, A, γ(s, a))`** *(adds the agent's choices)*
   - `A` is a finite set of **actions** the agent can take.
   - `γ(s, a) → s'` is the **transition function**: given current state `s` and action `a`, it returns the next state `s'`.
   - Action `a` is **applicable** (legal) in state `s_i` only when `γ(s_i, a) ≠ ∅` (for example, you cannot slide a puzzle piece off the board).

3. **Planning model — adds `I` and `G`** *(adds where you start and where you want to finish)*
   - `I ⊆ S` is the set of **initial states** (starting situations).
   - `G ⊆ S` is the set of **goal states** (desired end situations).
   - In a **deterministic problem**, there is exactly **one** initial state (`|I| = 1`) and every action produces exactly **one** predictable next state.

![Transition systems in 3 steps](img/transition-system.svg)

### Reachable state space (the graph view)

Starting from the initial state, apply every legal action, then repeat on every new state you discover. That produces the **reachable state space**. Drawn as a **directed graph**:
- **Vertices (circles)** = states
- **Labeled edges (arrows)** = actions

![Reachable state space as a directed graph](img/reachable-state-space.svg)

<!-- ended up reading here -->

### What is a plan? (Example: `2×2+1` sliding block)

In Lecture 4's example (pp. 14 & 21), a `2×2+1` board holds four cubes (two blue, two red) and one empty cell. The four actions move the empty cell **left (`a₁`), right (`a₂`), up (`a₃`), or down (`a₄`)**.

![2×2+1 sliding-block plan example](img/sliding-block-plan.svg)

A **plan** is simply a step-by-step recipe of actions: `P = (p₁, p₂, …, pₙ)` where every `pᵢ ∈ A`. Executing it from a starting state `s₀* ∈ I` walks through a chain of states until you land in a goal state `sₙ* ∈ G`:

```text
s₁* = γ(s₀*, p₁)
s₂* = γ(s₁*, p₂)
...
sₙ* = γ(sₙ₋₁*, pₙ)    with sₙ* ∈ G
```

When a search algorithm explores the graph as a **search tree**, the solution (plan) is simply the path from the root down to a goal state.

### Planning algorithm requirements and evaluation

A planning algorithm must:
- **Search systematically** (do not omit reachable states).
- **Avoid cycles** (do not loop forever over repeated states).

Key distinctions:
- **Uninformed (blind)** vs. **informed (heuristic)** — think of finding an exit in a maze: **blind search** has no clue where the exit is, so it explores every branch in order (`1, 2, 3, …`); **heuristic search** uses an estimate `h` of the remaining distance to the goal and checks the most promising branch first.

  ![Uninformed vs informed search](img/uninformed-vs-informed.svg)

- **Tree version** vs. **graph version** — imagine two connected rooms (`A ↔ B`) where `B` leads to the goal `G`: **tree search** has no memory of where it has already been, so it can bounce `A → B → A → B…` forever; **graph search** keeps a `visited` checklist and skips any state it has already seen.

  ![Tree vs graph search](img/tree-vs-graph-search.svg)

Evaluation criteria:
- **Completeness:** guaranteed to find a solution if one exists.
- **Optimality:** the solution found is the best (shortest/cheapest).

## Search-node representation

Common node fields are:

```text
node.id        unique vertex identifier
node.state     configuration of the world / state s
node.parent    identifier of the immediate predecessor
node.action    action leading from parent to this node
node.pathCost  cost of path from root to this state (g)
node.depth     depth in the search tree/graph
node.pathEval  evaluation value f, where used
```

The search state is commonly divided into **fringe/frontier** (discovered but not expanded), **explored/closed** (already expanded or recorded), and **path** (parent/action chain used to reconstruct a solution).

## Search algorithms

**Big O describes how the cost of the whole search grows in the worst case.**

- **Time** — How many states the algorithm generates in total, from start to finish.
- **Memory (space)** — The most states the algorithm has to store at any one time.

### Breadth-First Search (BFS)

**Use BFS to find a plan that reaches the goal in the fewest moves.**

![BFS searches one level at a time. The highlighted route reaches G in two moves.](img/bfs-search.svg)

- **How** — Search one move from the start, then two, then three. Use a FIFO queue. Take from the front, add new states at the back.
- **Graph search** — Mark states as seen when adding them to avoid repeats. Follow parent links back from the goal to recover the plan.
- **Guarantees** — **Complete** (finds a solution if one exists) and **optimal** for fewest moves. For the cheapest plan with unequal costs, use [UCS](#uniform-cost-search-ucs).
- **Main drawback** — High memory use. A whole level of states can be waiting in the queue.

**Time and memory** depend on when you check for the goal.

- `O(b^d)` — Check each state as soon as you discover it.
- `O(b^(d+1))` — Check each state when you take it out of the queue.

**Symbols**

- `b` — **Branching factor**. The maximum number of successors any one state can have.
- `d` — **Depth** of the nearest goal. The fewest moves from the start to a goal.

### Depth-First Search (DFS)

**Use tree DFS to find a plan with little memory when the number of moves doesn’t matter.**

![DFS reaches a dead end, backtracks to A, then tries B and finds a goal. The shorter route through C remains unexplored.](img/dfs-search.svg)

- **How** — Follow one branch as deep as possible. At a dead end, go back to the last choice and try another branch (**backtracking**).
- **Stack** — Use LIFO (last in, first out). The most recently added state gets checked first.
- **Avoid repeats** — When DFS reaches a state again, should it explore it twice?
  - **Tree DFS with duplicate checks** — Skip it if it’s on the current path or already waiting in the stack. Once DFS backtracks past it, it can forget that state.
  - **Graph DFS** — Keep a record of every state you’ve seen. Skip repeats even after backtracking.
- **Guarantees** — On a finite graph, DFS is **complete** with duplicate checks. It can finish at a longer route to the goal, than some other possible, so it’s **NOT optimal**.

**Time and memory:**

- **Time** — `O(b^m)` for both tree and graph versions.
- **Tree version memory** — `O(bm)` for the current path and waiting branches.
- **Graph version memory** — `O(b^m)` because it also stores explored states.

**Symbols**

- `b` — **Branching factor**. The maximum number of successors any one state can have.
- `m` — **Maximum depth**. The number of moves along the longest path from the start.

### Depth-Limited Search (DLS)

**Use DLS to limit how far DFS can go down each branch.**

![With a limit of one move, DLS checks the start and its neighbors. The goal is two moves away.](img/dls-search.svg)

- **How** — Use the DFS stack. At the limit, check for the goal, then backtrack if you haven’t found it.
- **Guarantees** — Complete if `l ≥ d`. Optimal for fewest moves if `l = d`.
- **Main drawback** — You have to choose the limit before searching.
  - `l < d` — Too shallow. DLS misses the goal.
  - `l = d` — DLS finds a shortest plan.
  - `l > d` — DLS finds a plan but may take more moves than necessary.

**Time and memory** for tree DLS

- **Time** — `O(b^l)`.
- **Memory** — `O(bl)`.

**Symbols**

- `b` — **Branching factor**. Maximum successors per state.
- `l` — Depth **limit**. Maximum moves allowed from the start.
- `d` — **Depth** of the nearest goal. Fewest moves needed to reach it.

### Iterative Deepening Search (IDS)

**Use IDS to find a shortest plan with little memory when you don’t know how deep the goal is.**

![IDS restarts from the same start with limits of zero, one and two moves. The third run reaches the goal.](img/ids-search.svg)

- **How** — Run DLS with a limit of 0. If you hit the limit without finding a goal, restart from the beginning with the limit increased by one. Repeat until you find a goal or run out of branches.
- **Guarantees** — **Complete** and **optimal** for fewest moves. The first successful run reaches the nearest goal depth.
- **Main drawback** — Each restart repeats the work on earlier levels.

**Time and memory**

- **Time** — `O(b^d)`, like BFS. Most states are on the deepest level when the tree branches widely.
- **Memory** — `O(bd)`, like DFS with a depth limit of `d`.

**Symbols**

- `b` — **Branching factor**. Maximum successors per state.
- `d` — **Depth** of the nearest goal. Fewest moves needed to reach it.
- `l` — Depth **limit** for the current run. It increases from 0 to `d`.

**Lecture 5 exercise** (p. 42) — With `b = 10` and `d = 5`, count generated successors, excluding the start.

- **BFS** — `10 + 100 + 1,000 + 10,000 + 100,000 = 111,110`.
- **IDS** — `5 × 10 + 4 × 100 + 3 × 1,000 + 2 × 10,000 + 100,000 = 123,450`. IDS visits the first level five times and the last level once.
- **Counting the start too** — BFS counts it once (111,111). IDS counts it once per run, including limit 0 (123,456).

### Bidirectional Search (BIDI)

**Use BIDI when you know the goal and can search backwards from it.**

![The forward and backward searches meet at M. Joining their paths gives S → A → M → B → G.](img/bidi-search.svg)

- **How** — Search forward from the start and backward from the goal at the same time.
- **When to stop** — Look for a state both searches have reached. Join the two paths there to get the full plan.
- **Variants** — Run BFS in both directions, or use forward BFS and backward IDS to reduce memory use.
- **Guarantees** — With BFS on both sides, expanding one level at a time, the search is **complete** and **optimal** for fewest moves.
- **Main drawbacks** — Both searches need memory. You also need to choose a goal state and reconstruct the path from both sides.

**Time and memory** with two BFS searches

- **Time** — `O(b^(d/2))`. Each side searches about half the distance.
- **Memory** — `O(b^(d/2))` to store the states reached from both sides.

**Symbols**

- `b` — **Branching factor**. Maximum successors per state.
- `d` — **Depth** of the nearest goal. Fewest moves from start to goal.
- `d/2` — Approximate depth each search reaches before they meet.

### Uniform-Cost Search (UCS)

**Use UCS to find the cheapest plan when moves have different costs.**

![The direct move costs 6. UCS chooses two moves costing 1 and 2, for a total of 3.](img/ucs-search.svg)

- **How** — Use a priority queue. Take out the state with the lowest total cost so far, `g`.
- **Update the cost** — Add the cost of the next move to the cost so far. Keep the cheaper route if you reach the same state again.
- **When to stop** — Stop when you take a goal out of the queue. A cheaper route may appear after you first discover it.
- **Guarantees** — **Optimal** for total cost with nonnegative move costs. **Complete** when every move costs at least some fixed `ε > 0`.
- **Main drawback** — An endless sequence of zero-cost moves can keep UCS searching forever. Very cheap moves can also make it explore many states.
- **Connection to BFS** — With the same positive cost for every move, UCS searches in BFS order.

**Time and memory**

- **Time** — `O(b^(1 + ⌊C*/ε⌋))`.
- **Memory** — `O(b^(1 + ⌊C*/ε⌋))`. Both bounds can be much larger than BFS’s `O(b^(d+1))`.

**Symbols**

- `g` — Total cost from the start to the current state. For a move costing `c`, the new cost is `g + c`.
- `b` — **Branching factor**. Maximum successors per state.
- `C*` — **Cost** of the cheapest solution.
- `ε` (epsilon) — Minimum positive cost per move.
- `⌊C*/ε⌋` — Maximum number of moves that fit within the cheapest solution’s cost, rounded down.
- `d` — **Depth** of the nearest goal in the BFS comparison.

## Algorithm comparison

| Algorithm | Expansion rule | Main data structure | Completeness / optimality | Main practical issue |
|---|---|---|---|---|
| BFS (Breadth-First Search) | Smallest depth | FIFO (first-in, first-out) | Complete and optimal in actions/depth | Exponential memory. |
| DFS (Depth-First Search) | Greatest depth | LIFO (last-in, first-out) | Not optimal; tree version needs duplicate/finite qualifications | Can follow deep nonoptimal paths. |
| DLS (Depth-Limited Search) | DFS with fixed limit `l` | Stack | Complete if `l≥ d`; optimal if `l=d` | Wrong limit can miss or degrade a solution. |
| IDS (Iterative Deepening Search) | Repeated DLS with `l=0,1,…,d` | Stack repeated | Complete and optimal | Repeated work, but low memory. |
| BIDI (Bidirectional Search) | Forward and backward search | Two search fronts | Complete and optimal in moves with two level-by-level BFS searches | Goal choice, intersection, path reconstruction, memory. |
| UCS (Uniform-Cost Search) | Lowest total path cost `g` | Priority queue | Complete with positive-cost condition; optimal | Zero-cost cycles; cost-based complexity. |

## Test-me Questions

### States and plans

1. What do `S` and `T` describe? What do `A`, `γ`, `I` and `G` add? What makes the problem deterministic?
2. How do you tell whether an action is legal? Which states belong in the reachable graph, and what do its circles and arrows represent?
3. In the sliding puzzle, what does each action `a₁`–`a₄` move and in which direction? How do you use `γ` to check whether a sequence of actions is a valid plan?

### How to judge a search

4. What does systematic search require? How can a cycle trap tree search, and how does graph search handle it?
5. What does the estimate `h` tell informed search? What can uninformed search use to decide which state to expand next?
6. Can a search be complete without being optimal? Give an example. How does the meaning of “best” change when moves have different costs?
7. What do `id`, `state`, `depth`, `pathCost` and `pathEval` tell you about a node? How do `parent` and `action` let you recover the plan?
8. When does a state move from the frontier to the explored set? How does the solution path relate to those sets?
9. What do worst-case time and memory count across the whole search? What do `b`, `d`, `m` and `l` stand for?

### BFS and DFS

10. Which state comes out first in a FIFO queue and in a LIFO stack? How does that change the order in which BFS and DFS explore a tree?
11. When does graph BFS mark a state as seen? Why can a whole level end up waiting in memory?
12. What are the time and memory bounds for BFS if you check for the goal on discovery? Why can checking on removal add another level?
13. In the DFS diagram, where does the search backtrack after the dead end? Why does it return a three-move plan when a two-move plan exists?
14. When does tree DFS skip a repeated state? What does graph DFS remember after backtracking? When is DFS complete?
15. What is the time bound for both versions of DFS? Why do their memory bounds differ?

### DLS and IDS

16. What does DLS do at the depth limit? For `l < d`, `l = d` and `l > d`, can it find a goal and is the plan guaranteed to be shortest?
17. How does IDS choose its limits, and when does it stop? Why does the first successful run give a shortest plan?
18. Give the time and memory bounds for tree DLS and IDS. Why does IDS have the same time bound as BFS with a goal check on discovery despite repeating work?
19. With `b = 10` and `d = 5`, how many successors do BFS and IDS generate in the Lecture 5 exercise? How do the totals change if you count the start in every run?

### BIDI and UCS

20. What must you know to search backwards? In the BIDI diagram, where do the searches meet and how do you join the two paths?
21. What do two level-by-level BFS searches guarantee? Why does `d/2` appear in both bounds, and which change can save memory?
22. How does UCS use `g` to order its priority queue? How do you update `g` after a move costing `c`? What if you find a cheaper route to the same state?
23. Why does UCS wait until it removes a goal from the queue? What cost conditions guarantee optimality and completeness? What can go wrong with zero-cost moves?
24. What do `C*` and `ε` mean? Give the UCS time and memory bounds and explain why very cheap moves can make them larger than the BFS bounds.
25. When does UCS search in BFS order? **If a direct move costs 6 and a two-move route costs 3, which route would BFS choose and which would UCS choose?** Explain why.

---

## Sources

- BFS — `class/2026_Lekce_04_Agent_Decision_Making.pdf`, pp. 28–39.
- DFS — `class/2026_Lekce_04_Agent_Decision_Making.pdf`, pp. 40–58.
- DLS, IDS and BIDI — `class/2026_Lekce_05_CZ_Deterministic_Planovani_BIDI.pdf`, pp. 14–22, 23–43 and 44–51 respectively.
- UCS — `class/2026_Lekce_06_CZ_Neinformovane_metody_-_BDI_.pdf`, pp. 41–53.
- `class/2026_Lekce_04_Agent_Decision_Making.pdf`, `class/2026_Lekce_05_CZ_Deterministic_Planovani_BIDI.pdf`, and the uninformed-search portion of `class/2026_Lekce_06_CZ_Neinformovane_metody_-_BDI_.pdf`. Repeated material is consolidated here.
