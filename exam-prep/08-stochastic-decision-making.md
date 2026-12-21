# 08 — Stochastic decision-making

Source: `class/2026_Lekce_07_CZ_Stochasticke_prostredi.pdf`, especially “Rozhodování ve stochastickém prostředí”, “Jednostupňové rozhodovací sítě”, “Rozhodovací síť”, and “Markovův rozhodovací proces”.

## Stochastic environments and one-shot decisions

A stochastic environment is one in which actions do not always lead to the same result. The decision theory in the slides assumes that the agent knows its available actions, can describe each action's effects by a probability distribution over outcomes, and expresses preferences over outcomes through utility functions.

**Decision variables** model the agent's choices; **chance/random variables** model random events. Both require explicitly defined domains. A **possible world** `ω` is a complete combination of variable values relevant to the system or agent.

The mail-delivery robot chooses a longer safer route or shorter more dangerous route and whether to wear armor. Armor reduces fall damage but consumes more energy; both routes retain some fall risk. The variables and domains are:

```text
která_cesta    ∈ {krátká, dlouhá}
obléct_brnění  ∈ {ano, ne}
pád            ∈ {pravda, nepravda}
```

Terminal outcomes additionally use `rychlost ∈ {rychlá, pomalá}`, `spotřeba ∈ {malá, velká}`, and `poškození ∈ {žádné, střední, těžké}`. Worksheet questions ask for decision/chance variables, domains, a decision tree with armor decided first, and best/worst possible worlds.

In a decision tree, squares are decision nodes (decision variables), circles are chance nodes (chance variables), triangles are terminal outcomes (possible worlds `ω`), and arrows are labeled by actions or random events. Edge labels need not literally equal variable values. The assigned order is armor decision → route decision → fall chance node → terminal world.

The terminal outcomes printed in the slide are:

| Armor | Route | Fall | Outcome |
|---|---|---|---|
| ano | krátká | ano | rychlé, velká spotřeba, střední poškození |
| ano | krátká | ne | rychlé, velká spotřeba, bez poškození |
| ano | dlouhá | ano | pomalé, velká spotřeba, střední poškození |
| ano | dlouhá | ne | pomalé, velká spotřeba, bez poškození |
| ne | krátká | ano | rychlé, malá spotřeba, těžké poškození |
| ne | krátká | ne | rychlé, malá spotřeba, bez poškození |
| ne | dlouhá | ano | pomalé, malá spotřeba, těžké poškození |
| ne | dlouhá | ne | pomalé, malá spotřeba, bez poškození |

Using the slide's utility table reproduced below, the best possible world is **no armor + short route + no fall**, `u=100`; the worst is **no armor + long route + fall**, `u=0`.

For a one-shot decision, choose the action with highest expected utility:


```text
EU(a)=Σ(ω) P(ω∣ a)u(ω), a^*=arg max_a EU(a).
```


This standard formula is reconstructed from the surrounding definition because the slide formula image was not fully extracted.

## Single-stage decision networks

Decision trees are not always the most suitable representation. A **single-stage decision network** represents the same problem more compactly:

| Element | Representation |
|---|---|
| Decision variable | Decision node, rectangle. |
| Chance variable | Chance node, ellipse. |
| Utility | Utility node, diamond. |
| Dependencies/influence direction | Arrows. |

![Decision-network elements](img/decision-network-elements.svg)

When several decision variables exist, a total order of decisions specifies when their values are chosen. Decision nodes preceding a node in that order are its parents. In the robot example, `obléct_brnění → která_cesta`: armor is decided before route.

Every chance node has a domain and conditional probabilities depending on its parents, which can be chance or decision nodes. For the robot, fall probability depends directly only on route:

| Route | Fall | Probability |
|---|---|---:|
| krátká | pravda | 0.20 |
| krátká | nepravda | 0.80 |
| dlouhá | pravda | 0.01 |
| dlouhá | nepravda | 0.99 |

Armor does not directly alter fall probability; it affects utility outcomes associated with a fall.

Utility is a function of its parents. Utility parents may be chance nodes, decision nodes, or both. Here utility depends on armor, route, and fall:

| Armor | Route | Fall | Utility |
|---|---|---|---:|
| ano | krátká | pravda | 35 |
| ano | krátká | nepravda | 95 |
| ano | dlouhá | pravda | 30 |
| ano | dlouhá | nepravda | 75 |
| ne | krátká | pravda | 3 |
| ne | krátká | nepravda | 100 |
| ne | dlouhá | pravda | 0 |
| ne | dlouhá | nepravda | 80 |

A **policy** specifies a concrete value for every decision variable. The source's `Value_elimination(DN)` algorithm is:

```text
1. Prune nodes that are not ancestors of the utility node.
2. Sum out all chance nodes.
3. v* ← max(f ∈ F) f
4. d* ← argmax(f ∈ F) f
return d*, v*
```

