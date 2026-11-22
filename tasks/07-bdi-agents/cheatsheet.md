# Seminar 07 — BDI Agents (AgentSpeak & Jason) Cheat Sheet

## Wrap-Up Questions

### 1. Environment Actions vs. Internal Actions
* **Environment actions** have **no prefix** — e.g. `pick(garb)`, `drop(garb)`, `move_towards(X,Y)`. They are sent to `Environment.executeAction(String ag, Structure action)` in Java.
* **Internal actions** start with a **dot (`.`)** — e.g. `.print("Hello")`, `.my_name(Me)`, `.drop_desire(check(slots))`, `.desire(...)`. They execute inside the agent itself without touching the environment.

### 2. Plan Context & Unsatisfied Conditions
* A plan has 3 parts: `trigger : context <- body.`
* The **context** (after `:`) is a logical precondition evaluated against the agent's **belief base** (using Prolog-like unification, `&` for AND, `not` for negation-as-failure, `~` for strong negation).
* If the context is **not satisfied** when the trigger fires, Jason **skips that plan** and checks the next plan matching the same trigger. If no applicable plan exists, the goal **fails** (generating a plan-failure event `-!goal`).

### 3. Test-Goal Plan (`?`) vs. Checking a Belief in Context
* **Context belief check** is a **passive lookup** — it only checks whether the agent *already* holds that belief right now.
* **Test goal (`?goal`)** first queries the belief base; if the belief is missing, it can **trigger a test-goal plan (`+?goal`)** that actively executes actions to acquire the information (e.g., walking to a location to inspect it).

---

## Quick Syntax & Architecture Reference

| Concept | Syntax / Method | Example |
|---|---|---|
| Belief / Rule | `head :- body1 & body2.` | `at(P) :- pos(P,X,Y) & .my_name(Me) & pos(Me,X,Y).` |
| Belief annotation | `belief[source(...)]` | `likes(peter, music)[source(martin)]` |
| Add / Remove / Update belief | `+b`, `-b`, `-+b` | `-+pos(last,X,Y);` |
| Achievement goal (sub-plan) | `!goal` (new intention: `!!goal`) | `!carry_to(R);` / `!!check(slots).` |
| Test goal | `?goal` | `?pos(Me,X,Y);` |
| Environment lifecycle (Java) | `init`, `executeAction`, `updatePercepts` | `MarsEnv extends Environment` |
| MAS config | `.mas2j` | `agents: r1; r2; r3; r4 r1.asl;` |

## Gradle Quick Commands (for Jason Projects)
* `gradle wrapper` — generate `./gradlew` once per project
* `./gradlew run` — compile Java + launch `jason.infra.local.RunLocalMAS`
* `./gradlew build` / `./gradlew clean` — build JAR / clean `build/`
* Commit `build.gradle.kts`, `settings.gradle.kts`, `gradlew*`, `gradle/wrapper/gradle-wrapper.jar`; ignore `.gradle/` and `build/`.
