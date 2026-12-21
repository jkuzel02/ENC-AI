# 06 — Informed search and heuristics

Source: `class/2026_Lekce_06_CZ_Neinformovane_metody_-_BDI_.pdf`, especially “Informované metody”, “Heuristická funkce”, “Greedy best-first search”, “Algoritmus A*”, and “Vliv přesnosti heuristické funkce”.

## Using knowledge in the problem representation

Knowledge can be incorporated into actions, the transition function, and the representation of states. The way actions and states are expressed can therefore change the complexity of the problem itself.

The water-jug example has an unmarked 4-liter container `A` and 3-liter container `B`, an unlimited water source, both initially empty, and the goal `A=0, B=2`. State is `(V_A,V_B)`. Basic operations are empty, fill, and pour between containers:

```text
a1: VA > 0                         -> empty A
a2: VA < 4                         -> fill A
a3: VB > 0                         -> empty B
a4: VB < 3                         -> fill B
a5: VA > 0 and VB < 3              -> pour A into B until B full or A empty
a6: VA < 4 and VB > 0              -> pour B into A until A full or B empty
```

Additional heuristic knowledge says never empty both containers simultaneously, never fill both simultaneously, do not fill a container if the other is empty and is not being filled, do not empty a container if the other is full, and do not pour if the result would leave one container empty and the other full. The slides refine the preconditions accordingly, for example:

```text
a1: VA > 0 and VB > 0 and VB ≠ 3
a2: VA < 4 and VB ≠ 3 and (VB ≠ 0 or VA = 0)
a3: VB > 0 and VA > 0 and VA ≠ 4
a4: VB < 3 and VA ≠ 4 and (VA ≠ 0 or VB = 0)
a5: VA > 0 and VB < 3 and VA + VB ≠ 3
a6: VA < 4 and VB > 0 and VA + VB ≠ 4
```

## Heuristic functions

A heuristic is problem-dependent:


```text
h(v_i) = estimated cost from v_i to the nearest goal state
```


Required properties are nonnegativity `h(v)≥0`, zero at a goal state `h(g)=0`, admissibility for the tree version (never overestimate remaining cost), and consistency for the graph version:


```text
h(v_i)≤ c(v_i,v_j,a_k)+h(v_j)
 for v_i → v_j, c > 0.
```


Every consistent heuristic is also admissible. One problem can have many valid heuristics.

The eight-puzzle examples use `h_1`, the number of incorrectly placed/misplaced tiles, and `h_2`, the sum of tile distances from target positions (Manhattan/H-V distance). The visible initial arrangement is:

```text
7 2 4
5 _ 6
8 3 1
```

The source explicitly concludes that both functions are admissible and consistent; the goal diagram is only partially preserved.

## Best-first search, greedy search, and A*

Best-first algorithms use a heuristic/evaluation function and implement fringe as a priority queue ordered by `f`. The main strategies are greedy best-first search, A*, and their modifications.

**Greedy best-first search** uses `f(v_i)=h(v_i)`, expands the state estimated most likely to reach the goal fastest, and ignores actual cost already incurred. Its node representation includes `pathEval = h(vi)`. The five-cell puzzle heuristic is the minimum number of incorrectly occupied fields relative to the goal states, including the empty field. The trace starts with `h=4`, then finds nodes with `h=3,2,0`.

| Property | Greedy tree version | Greedy graph version |
|---|---|---|
| Time / space | `O(b^m)` | `O(b^m)` |
| Complete | No | Yes, only in a finite state space |
| Optimal | No | No |

Here `m` is maximum state-space depth. A good heuristic can reduce work substantially, but greedy search provides neither general completeness nor optimality.

A* uses:


```text
f(v_i)=g(v_i)+h(v_i)
```


where `g` is actual cost from start and `h` is estimated remaining cost. It expands the state with lowest estimated total path cost. Node fields include `pathCost = g(vi)` and `pathEval = f(vi) = g(vi)+h(vi)`. In the five-cell trace, the initial node has `g=0,h=4,f=4`; successors include `g=1,h=4,f=5` and `g=2,h=3,f=5`.

![A* evaluation function](img/astar-heuristic.svg)

For graph A*, the source states complete: yes; optimal: yes if the heuristic is consistent. Time and memory depend on heuristic quality and generally retain exponential dependence on the state space; memory is the main problem for complex tasks. Memory-oriented modifications listed are IDA* (iterative deepening), bidirectional A*, MA* (memory-bounded A*), and SMA* (simplified MA*).

## Effective branching factor and heuristic comparison

If A* generates `N` vertices while finding a solution at depth `d`, the effective branching factor `b^*` is the branching factor of a tree with `N+1` vertices that uninformed search would need:


```text
N+1=1+b^*+(b^*)^2+…+(b^*)^d.
```