It returns optimal policy `d^*` and expected utility `v^*`. No nodes can be pruned in the robot network because all variables are ancestors of utility. Summing out `pád` gives:

| Armor | Route | Expected-utility calculation | Result |
|---|---|---|---:|
| ano | krátká | `0.2(35)+0.8(95)` | 83.00 |
| ano | dlouhá | `0.01(30)+0.99(75)` | 74.55 |
| ne | krátká | `0.2(3)+0.8(100)` | 80.60 |
| ne | dlouhá | `0.01(0)+0.99(80)` | 79.20 |

From the printed numbers, the optimal policy is **wear armor + choose short route**, with expected utility **83**. The slide labels the last column `P(pád|která_cesta)`, but the calculations are expected utilities, not probabilities—a source labeling error.

## Sequential decisions and general decision networks

A sequential decision process consists of successive decisions. Every decision affects the subsequent environment state, future decisions, and available options. Useful modeling tools include decision networks and Markov decision processes.

A general **decision network** generalizes a single-stage network and is a directed acyclic graph (DAG). Chance nodes are ovals, decision nodes rectangles, and utility nodes diamonds. Arrow meanings differ by destination:

- into a decision node: information available when that decision is made;
- into a chance node: probabilistic dependence;
- into the utility node: factors on which utility depends.

A complete design also includes domains of decision/chance variables, conditional probabilities of chance variables given parents, and utility values. Probabilities and utilities are assigned to values or combinations through **factors**.

The umbrella example decides whether to take an umbrella based only on a weather forecast. Variables are `vzít_deštník` (decision), `počasí` (actual weather), and `předpověď` (forecast). Relevant structure is:

```text
počasí → předpověď → vzít_deštník
  ╲                         ↓
   └────────────────→ užitek
```

The arrow into the decision represents available information, not causal influence on weather. Probability factors are `P(no rain)=0.7`, `P(rain)=0.3`, and:

| Actual weather | Forecast | Probability |
|---|---|---:|
| No rain | Sunny | 0.70 |
| No rain | Cloudy | 0.20 |
| No rain | Rainy | 0.10 |
| Rain | Sunny | 0.15 |
| Rain | Cloudy | 0.25 |
| Rain | Rainy | 0.60 |

Utility `u(weather,umbrella)` is:

| Weather | Take umbrella | Utility |
|---|---|---:|
| No rain | ano | 20 |
| No rain | ne | 100 |
| Rain | ano | 70 |
| Rain | ne | 0 |

Thus the factors are `P(počasí)`, `P(předpověď∣počasí)`, and `u(počasí,vzít_deštník)`.

A **policy** specifies what the agent should do in every possible situation. It consists of decision functions; each decision variable has a function assigning a value for every assignment of its parents. Thus a policy specifies an action for every possible combination of observations. Examples include always taking an umbrella, never taking one, taking one only for a sunny forecast, or only for a cloudy forecast. A possible world is one combination of values of all chance, decision, and observed variables affecting the agent or system. The worksheet's sample policy assigns no umbrella for sunny, umbrella for cloudy, and no umbrella for rainy forecasts in both actual-weather states.

For a small number of nodes, enumerate all policies, evaluate expected utility, and select the best. For larger problems, variable elimination reduces the number of policies by always working on the last remaining decision, finding the optimal decision for every assignment of its parents, replacing it with a factor containing maximum values, recording `argmax` decision functions, and recursively processing the smaller network.

```text
VE_DN(DN):
Remove all variables that are not ancestors of the utility node.
Create a factor in F_S for each conditional probability and the utility.
While decision nodes remain:
    Sum out each random variable that is not a parent of a decision node.
    Let D be the last decision remaining.
    D occurs only in a factor F(D,V1,...,Vk), where V1,...,Vk are parents of D.
    Add max_D F to F_S.
    Add argmax_D F to D_S.
Sum out all remaining random variables.
Return D_S and the product of the remaining factors.
```

The outputs are `D_S`, the set of decision functions forming the policy, and expected utility.

After summing out actual weather, the umbrella factor over forecast and umbrella decision is:

| Forecast | Umbrella: yes | Umbrella: no | Maximum choice |
|---|---:|---:|---|
| Sunny | 12.95 | 49.00 | no |
| Cloudy | 8.05 | 14.00 | no |
| Rainy | 14.00 | 7.00 | yes |

For example:


```text
F(sunny,yes)=0.7(0.7)(20)+0.3(0.15)(70)=12.95,
```


```text
F(sunny,no)=0.7(0.7)(100)+0.3(0.15)(0)=49.00.
```


The resulting optimal policy is no umbrella for sunny, no umbrella for cloudy, and umbrella for rainy. A derived numerical check, not printed as a final slide result, is `P(sunny)=0.535`, `P(cloudy)=0.215`, `P(rainy)=0.25`, and policy expected utility `0.535(49)+0.215(14)+0.25(14)=32.725`.

