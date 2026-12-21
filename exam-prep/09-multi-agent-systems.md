# 09 — Multi-agent systems and structured handoffs

Sources: `class/2026_Lekce_08_CZ_MAS.pdf` and `class/2026-ENC-AI_Seminar_04_(Lab_worksheet).pdf` with its Markdown/ZIP copy. The PDF and Markdown versions of Seminar 4 contain the same worksheet and are consolidated.

## MAS foundations

A **multi-agent system (MAS)** is a system composed of multiple autonomous agents operating in the same environment. The lecture assumes agents are intelligent and act strategically; every agent has its own information about the world and other agents and its own utility function depending on the outcome; the outcome depends on the actions of all agents. Agents that do not behave strategically are treated as part of **nature**, a special agent-like component with no preferences and no strategic action.

A MAS always consists of **agents + environment**. Typical additional components are **interactions + communication**. Interaction is the process in which agents exchange information, influence one another's actions, and coordinate behavior. Communication commonly serves a specific interaction purpose such as cooperation. Reasons for interaction include agents' goals, need to share resources, and sharing services or capabilities. BDI agents and their AgentSpeak/Jason implementation are covered in [07-bdi-prs-and-jason.md](07-bdi-prs-and-jason.md), rather than duplicated here.

## Types and interaction scenarios

| Type | Distinguishing features |
|---|---|
| Cooperative | Shared goal, often shared utility; agents share information and resources. |
| Competitive | Opposing goals; utility may be shared within a group or individual; competition for limited resources. |
| Hierarchical | Structured levels; higher-level agents direct and coordinate lower-level agents; utility may depend on role. |
| Heterogeneous | Different agent types, capabilities, goals, tasks, or operating-environment parts; utility and coordination must accommodate heterogeneity. |

The slides use `u_S` for utility alone, `u_C` for utility with cooperating agents, and `u_M` for utility with non-cooperating agents. These inequalities are illustrative scenario models, not universal laws.

| Scenario | Meaning | Slide inequality |
|---|---|---|
| Cooperation | Agents share or agree on common goals. | `u_C>u_S` |
| Coordination | Different goals, but agreement on a nonconflicting course of action. | `u_S≥ u_C>u_M` |
| Conflict | Different goals and conflicting approaches. | `u_S>u_M` |
| Competitive cooperation | Cooperate toward one goal while competing in other respects. | `u_C≥ u_M>u_S` |
| Coexistence | Operate without interaction; goals and activities remain separate. | `u_M≈ u_S`; ideal independence `u_C=u_S` |
| Alliance | Form alliances around a common goal, potentially conflicting with outsiders. | `u_C>u_S` inside alliance; `u_C>u_M` compared with outside it |
| Asymmetric interaction | A dominant agent strongly affects a subordinate without being equally affected. | Dominant: `u_S≈ u_C`; subordinate: `u_S≥ u_M` |

Interaction channels are direct interaction, indirect interaction through the environment, and indirect interaction through an intermediary. An intermediary can be passive (only forwards messages) or active (moderates communication or decides).

![MAS interaction channels](img/mas-interaction-channels.svg)

## Direct and indirect interaction

**Direct interaction** occurs between concrete, mutually known sender and recipient agents. Advantages are speed/efficiency, no intermediary delay, flexibility through immediate responses, simple implementation, and accurate targeted delivery. Disadvantages are recipient availability, network load, congestion with many agents, need to know identities/addresses, and difficulty scaling pairwise interactions.

**Indirect interaction through the environment** lets agents store and interpret information in the environment. It can occur through changes in the environment (a robot places an object as a signal that another robot may work there) or passive environmental elements such as a bulletin board or service directory.

A **blackboard** is shared space where agents leave messages. An agent intending to perform a request observes the blackboard and responds to posted requests. Advantages are that the recipient need not be known in advance, suitability for decentralized/dynamic systems, and preserved communication history. Disadvantages are possible congestion and the need to inspect the board regularly. The factory example has robots leaving production-task status messages and retrieving information.

Modern blackboard components are:

| Component | Role |
|---|---|
| Blackboard | Centralized structured shared state—often JSON, a database, or Redis—containing the initial problem, partial findings, hypotheses, and evolving solutions. |
| Knowledge sources | Independent specialized agents with tools/domain expertise. They are never called directly; they monitor the board, contribute when state matches their expertise, and become quiet again. |
| Control/orchestration layer | Lightweight supervisor/event loop that evaluates board state, selects the next agent, resolves conflicting edits, and determines consensus or completion. |

