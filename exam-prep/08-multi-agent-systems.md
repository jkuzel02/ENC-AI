# 08 — Multi-agent systems (MAS)

## 1. MAS foundations

A **multi-agent system (MAS)** is a system of **multiple autonomous agents** operating in the **same environment**:
- **Always contains:** agents + environment *(typically also interactions + communication)*.
- **Each agent** is autonomous: it has its own info, its own utility (score), and can follow its **own strategy** (they do *not* need the same strategy).
- **Final outcome** depends on the actions of **all** agents.
- **Nature:** anything with no preferences or strategic behavior (e.g., weather, random events).

Why agents interact: shared or competing goals, sharing resources, or sharing services/capabilities. *(BDI/AgentSpeak agents are covered in [06-bdi-prs-and-jason.md](06-bdi-prs-and-jason.md).)*

## 2. Types and interaction scenarios

Four main types of multi-agent systems:
- **Cooperative:** shared goal and often shared utility; share info and resources.
- **Competitive:** opposing goals; compete for limited resources.
- **Hierarchical:** structured levels; higher-level agents direct lower-level ones.
- **Heterogeneous:** different agent types, skills, goals, or environment parts.

Three score labels for comparing interaction scenarios *(illustrative models, not universal laws)*:
- **`u_S`** = utility **solo** (acting alone).
- **`u_C`** = utility when **cooperating**.
- **`u_M`** = utility with **non-cooperating** agents.

| Scenario | Plain meaning | Inequality |
|---|---|---|
| **Cooperation** | Share common goals | `u_C > u_S` |
| **Coordination** | Different goals, agree not to clash | `u_S ≥ u_C > u_M` |
| **Conflict** | Different goals, clashing actions | `u_S > u_M` |
| **Competitive cooperation** | Cooperate on one goal, compete on others | `u_C ≥ u_M > u_S` |
| **Coexistence** | Separate, no interaction | `u_M ≈ u_S` (ideal `u_C = u_S`) |
| **Alliance** | Team up inside, clash outside | `u_C > u_S` inside; `u_C > u_M` vs outside |
| **Asymmetric** | Dominant affects subordinate, not vice versa | Dom: `u_S ≈ u_C`; Sub: `u_S ≥ u_M` |

## 3. Direct and indirect interaction

Agents communicate through **3 main channels**:
- **Direct interaction (A → B):** fast, simple, immediate response — *catch:* must know addresses; gets congested with many agents.
- **Indirect via environment:** agents read/write a shared space instead of messaging each other directly:
  - **Blackboard:** shared state/board where agents post tasks & findings (pros: no need to know recipient, dynamic, keeps history, data reuse; cons: congestion, must check regularly). Modern parts: **Blackboard** (JSON/DB/Redis), **Knowledge sources** (specialized agents), **Control layer** (supervisor loop). *Example:* Thoughtworks IROps — 10 engineers' agents sharing a Git monorepo via `commit-and-rebase`.
  - **Service directory:** phonebook of agent capabilities/services (pros: precise routing, scales; con: stale info causes errors). *Example:* cold-chain delivery (berries Spain → Brno for Albert/Tesco; Cargo Guardian, Orchestration, Service Directory, 3PL carriers, cold storage, customs).
- **Indirect via intermediary:** a middleman agent routes requests (passive = just forwards; active = moderates/decides). Scales well for dynamic systems — *catch:* single point of failure + extra overhead.
  - **Mediator:** helps agents **negotiate/resolve conflicts** (without taking full control).
  - **Broker:** matches **demand with supply** (like matching a shipment to a carrier).
  - **Facilitator:** provides **communication/cooperation infrastructure** and allocates tasks.

![MAS interaction channels](img/mas-interaction-channels.svg)

## 4. Social model and communication protocols

The **social model** borrows human social rules so agents cooperate smoothly with fewer conflicts:
- **Roles & hierarchy:** leader, follower, mediator.
- **Rules & norms:** agreed behavior (fixed or adaptive).
- **Social motivation:** share knowledge, cooperate, or compete.
- **Trust & reputation:** inferred from past interactions (affects who you talk to and believe).
- **Social network:** nodes = agents, edges = interactions.