### Doctor decision-network example

At the start of an examination, the doctor has only the patient's symptoms and can choose tests that help select an appropriate treatment. Tests do not affect the patient's health, but test results may depend on physiology. Even correct treatment has an uncertain outcome because it depends on the patient's current state, including remaining physical strength. The resulting utility depends directly on the performed tests and the treatment outcome.

- **Decision variables:** `testy` (tests), `léčba` (treatment).
- **Chance variables:** `nemoc` (disease), `symptomy` (symptoms), `výsledky_testů` (test results), `výsledek_léčby` (treatment outcome).
- **Information/dependency structure shown in the slide:** disease influences symptoms and can influence test results and treatment outcome; symptoms inform the test decision; tests produce test results and precede treatment; test results inform treatment; treatment and the patient's condition influence treatment outcome; utility depends on tests and treatment outcome.

This example complements the umbrella example: arrows into a decision represent information available at that decision, while arrows into chance nodes represent probabilistic dependencies.

## Markov decision processes

A **transition system** models the possible states of a deterministic system and transitions between them based on actions; see [05-uninformed-search.md](05-uninformed-search.md) for the formal definitions. An **MDP** models a process that is discrete, fully observable, stochastic, and controlled. The **Markov property** requires the probability of transitioning from one state to another to depend only on the current state and action. An MDP extends a transition system with probabilistic transitions and rewards.

The source defines an MDP as an ordered quadruple, but the tuple graphic was not extracted. The pseudocode identifies its components as `(S,A,P,R)`: states, actions, transition function `P(s'∣ s,a)`, and reward function `R(s,a)`. The discount factor `γ` is supplied separately in the algorithms. MDPs allow consequences over an infinite horizon, not merely the next decision.

A policy specifies the action to take in every state/situation; an optimal policy maximizes long-term reward. Because slide formula images were omitted, the standard forms consistent with the pseudocode are:


```text
V^π(s)=𝔼_π[Σ(t=0..∞) γ^tR(s_t,a_t)∣ s_0=s],
 V^*(s)=max_π V^π(s).
```


Here `γ` is the discount factor; near-term rewards have greater influence; policy value is discounted cumulative reward.

### Value iteration

Value iteration repeatedly updates state values to maximize long-term reward. Inputs are `S,A,P,R,γ,ε`, where `ε` is convergence tolerance. Initialization is `V_0(s)=0` for every state and `k=0`. The update is:


```text
V_k(s)=max_a[R(s,a)+γΣ(s'in S) P(s'∣ s,a)V_(k-1)(s')].
```


Policy extraction is:


```text
π^*(s)=arg max_a[R(s,a)+γΣ(s'in S) P(s'∣ s,a)V_k(s')].
```


The algorithm returns an approximately optimal policy and state-value function. The extracted stopping condition says `until max_s |V_k(s) - V_{k-1}(s)| ≥ ε`; the standard convergence test is that maximum change becomes **less than or equal to** `ε`, not greater than or equal to it.

### Policy iteration

Policy iteration alternates policy evaluation (compute values for the current policy) and policy improvement (change actions when another action improves value). The standard evaluation equation is:


```text
V^π(s)=R(s,π(s))+γΣ(s') P(s'∣ s,π(s))V^π(s').
```


Action value used for improvement is:


```text
Q(s,a)=R(s,a)+γΣ(s') P(s'∣ s,a)V(s').
```


If `Q(s,a)>V(s)`, set `π(s)=a`; repeat until no policy change occurs. The extracted pseudocode prints `R(s,a)` in evaluation and uses `π(s)` inside the transition sum while testing other actions; conceptually evaluation should use `R(s,π(s))`, and `Q(s,a)` should use `P(s'∣ s,a)`.

| Aspect | Value iteration | Policy iteration |
|---|---|---|
| Convergence speed | Lower* | Higher |
| Efficiency for large state spaces | Higher | Lower** |
| Value calculation | Approximate only | Exact |
| Computation per iteration | Lower | Higher** |

(*) Particularly noticeable with high discount factors. (**) Policy iteration must solve a system of linear equations during policy evaluation.

## Source limitations

Several formulas and diagrams in Lecture 7 are slide images and are absent from text extraction. Standard formulas above are explicitly marked as reconstructed from surrounding pseudocode/definitions. The source's likely typographical errors are flagged rather than silently reproduced. AI news and repeated project slides are covered in [17-ai-news-and-industry-context.md](17-ai-news-and-industry-context.md) and [01-course-and-project-administration.md](01-course-and-project-administration.md).

## Additional decision and MDP details

- Value iteration and policy iteration are the slides' dynamic-programming approaches to finding an optimal MDP policy. Policy iteration initializes `π(s)` arbitrarily for every state and returns the resulting optimal policy `π*`.

### Additional MDP detail

- Value iteration may stop after a **prescribed number of iterations** as an alternative to the epsilon convergence criterion.
