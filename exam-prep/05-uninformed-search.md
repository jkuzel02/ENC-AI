# 05 — Uninformed search and deterministic planning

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
- **Uninformed (blind)** vs. **informed (heuristic)** — whether the algorithm uses extra problem knowledge to guess promising moves.
- **Tree version** vs. **graph version** — tree versions are safe only when cycles/repeated states cannot occur; graph versions track visited states so cycles do not trap the search.

Evaluation criteria:
- **Completeness:** guaranteed to find a solution if one exists.
- **Optimality:** the solution found is the best (shortest/cheapest).
- **Time complexity:** maximum number of states generated during search.
- **Space complexity:** maximum number of states stored in memory at the same time.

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

## Algorithm comparison

| Algorithm | Expansion rule | Main data structure | Completeness / optimality | Main practical issue |
|---|---|---|---|---|
| BFS (Breadth-First Search) | Smallest depth | FIFO (first-in, first-out) | Complete and optimal in actions/depth | Exponential memory. |
| DFS (Depth-First Search) | Greatest depth | LIFO (last-in, first-out) | Not optimal; tree version needs duplicate/finite qualifications | Can follow deep nonoptimal paths. |
| DLS (Depth-Limited Search) | DFS with fixed limit `l` | Stack | Complete if `l≥ d`; optimal if `l=d` | Wrong limit can miss or degrade a solution. |
| IDS (Iterative Deepening Search) | Repeated DLS with `l=0,1,…,d` | Stack repeated | Complete and optimal | Repeated work, but low memory. |
| BIDI (Bidirectional Search) | Forward and backward search | Two search fronts | Source claims complete/optimal tree version | Goal choice, intersection, path reconstruction, memory. |
| UCS (Uniform-Cost Search) | Lowest total path cost `g` | Priority queue | Complete with positive-cost condition; optimal | Zero-cost cycles; cost-based complexity. |

![Uninformed search comparison](img/uninformed-search-comparison.svg)

### Breadth-First Search (BFS)

BFS expands the state with smallest depth and uses a FIFO queue. It finds a path if one exists and the path is shortest in number of actions/depth. Its main disadvantage is memory consumption. Graph search improves by testing each newly generated state for duplication immediately when it is obtained.

For branching factor `b` and shallowest goal depth `d`, the usual asymptotic time and space are `O(b^d)`. Counting generated successors but not the root gives `N=Σ(i=1..d) b^i=(b^(d+1)-b)/(b-1)`; including the root gives `Σ(i=0..d) b^i`. The source's alternative bound is written `O(b^(1+d))`; the counting convention matters.

Illustrative assumptions: 1,000 B per vertex, one million generated vertices per second, and `b=10`:

| Depth `d` | Approx. vertices | Time | Memory |
|---:|---:|---:|---:|
| 2 | 110 | 0.11 ms | 107 kB |
| 4 | 11,110 | 11 ms | 10.6 MB |
| 6 | `10^6` | 1.1 s | 1 GB |
| 8 | `10^8` | 2 min | 103 GB |
| 10 | `10^(10)` | 3 h | 10 TB |
| 12 | `10^(12)` | 13 days | 1 PB |
| 14 | `10^(14)` | 3.5 years | 99 PB |
| 16 | `10^(16)` | 350 years | 10 EB |

### Depth-First Search (DFS)

DFS prefers the greatest depth, goes as deeply as possible along one branch before backtracking, and uses a LIFO stack. Tree DFS does not guarantee the shortest path and is not optimal. Basic tree search is unsuitable for reversible actions such as path planning and sliding puzzles because reverse actions can recreate earlier states. The adapted algorithm checks duplicates in both fringe and path; graph DFS is complete in the source's qualified account.

For branching factor `b` and longest path length `m`, the usual tree time bound is `O(b^m)`, and tree DFS space is `O(bm)`. Graph DFS must additionally retain explored states, so its space is not linear in the same way.

### Depth-Limited Search (DLS)

DLS modifies DFS with a fixed maximum depth `l`; deeper states are ignored. With branching factor `b`, maximum depth `l`, and best-solution depth `d`:

- complete if `l≥ d`;
- optimal if `l=d`;
- `l<d` misses the goal;
- `l>d` does not guarantee optimality.

The reconstructed tree complexities are time `O(b^l)` and space `O(bl)`; the corresponding formula cells are blank in the extracted PDF.

### Iterative Deepening Search (IDS)

IDS repeatedly runs DLS until a goal is found, increasing the limit `l=0,1,2,3,…,d`. It combines DFS's low memory requirements with BFS's completeness and optimality and is particularly suitable when approximate solution depth is known. Time complexity is approximately the same as BFS; memory is `O(bd)`.

