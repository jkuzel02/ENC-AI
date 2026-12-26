# 05 — Informed search and heuristics

## Using knowledge in the problem representation

**A heuristic is a shortcut that helps the search decide which moves to try.**

### Water-jug example

**Goal** — Start with two empty jugs. End with **2 L in the small jug (B)** and nothing in the big jug (A).

You have unlimited water but no measuring marks. You can fill a jug, empty it, or pour from one jug to the other. **Stop pouring when one jug is empty or the other is full.**

**The trick** — Fill B (3 L) and pour it into A (4 L). Now A has room for **just 1 L**. Refill B and pour again. A fills up and **2 L stay in B**.

![Fill B, pour it into A, then refill B. Only 1 L fits in A, so 2 L stay in B. Empty A.](img/water-jugs.svg)

#### What does this teach us about search?

Look at the first picture. B is full and A is empty. You have three choices.

- **Empty B** — You’re back at the start. Skip it.
- **Fill A** — Both jugs would be full. Skip it.
- **Pour B into A** — You create the 1 L gap you need.

**The search goes from three choices to one.** The lecture’s shortcuts are to avoid filling both jugs, emptying both jugs, or pouring when that would leave one full and the other empty. *(Lecture 6, pp. 56–61.)*

## Heuristic functions

**In one sentence:** a heuristic function is a **quick guess calculator**. You give it *"where I am right now"*, and it gives back one number: **about how much effort is left to reach the goal.**

### Why do we need it?

- **Without a heuristic** ([uninformed search](04-uninformed-search.md)), the algorithm is blind. At every crossroads it has no clue which move gets closer to the goal, so it explores everything equally and wastes a lot of work.
- **With a heuristic**, at every crossroads the algorithm asks: *"which move leaves me looking closest to the goal?"* It tries the promising options first and skips huge chunks of useless exploration. *(Lecture 6, p. 62.)*
- **Why a guess instead of the exact distance?** If you already knew the exact remaining cost from every state, you wouldn't need to search at all — you'd already have the answer. A heuristic trades perfection for speed: it must be cheap to compute right now, even if it's rough.

> *Everyday analogy (outside `class/`):* Imagine driving from **Brno to Prague** without looking at the road network. The **straight-line distance** on a map ("as the crow flies", ~185 km) isn't the real driving distance (roads curve and detour), but it's a fast, cheap guess that immediately tells you whether turning left or right moves you *toward* Prague. That straight-line distance is a heuristic.

### Putting it into notation

In search, we write that guess calculator as `h`:

```text
h(v_i) = estimated cost from state v_i to the nearest goal state
```

There is no single universal formula. A heuristic is **problem-dependent**, and one problem can have many different valid heuristics. *(Lecture 6, pp. 62–63.)*

![What a heuristic function does, admissibility, and consistency](img/heuristic-function.svg)

### Four safety rules (so a bad guess doesn't fool the search)

1. **Never negative** — `h(v) ≥ 0`. Remaining cost can't be less than zero.
2. **Zero at the goal** — `h(g) = 0`. Once you're already at a goal state, there is zero cost left.
3. **Admissible (for tree search)** — *never overestimate*. The guess can be too low or exact, never higher than the true remaining cost. Think of it as an optimistic lower bound.
4. **Consistent (for graph search)** — *stay realistic from one step to the next*:

```text
h(v_i) ≤ c(v_i, v_j, a_k) + h(v_j)
for every step v_i → v_j via action a_k (with step cost c > 0)
```

In plain words: if you're at `v_i` and take one move to a neighbor `v_j` for cost `c`, your guess from `v_i` can't be larger than *the cost of that step* plus *your guess from `v_j`*. Each step shouldn't make your estimate suddenly drop by more than the step itself cost.