For `N=52,d=5`, `0=-52+b^*+(b^*)^2+…+(b^*)^5`, giving `b^*≈1.92`. The source compares `b^*(h_1)=3.5` and `b^*(h_2)=1.8`; `h_2` is better because fewer states are generated on average.

If `h_1≥ h_2` pointwise, then `b^*(h_1)≤ b^*(h_2)`. Ideally `b^*` is close to 1. Initial and goal states affect `b^*`, so heuristic comparison requires statistical evaluation.

The slides report 1,200 random eight-puzzle tasks with solution lengths 2–24 and compare IDS, A*(`h_1`), and A*(`h_2`). The main trend is that both A* heuristics greatly reduce generated nodes at greater depths, with `h_2` generally having the lower effective branching factor. Representative values:

| Depth `d` | IDS nodes | A*(`h_1`) nodes | A*(`h_2`) nodes | `b^*` IDS | `b^*` `h_1` | `b^*` `h_2` |
|---:|---:|---:|---:|---:|---:|---:|
| 2 | 10 | 6 | 6 | 2.45 | 1.79 | 1.79 |
| 4 | 112 | 13 | 12 | 2.87 | 1.48 | 1.45 |
| 6 | 680 | 20 | 18 | 2.73 | 1.34 | 1.30 |
| 8 | 6,384 | 39 | 25 | 2.80 | 1.33 | 1.24 |
| 10 | 47,127 | 93 | 39 | 2.79 | 1.38 | 1.22 |
| 12 | `3.6×10^6` | 227 | 73 | 2.78 | 1.42 | 1.24 |
| 14 | — | 539 | 113 | — | 1.44 | 1.23 |
| 16 | — | 1,301 | 211 | — | 1.45 | 1.25 |
| 18 | — | 3,056 | 363 | — | 1.46 | 1.26 |
| 20 | — | 7,276 | 676 | — | 1.47 | 1.27 |
| 22 | — | 18,094 | 1,219 | — | 1.48 | 1.28 |
| 24 | — | 39,135 | 1,641 | — | 1.48 | 1.26 |

## Constructing admissible heuristics

**Relaxation** removes or loosens constraints to simplify the original problem. For the eight puzzle, the original rule is that only a tile may move to a free adjacent cell. Relaxations include allowing a tile to move directly to any position even if occupied, or allowing movement one position horizontally/vertically even into an occupied position. The exact optimal cost of the relaxed problem supplies a heuristic.

The justification is:

1. The simplified problem's state graph is a supergraph of the original graph.
2. An optimal original solution is also a solution of the relaxed problem, although the relaxed problem may have a cheaper solution.
3. Therefore optimal relaxed cost `≤` optimal original cost, so the relaxed cost is admissible. The slides state that this construction also yields consistency and supports optimal search.

If the problem is formally specified, relaxed problems can be generated automatically; the slides mention ABSOLVER, which found the first usable heuristic for Rubik's Cube. For the eight puzzle, three relaxations are considered: require a shared edge but ignore whether the destination is empty; require an empty destination but ignore adjacency; allow movement from any square to any square. The slides map misplaced-tile count to the third relaxation and distance sum to the first.

When no individual heuristic is clearly better, combine them:


```text
h(v_i)=max(h_1(v_i),…,h_m(v_i)).
```


The slides claim that if all component heuristics are admissible, the composite is admissible and consistent. Mathematically, admissibility of the components guarantees admissibility of their maximum; consistency does **not** follow from admissibility alone and requires consistent components or a separate proof. Treat the slide's consistency claim as an overgeneralization. Use heuristics computable without running solution-finding algorithms, because calculating the estimate itself can be too expensive.

## Knowledge in the control strategy

The five-cell puzzle also uses meta-rules: **M1** prefers a jump over moving to an adjacent field; **M2** prefers a jump whose stone occupies a field belonging to the target state. The strategy prefers states with more active meta-rules and breaks ties using the ordinary evaluation function. Domain knowledge can guide search directly through action ordering/control rules, not only through a heuristic function.

## Worked trace details

- Greedy best-first trace reaches `v13 = v7 a6 0` (`h=0`).
- Later A* nodes are `v6 = v2 a6 3 5` (`g=3, f=5`), `v7 = v3 a2 2 6`, and `v8 = v3 a4 2 6` (`g=2, f=6`).
- In the meta-rule trace, `v4` and `v7` activate M1 and M2, while `v3` activates M1 only.

### Additional trace details

- Greedy nodes: `v4=v1a6/h3`; `v5/v6/v7` at `h=2`; `v8/v9` at `h=2`; `v10=v6a3/h2`, `v11=v6a5/h3`, `v12=v7a1/h2`.
- A* node: `v5=v2a4/(g2,f5)`.
- Meta-rule nodes: `v9=v7a6/(g5,f5,M1,M2)` and `v8=v7a1/(g4,f6,no rules)`.