For `b=10,d=5`, using the BFS table's successor-counting convention:


```text
N_(BFS)=Σ(i=1..5) 10^i=111,110,
 
N_(IDS)=Σ(l=1..5) Σ(i=1..l) 10^i=123,450.
```


If every IDS restart also counts a root, six roots are added, giving 123,456. Under the alternative root-once convention BFS has 111,111. State the convention when answering the exercise.

### Bidirectional Search (BIDI)

BIDI starts searching simultaneously forward from the initial state and backward from the goal/end state; the paths are expected to meet approximately in the middle. The ordinary goal test is replaced by an intersection test:

```text
forward visited states ∩ backward visited states ≠ ∅
```

Variants are 2× BFS (two concurrent BFS algorithms) and BFS + IDS (concurrent forward BFS and backward IDS, claimed to reduce memory). Difficulties are high memory requirements, choice of the goal/end state, and reconstruction of the complete path. For two ordinary BFS searches, the usual reconstructed bound is `O(b^(d/2))` in time and space; the exact formula cells are blank in the source.

### Uniform-Cost Search (UCS)

UCS modifies BFS to use real path cost instead of depth alone. It always expands the state with lowest total path cost `g`, uses a priority queue ordered by `g`, and assumes nonnegative transition costs:


```text
g(v_j)=c(v_i,v_j,a_k)+g(v_i), c(v_i,v_j,a_k)≥0.
```


The five-cell puzzle has two white stones, two black stones, and one empty field. Moving a stone into an adjacent empty field costs 1, jumping over one stone into an empty field costs 1, and jumping over two stones into an empty field costs 2. The goal is same-color stones adjacent, with white stones the rightmost pair. The source asks for the number and arrangements of goal states, but the answer diagrams are not recoverable from text extraction.

UCS guarantees a cheapest/shortest-cost path. It can cycle if an infinite sequence of zero-cost actions exists; to guarantee completeness, assign every action a minimum cost `ε>0`. Unlike BFS, the ordinary early goal test is not sufficient because the first generated goal need not have optimal cost. The intended time **and space** complexity is:


```text
O(b^(1 + ⌊C^*/ε⌋)),
```


where `ε` is the lowest action/path cost and `C^*` is optimal path cost. This can be much worse than BFS's `O(b^(1+d))`. If every transition has the same **positive** cost, UCS becomes BFS; zero-cost transitions require the cycle caveat above.

## Source limitations

Several worked board diagrams and complexity-table cells are images or blank in text extraction. The formulas above are either visible in the extracted text or explicitly reconstructed from the surrounding definitions; check the original PDF when an exact diagram or notation is needed.

## Worked traces and terminology

- **Expansion:** in this lecture, “expansion” means obtaining all successors of a state.
- **Sliding-block actions and DLS/IDS trace:** `a1/a2/a3/a4` move the empty cell left/right/up/down. At limit 3, the path ends with `v2 = v1 a1 1`, `v3 = v2 a1 2`, `v6 = v3 a4 3`; the final fringe is empty. IDS reaches the same path through limits `0,1,2,3`.
- **UCS actions and generated-node sequence:** `a1/a2` move the empty cell right/left; `a3/a4` jump over one stone right/left, cost 1; `a5/a6` jump over two stones right/left, cost 2. Initial expansion generates `v2 = v1 a2 1`, `v3 = v1 a4 1`, `v4 = v1 a6 2`; subsequent nodes are `v5 = v2 a4 2`, `v6 = v2 a6 3`, `v7 = v3 a2 2`, `v8 = v3 a4 2`, `v9 = v4 a1 2`, `v10 = v4 a2 2`, and `v11 = v4 a3 2`.

### Additional trace details

```text
BFS graph: v2=v1a1/1; v3=v2a1/2, v4=v2a4/2; v5=v3a4/3, v6=v4a1/3; v7=v5a2/4.
DFS branches: v6=v5a1/3, v7=v5a3/3, v8=v7a4/4.
Duplicate-check sequence: v5=v4a1/3; v6=v5a3/4; v7=v6a2/5.
DLS/IDS: intermediate v4=v2a4/2 and v5=v4a1/3, with path backtracking and repeated expansions at IDS limits 0–3.
```

---

## Sources

- `class/2026_Lekce_04_Agent_Decision_Making.pdf`, `class/2026_Lekce_05_CZ_Deterministic_Planovani_BIDI.pdf`, and the uninformed-search portion of `class/2026_Lekce_06_CZ_Neinformovane_metody_-_BDI_.pdf`. Repeated material is consolidated here.