A Thoughtworks example describes 10 engineers working for four days on an emergency aviation operations system (IROps), using a shared Git monorepo as the blackboard with architecture plans, task lists, code, and status updates. Independent programming, testing, and planning agents use a continuous `commit-and-rebase` workflow: read current repository state, take an unblocked task, write code, submit updates; other agents immediately see changes and adapt without direct communication.

A **service directory** centrally or distributively stores information about services or capabilities offered by agents. A sender queries it to find a suitable recipient. Advantages are precise routing to competent agents and effectiveness with large populations. Its disadvantage is dependence on updates; stale information can cause errors. Examples include logistics (find the nearest robot capable of heavy cargo), enterprise architectures (LangGraph, AutoGen, JADE), discovery protocols (OWL-S, Kubernetes service discovery adapted for agents, MCP registries, A2A), and trust verification (decentralized identifiers or blockchain registries can verify insurance before awarding a contract).

The cold-chain example has a refrigeration failure in Austria while berries travel from Spain to Brno. Participants are Cargo Guardian (IoT sensors on pallets monitoring temperature and shelf life), Orchestration agent (coordinates delivery according to retailer SLA), Service Directory agent (live capabilities, APIs, reputation, capacity, coordinates), 3PL carrier agents (nearby refrigerated trailers), Cold-storage agents (local transshipment/warehousing capacity), and Customs and compliance agent (transit documents and food-safety rules).

**Indirect interaction through an intermediary** uses a specialized agent that receives requests and routes them to suitable recipients. It is useful for large, heterogeneous, dynamically changing systems. Advantages are decentralized responsibility, ordinary agents need not know system structure, and easy addition of new agents/services. Disadvantages are intermediary as a critical single point of failure and higher operational overhead.

| Role | Purpose | Example |
|---|---|---|
| Mediator | Negotiation and conflict resolution; analyzes requests/goals and helps reach agreement without taking full control. | Helps two agents compromise on resource allocation. |
| Broker | Intermediates trade/exchange; maintains directories of resources/services/capabilities and matches demand with supply. | Matches an agent needing shipment delivery with the best carrier. |
| Facilitator | Provides infrastructure/framework for communication and cooperation; supplies information access and supports system-wide efficiency. | Allocates robot tasks according to current state and capabilities. |

## Social model

A **social model** describes agent interaction and communication using human social structures and rules. Key aspects are roles and hierarchy (leader, follower, mediator; hierarchy affects whom an agent communicates with and how), rules and norms (support effective nonconflicting communication; fixed or adaptively developed), social motivation (share knowledge, cooperate, or compete), trust and reputation (reputation inferred from interaction history and affecting whether communication is initiated and how it is answered), and social network (nodes are agents, edges interactions; proximity, trust, and relationships determine communication patterns).

Benefits are smoother interaction and fewer conflicts through norms, scalability without communication congestion, adaptability to changing conditions/new agents, and greater realism and practical applicability.

## Communication protocols

Communication protocols define rules and structure for exchanging information, cooperation and coordination, message format, interaction sequence, and responses to scenarios.

### Contract Net Protocol (CNP)

```text
Initiator sends Call for Proposal (CFP)
→ participants reply with proposals or refusals
→ initiator selects the best proposal
→ task is assigned
```

![Contract Net Protocol](img/contract-net-protocol.svg)

CNP allocates tasks through bids and negotiation. Its advantage is flexible decentralized control. Examples are a robot seeking help moving an object contacting other robots, logistics, production lines, and robot teams.

**Auction protocols** allocate limited resources. An auctioneer receives bids and selects a winner under predefined rules. Applications include computing capacity, commerce, and logistics. Each agent receives an initial sum of resources at creation and pays to use or provide services/resources. Variants are English (bids increase successively), Dutch (price decreases until somebody accepts), and first sealed-bid (every participant submits one secret bid). Advantages/disadvantages are effective allocation of scarce resources but difficult coordination with many agents.

**Argumentation protocols** exchange arguments to resolve conflicts and support decisions, including proposals, objections/rebuttals, defenses, and negotiation. Dialogue continues until one party accepts the other's arguments. Benefits are conflict resolution and potentially better decisions; costs are time and computational demand. Applications are electronic commerce and collective decisions in heterogeneous teams.