**Good rule of thumb:** every consistent heuristic is automatically admissible (though an admissible heuristic isn't always consistent). *(Lecture 6, p. 63.)*

### Concrete example: the 8-puzzle

![8-puzzle start and goal states with h_1 misplaced-tiles and h_2 Manhattan-distance examples](img/eight-puzzle-heuristics.svg)

You have a 3×3 board with tiles `1–8` and one empty space (`_`). The allowed actions move the empty space left (`a_1`), right (`a_2`), up (`a_3`), or down (`a_4`). *(Lecture 6, p. 64.)*

```text
Start state    Goal state
7 2 4          _ 1 2
5 _ 6          3 4 5
8 3 1          6 7 8
```

Two classic heuristics for this puzzle:

- **`h_1` — misplaced tiles:** count how many numbered tiles are *not* in their goal position (ignoring the blank space).
  - Start state (`7 2 4 / 5 _ 6 / 8 3 1`): all 8 tiles are out of place → **`h_1 = 8`**.
  - Other examples from the slide:
    - `7 1 2 / _ 3 6 / 5 8 4` → tiles `1` and `2` are home, 6 are wrong → **`h_1 = 6`**.
    - `1 _ 2 / 3 4 5 / 6 7 8` → only tile `1` is wrong → **`h_1 = 1`**.
  *(Lecture 6, pp. 64–65.)*

- **`h_2` — Manhattan distance (horizontal + vertical distance):** for each numbered tile, count how many grid steps left/right and up/down it would take to reach its goal spot if tiles could pass through each other, then add those counts up.
  - For the start state:
    - tile `7`: 3, tile `2`: 1, tile `4`: 2, tile `5`: 2
    - tile `6`: 3, tile `8`: 2, tile `3`: 2, tile `1`: 3
    - Total: `h_2 = 3 + 1 + 2 + 2 + 3 + 2 + 2 + 3` = **`18`**.
  *(Lecture 6, p. 66.)*

#### Which one is better?

The true minimum number of moves from that start state is **`h* = 26`**. *(Lecture 6, p. 67.)*

- `h_1 = 8 ≤ 26` — safe, never overestimates, but very rough.
- `h_2 = 18 ≤ 26` — still safe, and **much closer** to the real cost of 26.

The source concludes that **both `h_1` and `h_2` are admissible and consistent**. *(Lecture 6, p. 67.)*

> *Study takeaway (not directly worded on the slide):* both heuristics are legal, but `h_2` gives the search sharper guidance because it measures *how far* tiles need to move, not just *whether* they are wrong. You'll see the payoff in generated node counts in [Effective branching factor and heuristic comparison](#effective-branching-factor-and-heuristic-comparison).

## Best-first search, greedy search, and A*

Strip away the formulas and **all three names describe one simple 3-step loop**:

1. Keep a **to-do list** of states to check next (a priority queue called the *fringe*).
2. Give each state a **score `f`** (lower = try first).
3. Pick the **lowest-score state**, add its neighbors to the list, and repeat until you reach the goal.

That loop is **best-first search**. Here **`f`** stands for **evaluation function**. **Greedy** and **A\*** are just two different ways to compute `f`:

- **Greedy best-first search:** `f = h` — *only looks ahead.*
- **A\*:** `f = g + h` — *looks behind (`g`) and ahead (`h`).* *(Lecture 6, pp. 68–69, 83.)*

### 1. Greedy best-first search — pick what looks closest right now

- **Score:** `f(v_i) = h(v_i)`.
- **How it thinks:** always jump to the state that *looks* closest to the goal. It **ignores how much cost it already spent** getting there.
- **Main catch:** fast and optimistic, but can get fooled into taking an expensive detour or getting stuck.

**Five-cell puzzle example:** 2 white stones, 2 black stones, 1 empty slot. Goal: same-color stones together with white on the right. Move costs: slide to adjacent empty slot = `1`, jump over 1 stone = `1`, jump over 2 stones = `2`. Heuristic `h` = *fewest wrongly occupied fields compared with the goal states (including the empty field)*. The trace starts at `h = 4`, then finds `h = 3, 2, 0`. *(Lecture 6, pp. 70–81.)*

![Five-cell puzzle start state, three goal states, and move costs](img/five-cell-puzzle.svg)

| Property | Greedy tree version | Greedy graph version |
|---|---|---|
| Time / space | `O(b^m)` | `O(b^m)` |
| Complete | No | Yes, only in a finite state space |
| Optimal | No | No |

Here `b` is the **branching factor** (max successors per state) and `m` is the **max depth** of the state space. A good heuristic can cut time and memory dramatically in practice, but greedy gives **no general guarantee of completeness or optimality**. *(Lecture 6, p. 82.)*

*Node fields in memory:* `node.id`, `node.state`, `node.parent`, `node.action`, `node.pathEval = h(v_i)`. *(Lecture 6, p. 69.)*

### 2. A* — add what you spent + what's left

- **Score:** `f(v_i) = g(v_i) + h(v_i)`.
- **How it thinks:** fixes greedy's tunnel vision by adding:
  - `g(v_i)` = **actual cost already spent** from start to `v_i`.
  - `h(v_i)` = **estimated cost left** from `v_i` to the nearest goal.
  - `f(v_i)` = estimated **total** path cost through `v_i`.

> *Brno → Prague analogy (outside `class/`):* Greedy only asks *"how close am I to Prague?"* A\* asks *"how far did I already drive **+** how far is left?"*

![A* evaluation function](img/astar-heuristic.svg)

In the five-cell puzzle trace, the start node has `g = 0, h = 4, f = 4`; successors include `g = 1, h = 4, f = 5` and `g = 2, h = 3, f = 5`. *(Lecture 6, pp. 84–89.)*

*Node fields in memory:* same as greedy, plus `node.pathCost = g(v_i)` and `node.pathEval = f(v_i) = g(v_i) + h(v_i)`. *(Lecture 6, p. 83.)*

#### Graph A* properties

- **Complete:** yes.
- **Optimal:** yes, **if `h` is consistent**.
- **Time / memory:** depends on heuristic quality, generally exponential; **running out of memory** is the main bottleneck on hard tasks. *(Lecture 6, p. 90.)*

Memory-saving variants listed in the lecture:
- **IDA\*** (*Iterative Deepening A\**) — same idea as IDS.
- **Bidirectional A\*** — same idea as BIDI.
- **MA\*** (*Memory-bounded A\**) — adapts to available memory.
- **SMA\*** (*Simplified MA\**) — simplified limited-memory version. *(Lecture 6, p. 90.)*

### 3. Greedy vs A* at a glance

![Illustrative comparison of Greedy picking total cost 11 vs A star picking total cost 7](img/greedy-vs-astar.svg)

| Question | Greedy best-first | A* |
|---|---|---|
| Score `f(v_i)` | `h(v_i)` (guess ahead only) | `g(v_i) + h(v_i)` (spent + guess ahead) |
| Uses actual cost so far? | No | Yes |
| Graph version complete? | Only in finite state space | Yes |
| Graph version optimal? | No | Yes (if `h` is consistent) |
| Main weakness | Can chase a bad shortcut | Uses a lot of memory |

## Effective branching factor and heuristic comparison

If A* generates `N` vertices while finding a solution at **depth** `d`, the effective **branching factor** `b^*` is the branching factor of a tree with `N+1` vertices that uninformed search would need:


```text
N+1=1+b^*+(b^*)^2+…+(b^*)^d.
```


For `N=52,d=5`, `0=-52+b^*+(b^*)^2+…+(b^*)^5`, giving `b^*≈1.92`. The source compares `b^*(h_1)=3.5` and `b^*(h_2)=1.8`; `h_2` is better because fewer states are generated on average.

If `h_1≥ h_2` pointwise, then `b^*(h_1)≤ b^*(h_2)`. Ideally `b^*` is close to 1. Initial and goal states affect `b^*`, so heuristic comparison requires statistical evaluation.

A comparison of 1,200 random eight-puzzle tasks with solution lengths 2–24 evaluates IDS (Iterative Deepening Search), A*(`h_1`), and A*(`h_2`). The main trend is that both A* heuristics greatly reduce generated nodes at greater depths, with `h_2` generally having the lower effective branching factor. Representative values:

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

How do you actually **invent** a heuristic that never overestimates? There are two simple tricks.

![Constructing admissible heuristics using relaxation and max](img/heuristic-relaxation.svg)

### Trick 1: Relaxation — loosen the rules to make an easier puzzle

**In one sentence:** take the real problem, **remove or loosen one or more rules**, and solve the easier version. Because cheating makes the puzzle easier, the easiest way to solve the *relaxed* puzzle is **always ≤** the real cost — so it never overestimates.

#### 8-puzzle example

- **Real rule:** a tile can move only to a **neighboring** cell, **and** that cell must be **empty**.
- **Relaxed versions:**
  1. **Keep "neighboring", drop "empty"** (tiles can move through each other) → exact cost = **Manhattan distance (`h_2`)**.
  2. **Keep "empty", drop "neighboring"** (any tile can teleport into the empty slot).
  3. **Drop both rules** (any tile can jump to any square, even if occupied) → exact cost = **misplaced tiles (`h_1`)**. *(Lecture 6, pp. 93–94.)*

#### Why this is guaranteed to be admissible

1. Allowing extra moves means the relaxed problem's state graph contains the real graph (*supergraph*).
2. So the real optimal solution still works in the relaxed problem — and the relaxed problem might even have a shorter shortcut.
3. Therefore: **optimal relaxed cost ≤ optimal real cost** (admissible, and noted in the source as supporting consistency and optimal search). *(Lecture 6, p. 94.)*

**Bonus:** if a problem is specified formally, a computer can generate relaxations automatically — e.g. **ABSOLVER**, which found the first usable heuristic for Rubik's Cube. *(Lecture 6, p. 95.)*

### Trick 2: Combine several heuristics with `max`

If you have multiple admissible heuristics and none is always the best, just take the **largest** value at each state:

```text
h(v_i) = max(h_1(v_i), …, h_m(v_i))
```

- Since none of them overestimate, even the biggest one still **never overestimates** — and it gives the sharpest guess.
- **Source caution:** the slide claims that if all component heuristics are admissible, the maximum is both admissible *and consistent*. Mathematically, admissibility guarantees an admissible maximum; **consistency does not follow from admissibility alone** and requires consistent components or a separate proof.
- **Practical rule:** make sure `h` is cheap to calculate — don't pick a heuristic that needs a full search algorithm just to compute the guess.

## Knowledge in the control strategy

The five-cell puzzle also uses meta-rules: **M1** prefers a jump over moving to an adjacent field; **M2** prefers a jump whose stone occupies a field belonging to the target state. The strategy prefers states with more active meta-rules and breaks ties using the ordinary evaluation function. Domain knowledge can guide search directly through action ordering/control rules, not only through a heuristic function.

## Test-me Questions

### Shortcuts and heuristic functions

1. How can domain knowledge shrink the search space *before* you even define a heuristic function? Give one shortcut from the water-jug problem.
2. In one sentence, what does a heuristic function `h(v_i)` estimate? Why do we use a rough guess instead of the exact remaining cost?
3. What are the four rules for a well-behaved heuristic (`h(v) ≥ 0`, `h(g) = 0`, admissibility, consistency)? How are consistency and admissibility related?
4. In the 8-puzzle, what do `h_1` (misplaced tiles) and `h_2` (Manhattan distance) measure? With true cost `h* = 26`, what values do they give for the start state, and why is `h_2` more informative?

### Best-first search, Greedy, and A*

5. What is the shared 3-step loop behind best-first search? What does the evaluation function `f` represent?
6. How do Greedy best-first search and A\* differ in how they calculate `f`? Why can Greedy get fooled into picking a worse path?
7. What do `g(v_i)` and `h(v_i)` mean in A\*? Which extra field does an A\* node store in memory compared with a Greedy node?
8. Compare tree and graph Greedy search with graph A\* for completeness and optimality. What condition makes graph A\* optimal?
9. What is the main bottleneck for A\* on complex tasks? Name two memory-saving variants of A\* from the lecture and the uninformed algorithm each mirrors.

### Comparing and constructing heuristics

10. What does the effective branching factor `b*` measure? Is a higher or lower `b*` better, and what is the ideal value?
11. If `h_1 ≥ h_2` pointwise, how do `b*(h_1)` and `b*(h_2)` compare? Why must heuristic comparisons be done statistically across many tasks?
12. What is **relaxation**, and why is the optimal cost of a relaxed problem guaranteed to be admissible? Map the 8-puzzle's misplaced-tile (`h_1`) and Manhattan (`h_2`) heuristics to their relaxed rules.
13. How do you combine several admissible heuristics into one? What is the mathematical catch in the lecture's claim about consistency of `max(h_1, …, h_m)`?
14. How do meta-rules (**M1**, **M2**) in the five-cell puzzle guide search differently from a heuristic function?

---

## Sources

- Water-jug shortcuts — `class/2026_Lekce_06_CZ_Neinformovane_metody_-_BDI_.pdf`, pp. 56–61.
- Informed search and heuristic functions (properties, 8-puzzle `h_1`, `h_2`, `h* = 26`) — `class/2026_Lekce_06_CZ_Neinformovane_metody_-_BDI_.pdf`, pp. 62–67.
- Best-first search and Greedy best-first search (node fields, five-cell puzzle, properties) — `class/2026_Lekce_06_CZ_Neinformovane_metody_-_BDI_.pdf`, pp. 68–82.
- A\* algorithm (evaluation function, node fields, five-cell trace, properties, memory-saving variants) — `class/2026_Lekce_06_CZ_Neinformovane_metody_-_BDI_.pdf`, pp. 83–90.
- Effective branching factor and 1,200-task 8-puzzle comparison — `class/2026_Lekce_06_CZ_Neinformovane_metody_-_BDI_.pdf`, pp. 91–92.
- Constructing admissible heuristics (relaxation, ABSOLVER, combining with `max`) and meta-rules — `class/2026_Lekce_06_CZ_Neinformovane_metody_-_BDI_.pdf`, pp. 93–95+.