**Communication protocols** define the rules and order of messages:
- **Contract Net Protocol (CNP):** initiator sends **CFP** (Call for Proposal) → workers reply with proposals or refusals → initiator picks the best and assigns the task. *(Flexible, decentralized.)*
- **Auctions:** allocate scarce resources — **English** (price goes **up**), **Dutch** (price goes **down**), **First sealed-bid** (one secret bid each).
- **Argumentation:** trade proposals, objections, and defenses until one side accepts *(better decisions, slow/costly)*.
- **Voting:** collective decision via majority or weighted vote *(democratic, can deadlock)*.
- **FIPA ACL protocols:** standardized protocols for interoperability *(FIPA = Foundation for Intelligent Physical Agents; complex to implement)*.

![Contract Net Protocol](img/contract-net-protocol.svg)

## 5. Communication regimes, dialogues, messages, and languages

**Communication regimes** (who receives the message):
- **Broadcasting:** send to **all** agents (e.g., auctions, discovery).
- **Multicasting:** send to a **selected group** (e.g., robot squad).
- **Unicasting:** send to **one specific** agent (one-way).
- **Point-to-point:** one-to-one, **two-way** exchange (negotiation).
- **Flooding:** keep forwarding until it reaches the goal (unknown/changing topology).

**6 dialogue types** (purpose of the conversation):
- **Inquiry:** cooperatively find missing info.
- **Persuasion:** convince another agent of a claim.
- **Negotiation:** reach an agreement when goals differ (e.g., price).
- **Deliberation:** decide the best action for a **shared** goal.
- **Explanation:** explain *why* an agent made a decision.
- **Settlement:** resolve a conflict over a limited resource.

**Elementary messages:**
- **7 types:** `Query` (ask info), `Inform` (give info), `Request` (ask for action), `Confirm` (confirm done), `Refuse` (reject), `Propose` (suggest option), `Status` (state update).
- **Structure:** `sender`, `receiver`, `performative` (type), `content`, `context`, `priority`.
- **Language layers:** **syntax** (format rules), **semantics** (meaning), **pragmatics** (context/goal/action triggered).

**Agent communication languages:**
- **KQML** (*Knowledge Query and Manipulation Language*): early Lisp-like language (`ask-one`, `tell`, `recommend`); simple/flexible, less standardized.
- **FIPA ACL** (*Foundation for Intelligent Physical Agents — Agent Communication Language*): standardized language derived from KQML; broader interoperability *(platforms: **JADE** industrial/academic, **FIPA-OS** educational/experimental)*.

## 6. Supporting communication technologies

- **JSON-LD** *(JSON for Linked Data)*: adds semantic/ontology links (e.g., `schema.org` via `@context`) to JSON for agent communication and the semantic web *(example: Prague weather observation, 22 °C)*.
- **SOAP** *(Simple Object Access Protocol)*: XML-based structured messaging with **Envelope** (mandatory frame/namespaces), **Header** (optional metadata/auth/routing), and **Body** (main query/response/data). *(Note: the lecture's `password123` header is an illustration, not production security.)*
- **REST** *(Representational State Transfer)*: web-API communication over HTTP (`GET`, `POST`, `PUT`, `DELETE`) returning JSON or XML *(example: `GET /api/weather?city=Prague` → HTTP 200 JSON)*.

## 7. Test-me Questions

1. What are the two components **every** MAS has, and what does **nature** mean in a MAS? Can agents follow different strategies?
2. Name the **4 types** of MAS (cooperative, competitive, hierarchical, heterogeneous) and give one quick example of each.
3. What do `u_S`, `u_C`, and `u_M` mean? How does **cooperation** differ from **coordination** and **conflict**?
4. Compare the **3 interaction channels** (direct, indirect via environment, indirect via intermediary). What is a **blackboard** vs a **service directory**?
5. Tell apart **mediator**, **broker**, and **facilitator**.
6. List 3 parts of the **social model** (e.g., roles, norms, trust/reputation, social network).
7. Walk through the **Contract Net Protocol (CNP)** starting with **CFP**. Compare **English**, **Dutch**, and **first sealed-bid** auctions.
8. Tell apart the **5 communication regimes** (broadcast, multicast, unicast, point-to-point, flooding).
9. Tell apart the **6 dialogue types** (inquiry, persuasion, negotiation, deliberation, explanation, settlement).
10. Spell out **KQML** and **FIPA ACL**, and compare **JSON-LD**, **SOAP** (Envelope/Header/Body), and **REST** (HTTP methods).

---

## Sources

- `class/2026_Lekce_08_CZ_MAS.pdf` (theory only — Seminar 4 lab/worksheet omitted per request).