**Voting protocols** make a collective decision based on individual preferences. Each agent votes and a predefined rule such as majority or weighted voting determines the result. Two stages are collecting proposals and voting. Applications include choosing a leader or strategy. Benefit is democratic collective decision-making; drawbacks are possible inefficiency or deadlock.

**FIPA ACL protocols** are standardized protocols supporting queries, answers, proposals, negotiation, and informing. Benefits are standardization and interoperability; drawbacks are complex implementation and supporting systems. Their purpose is general MAS communication.

## Communication regimes and dialogues

| Regime | Meaning | Example use |
|---|---|---|
| Broadcasting | Send to all agents. | Auctions, service discovery. |
| Multicasting | Send only to a selected group. | Robot-team coordination. |
| Unicasting | Send to one concrete agent. | Task assignment or query. |
| Point-to-point | Similar to unicast but allows bidirectional exchange. | Negotiating tasks or resources. |
| Flooding | Repeatedly forward the message until it reaches its goal. | Unknown or changing topology. |

Dialogues are structured forms of information exchange. The appropriate type depends on goals, environment, and desired result and may be selected dynamically.

| Dialogue | Purpose | Example |
|---|---|---|
| Inquiry | Cooperatively find missing information/knowledge. | Ask another agent about current resource state or location. |
| Persuasion | Convince another agent of a claim so it changes its view or accepts new information. | Argue that one's strategy proposal is optimal. |
| Negotiation | Reach agreement when goals differ. | Commercial agents negotiate price and quantity. |
| Deliberation | Collectively decide the best solution or action for a common goal. | Robot team discusses the fastest delivery route. |
| Explanation | One agent explains its decision, action, or available information. | Autonomous car explains why it stopped at an intersection. |
| Settlement | Resolve conflict or discrepancy into an acceptable solution. | Agents dispute how to divide a limited shared CPU-time slot. |

These six cover cooperative and competitive scenarios.

## Elementary messages and languages

An elementary communicative message is the basic unit of MAS communication. It carries information, commands, or queries and enables coordination, knowledge sharing, and reactions to environmental changes.

| Message type | Purpose and structure | Examples |
|---|---|---|
| Query | Request specific information. | “What is the current warehouse state?” “Which route do you propose?” |
| Inform | Provide information or answer one/more agents. | “Warehouse is full.” “I propose route through A.” |
| Request | Ask for a concrete action, optionally with conditions. | “Pick up the object.” “Explore area B.” |
| Confirm | Confirm receipt/performance of a request or action. | “Object was picked up.” “Area B has been explored.” |
| Refuse | Reject a request or query, usually with a reason. | “I cannot fulfill the request; the resource is unavailable.” |
| Propose | Propose an action or alternative, optionally with conditions. | “Propose splitting the task into two parts.” |
| Status | Inform about current agent or environment state. | “Battery has 30% capacity.” “Route is blocked.” |

General message structure is: **sender** (identifying agent), **receiver** (agent or group), **performative/type** (query, information, request, etc.), **content** (information or instructions), **context** (temporal, spatial, or other conditions), and **priority** (message importance).

A communication language specifies message format, semantics, and protocols. Syntax is structure/rules for writing messages; semantics is meaning and receiver interpretation; pragmatics is context and goal, including which actions the message initiates; standardization provides compatibility between agents from different developers.

**KQML (Knowledge Query and Manipulation Language)** is an early MAS communication language. Messages contain performatives such as `ask-one`, `tell`, `recommend`, plus sender, receiver, content, and context. Content may be written in another language:

```text
(ask-one
  :sender AgentA
  :receiver AgentB
  :content (location Prague)
  :language KIF
  :ontology WeatherOntology)
```

Advantages are simple flexible syntax, support for queries/information sharing/coordination, and standardized performatives; disadvantage is less standardization than modern alternatives.

**FIPA ACL (Agent Communication Language)** is standardized by FIPA and derived from KQML. It is widely used and supports negotiation, cooperation, querying, and a broader range of interactions and communication regimes than KQML. It offers interoperability and finer analysis/planning of agent behavior. Platforms named are JADE for industrial/academic MAS and FIPA-OS for educational/experimental use.

## Supporting communication technologies

**JSON-LD** adds ontology and semantic links to JSON and supports agent communication and the semantic web. The example represents a Prague weather observation with `schema.org` and a weather ontology in `@context`, type `schema:Observation`, location Prague, coordinates `50.0755, 14.4378`, temperature `22 Celsius`, and observation time `2024-11-28T12:00:00Z`.

**SOAP** exchanges structured information in distributed systems using XML. Its **Envelope** is the mandatory message framework and XML namespaces; **Header** is optional metadata such as security, authentication, or routing; **Body** is the main content: query, response, or data. The example sends `GetTemperature` for Prague with an authentication header `AgentA / password123`; this is a worksheet illustration, not a recommended production credential design.

**REST** provides web-API-based communication between agents and systems. HTTP methods are `GET`, `POST`, `PUT`, `DELETE`. Agents can access other systems' data/services, including databases and sensors, and can expose APIs through which other agents call their functions. Data formats are usually JSON or XML. The example is `GET /api/weather?city=Prague HTTP/1.1` with `Host: api.example.com` and `Accept: application/json`, returning HTTP 200 and JSON containing city Prague, temperature 22, unit Celsius, and timestamp `2024-11-28T12:00:00Z`.

## Seminar 4: ReAct and multi-agent handoffs

The worksheet aims to build autonomous agent loops (Reasoning + Acting) and multi-agent teams using advanced prompt engineering, structured XML delimiters, and system-role definitions. Its three tasks are estimated at 25, 25, and 10 minutes. The title mentions Multi-Model Routing and Agentic RAG, but the extracted tasks do not contain concrete work on either.

### Task 1.1 — ReAct system prompt with loop detection

Design a production System Prompt for a diagnostic agent following:

```text
<thought>
<action>
<observation>
```

It must strictly define three pseudotools:

```text
vyhledat_v_logu(pattern)
restartovat_sluzbu(service_name)
dokoncit(sprava)
```

Additional rules are a maximum of **four reasoning steps** and, if an `<observation>` is identical to the previous step's observation, the agent must not repeat the same action. Required XML prompt sections are `<system_instructions>` (role and main goal), `<dostupne_nastroje>` (exact tools and arguments), `<pravidla_a_omezeni>` (ReAct format, four-step limit, loop prevention), and `<format_vystupu>` (structural template for thought/action).

The peer simulation has one student as agent and the other as environment supplying observations. The scenario is `AuthService` not responding and first log result `TIMEOUT`; record at least two ReAct steps. A repeated `TIMEOUT` should trigger a different action rather than another identical log search.

### Task 1.2 — Three-agent handoff protocol

Required workflow:

```text
Architect
  → XML interface specification
  → Senior Developer
  → Python code
  → Security Auditor
       ├─ APPROVED
       └─ REJECTED → return code to Developer
```

The Security Auditor prompt sections are `<system_instructions>` (auditor role), `<vstupni_schema>` (expected Developer handoff structure), and `<pravidla_rozhodovani>` (APPROVED versus REJECTED conditions). The rejection edge creates a feedback loop rather than a one-way pipeline.

### Task 1.3 — Analytical questions

The worksheet asks for **Context Pollution** and **Attention Dispersion** but does not define them. Working definitions are:

- **Context pollution:** irrelevant, stale, duplicated, or conflicting information from previous exchanges contaminates the current context and degrades reasoning or reliability.
- **Attention dispersion:** limited model attention/compute is spread across excessive context, unrelated tasks, or agent outputs, diluting the relevant signal.

Passing only structured JSON/XML rather than full conversation history is advantageous because it reduces irrelevant tokens and context pollution, limits attention dispersion, supplies a consistent machine-checkable schema, preserves only task-relevant state, and generally reduces latency and cost.

For autoregressive `<thought>` tokens, `P(w_t∣ w_(<t))` means each generated token becomes part of the prefix for all subsequent tokens and requires another autoregressive computation step. It can supply additional test-time computation for reasoning, but also increases latency, token cost, and context pressure. Thus `<thought>` can allocate more computation to difficult problem-solving, while excessive reasoning tokens can reduce room for task-relevant information and contribute to attention dispersion.

The submission checklist is the ReAct prompt and simulated log, Security Auditor prompt, and both analytical answers. Reflection asks for the easiest task/concept and the hardest code implementation or statistical concept.

## Additional MAS source details

- FIPA means **Foundation for Intelligent Physical Agents**.
- In the cold-chain example, the retailer is **Albert/Tesco**.

### Additional blackboard detail

- Blackboard advantages include **analysis and repeated data reuse**.
