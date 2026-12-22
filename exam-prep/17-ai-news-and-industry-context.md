# 17 — AI news and industry context

> **Caution:** this note collects time-sensitive, unverified news and market claims from Lectures 2, 3, 6, 7, and 8. Do not treat them as current product documentation or verified facts. Explanations marked **(outside `class/`)** are plain-English background added to explain finance and business jargon.

## Chronological list of news by lecture

### 1. Consumer AI market & providers (Lecture 2)

- **OpenAI / ChatGPT:** largest reach — web traffic 2× Gemini and 6× Claude; mobile MAU 2.5× Gemini and 14× Claude; ~3× more paying US users than Claude or Gemini. Broadest demographic reach (balanced gender/income, dominant in most US states). Growth drivers: GPT-5.6 models (Sol, Terra, Luna), ChatGPT Work, Sites, Dots, Health, Personal Finance, Job Search, Images 2.0. Monetization: multiple tiers + ads (reported **USD 1B ad revenue run rate**).
- **Anthropic / Claude:** rapid rise since Sept 2023 to #3 overall and ahead of Gemini in paying US users (despite Google's automatic migrations). Top-tier share paying USD 100/mo: **7.3%** (vs Google 1.3%, OpenAI 1.1%). Only **8% overlap** between paying ChatGPT and Claude subscribers. 127 new features/models in six months. Focus: prosumers, developers, science (Code Review, Claude Science, Claude Design, Cowork, Fable 5). Monetization: **subscriptions only, no ads; high ARPU**.
- **Google / Gemini:** focus on creative and multimodal products (Lyria 3 Pro audio/music, Gemini Omni). Monetization: ads + subscription + automatic migration of existing Google users.

> **Plain-English explanation (outside `class/`):**
> - **MAU (Monthly Active Users):** how many unique people open the app at least once a month.
> - **ARPU (Average Revenue Per User):** average money a company makes per paying user. Anthropic has fewer users than OpenAI, so it focuses on power users (developers, researchers) who gladly pay $100/month — that's why its ARPU is high.
> - **B2C vs Enterprise vs Prosumer:** B2C = normal everyday consumers; Enterprise = big companies buying licenses for employees; Prosumer = "professional consumer" (individual power users like developers or freelancers).
> - **Run rate (e.g., USD 1B ad run rate):** taking a recent month's (or quarter's) revenue and multiplying it to estimate a full year. It is a *projection*, not money already in the bank.
> - **What the 8% overlap means for you:** people who pay for ChatGPT usually *don't* also pay for Claude — users tend to pick one main AI subscription.

---

### 2. Gemini 4 Argon & Google Workspace agentic features (Lecture 3)

- **Gemini 4 Argon** and **“Textbook biology, brought to life right in your browser”:** announced as title items; no further detail was provided in the material.
- **Google Workspace — 5 agentic capabilities** (cited 2026-10-15): Gemini acts as a task **orchestrator** across Gmail, Drive, Docs, Sheets, Slides, and Chat to cut app-switching:
  1. Finds current project state and builds a multi-slide presentation for management.
  2. Turns a Drive folder and selected data into a structured table (costs/specs).
  3. Drafts an email directly from a Doc so you can review and send without leaving Docs.
  4. Turns a long Gmail thread into a structured brief inside Google Docs.
  5. Converts text in Docs into an editable presentation deck, optionally using a company template/brand guidelines.

> **Plain-English explanation (outside `class/`):**
> - **Orchestrator:** instead of just answering questions in a chat box, Gemini sits in the middle and coordinates actions *across* apps (Gmail ↔ Docs ↔ Slides) so you don't copy-paste everything manually.

---

### 3. Mistral Vibe (Lecture 6)

- **What it is:** a combined AI assistant and coding agent (formerly named **Le Chat**; compared to Cursor / GitHub Copilot Workspace). Covers Work (internal-doc research/reports), Code (whole-repo coding, tests, refactoring, migrations, auto-opening PRs), and Automation (repeated tasks via MCP and 100+ connectors).
- **Interfaces:** web, mobile, CLI, IDE, Slack, desktop.
- **Pricing:** Free (`USD 0`), Pro (`USD 14.99/mo`, 15 GB, USD 25.50 API credits), Education (`USD 5.99/mo` verified students, USD 15 API credits), Team (`USD 24.99/user/mo`, 30 GB/user, domain verification, export), Enterprise (custom models/agents, SAML SSO = Security Assertion Markup Language single sign-on, audit logs, white-labeling, on-prem).
- **Key angle:** European data residency, self-hosting, enterprise automation.
- **Limitations:** Free tier runs out quickly, you still must verify generated code in your own repo, and you need to manage agent permissions.

> **Plain-English explanation (outside `class/`):**
> - **European data residency / self-hosting / on-prem:** EU companies (banks, governments, hospitals) often legally *cannot* send customer data to US servers. Hosting the AI inside Europe — or on the company's own servers ("on-premises") — is Mistral's big selling point.
> - **MCP (Model Context Protocol):** a standard "USB plug" that lets an AI safely connect to external tools (Slack, Jira, databases, Google Drive) without building custom glue code every time.
> - **PR (Pull Request):** a proposed code change submitted to a repository for review before merging.

---

### 4. Anthropic IPO (Lecture 6)

- **Headline numbers reported:** Nasdaq debut under ticker **`ANT`** on 19 Nov 2026 (priced 18 Nov, closed 20 Nov); **`USD 81.3B`** IPO size (topping SpaceX's reported `USD 75B` record); **`USD 83`** share price (above the `USD 70–78` target band); **~`USD 1.5T`** fully diluted valuation; **`USD 107.3B`** total transaction capital (including a **`USD 26B` private placement**).
- **Shares sold:** 980M shares (956.4M new from the company + 23.6M from insiders).
- **Named backers:** Google, Microsoft, Nvidia, AMD.
- **Financial snapshot reported:** **`USD 81B` annualized run rate** (as of 31 Oct), H1 2026 revenue **`USD 16.3B`**, operating income **`USD 1.6B`**.
- **Risks mentioned:** compute capex (huge spending on chips/data centers), adoption pace, and the fact that later market prices can differ from the IPO price.
- Cited sources in the material: Reuters, Anthropic Investor Relations, CNBC, Yahoo Finance.

> **Plain-English explanation (outside `class/`):**
> - **What is an IPO (Initial Public Offering)?** Before an IPO, a company is *private* — only founders, employees, and rich investors/big tech firms (like Google or Microsoft) can own pieces of it. An IPO means the company **lists on a stock exchange** (here **Nasdaq**, ticker **`ANT`**) so *anyone* in the public can buy or sell small ownership slices (**shares**).
> - **Why did Anthropic do it?** Two main reasons:
>   1. **Raise huge cash** (`USD 81.3B` + `USD 26B` private placement) to buy massive amounts of GPUs, data centers, and electricity (**compute capex**) needed to train and run bigger models.
>   2. **Let early investors and employees cash out** (the 23.6M insider shares sold) — otherwise their stock is stuck and unspendable.
> - **What do the numbers mean in simple terms?**
>   - **`USD 83` share price (above `USD 70–78` target):** demand was so high that buyers paid *more* than Anthropic initially expected to ask.
>   - **`~USD 1.5T` fully diluted valuation:** what the *entire company* is worth on paper if you count every share that exists *plus* employee stock options not yet exercised.
>   - **Private placement (`USD 26B`):** big institutional investors bought a giant chunk of shares directly in a separate deal alongside the public listing.
>   - **H1 2026 revenue `USD 16.3B` vs operating income `USD 1.6B`:** in the first half of 2026, customers paid Anthropic `$16.3B` total; after paying normal operating costs (servers, salaries, etc.), `$1.6B` was left as operating profit. That's unusual for an AI lab — many lose money — and it explains why investors hyped it.
>   - **Risk ("price can differ after IPO"):** IPO hype often pushes day-one prices sky-high. If AI spending (**compute capex**) grows faster than customer demand (**adoption**), the stock price can drop sharply later.
> - **What happens to *you* as a regular Claude user?**
>   - **Short term:** almost nothing changes day-to-day — Claude still works the same, and your subscription doesn't turn into stock.
>   - **Medium/long term:** as a public company, Anthropic now answers to **Wall Street shareholders** every quarter (public financial reports every 3 months). That creates pressure to **keep growing revenue and profit** — which could mean pricier tiers, usage caps, enterprise focus, or eventually new ways to monetize (though it still positions itself as subscription-only with no ads). On the flip side, having `$100B+` in fresh cash makes it much less likely to run out of money and helps fund faster models/data centers.

---

### 5. Claude Explore (Lecture 7)

- **What it is:** beta from 9.12.2026 — a gallery of reusable dashboards, calculators, documents, and mini-apps.
- **Structure:** private Team/Enterprise galleries (admins can highlight items for newcomers) + public curated gallery (usable without login, **unavailable in EU/UK at launch**).
- **Key features:** one-click remixing into a private copy (example: *“add approval step”*), sandboxed shared apps with no access to your private account data. Categories: Productivity, Learning & study, Personal finance, Data visualization, Creative writing, Games. Goal: stop teams from rebuilding the same tool twice.

> **Plain-English explanation (outside `class/`):**
> - Think of it like a **mini "App Store" / template gallery** for interactive widgets made by Claude. **"Sandboxed"** means an app someone shared with you runs in a sealed box — it cannot read your private chats, emails, or files.

---

### 6. Google Agentický Workspace (Lecture 7)

- **What it is:** dated 9.12.2026 / Gemini 4 Neon — Gemini agents doing multi-step tasks across Gmail, Docs, Sheets, Slides, Drive, and Chat.
- **Two types of "minis" (agents):**
  - **Personal minis:** act under *your* identity with access only to files you can see.
  - **Team minis:** have their own Workspace account (`name@agents.yourcompany.com`) and start with *zero* access to Drive, calendar, or cloud PC.
- **Controls & co-presence:** confirmation gateway for external actions (sending emails, calendar invites); sandbox/gateway for code/browsing/tools; admin console (`gemini.admin.google.com`) for policies, usage, and cost; MCP integrations (Jira, M365, Salesforce, ServiceNow, Slack); Chat/Docs mentions, comments, cursor movement, edit suggestions with version history. Unconsented data is not human-reviewed or used to train base Gemini models.
- **Rollout:** staged — Business Standard/Plus Starter (web/mobile only), Enterprise/regulated residency early 2027, later Enterprise Starter/Education/personal Google One.
- **Major governance/compliance limits:** no CSE (agents cannot read/create CSE files), no Access Transparency/Management/Approvals; Context-Aware Access not enforced on background agent actions; **Gemini DLP** does not scan agent prompts/memory/outputs/third-party data (ordinary DLP for Drive/Chat/Gmail still applies); prompts/tasks stored separately and excluded from history-off, Data Export, Takeout, and Vault; deleting an agent is permanent and domain transfer wipes everything; no HIPAA/BAA, ISO/SOC, FedRAMP, CJIS, ITAR, FINRA, SEC, PCI-DSS, Assured Controls, or Data Regions; coworker agents can collide with user accounts; enabled org-wide only; Workspace Intelligence off for these agents.

> **Plain-English explanation (outside `class/`):**
> - **All those scary acronyms (CSE, DLP, HIPAA, SOC, FedRAMP, PCI-DSS, etc.):** these are **security and privacy compliance rules** required by banks, hospitals, and governments.
>   - **DLP (Data Loss Prevention):** automatic scanners that stop people from accidentally leaking secrets (like credit card numbers).
>   - **CSE (Client-Side Encryption):** files locked with keys only the customer holds, so even Google can't read them.
> - **Bottom line:** cool feature for normal companies, **not ready yet** for heavily regulated industries (healthcare, banking, defense) — admins must check compliance before turning it on.

---

### 7. Gemini Tasks & Nano Banana 3 (Lecture 8)

- **Gemini Tasks:** one-off or scheduled (daily/weekly/monthly) prompts, summaries, inbox/calendar overviews, and repeated research. Created in chat or Scheduled actions menu; can view, pause, edit, delete, and get notifications. For Google AI Pro/Ultra and Workspace plans (web/mobile).
- **Gemini Nano Banana 3:** image/graphic output split into editable layers (`Base`, `SVG & Text`, `Alpha`), with editable SVG text and style consistency matching a supplied brand manual.

> **Plain-English explanation (outside `class/`):**
> - **Gemini Tasks** = setting an AI "alarm clock" that automatically runs a prompt every morning/week and notifies you when it's done.
> - **Layered output (`Base`, `SVG & Text`, `Alpha`):** instead of one flat PNG where typos can't be fixed, the AI separates background, editable text/vector graphics (SVG), and transparency (Alpha) — much more useful for designers.

---

### 8. OpenAI Dots (Lecture 8)

- **What it is:** contextual overviews, prompts, and quick actions embedded directly in workflows; modular interactions with customizable triggers, pause controls, and transparent workspace permissions.
- **Rollout:** ChatGPT Plus, Team, and Enterprise plans (web, desktop, mobile); staged EU/EEA (European Economic Area)/UK expansion with GDPR (General Data Protection Regulation), privacy, and regional data-storage provisions.

> **Plain-English explanation (outside `class/`):**
> - **GDPR / regional data storage:** European privacy law requiring companies to handle personal data carefully and often store it in EU servers — which is why OpenAI rolled this out to Europe in stages.

---

### 9. Vatican AI Commission (Lecture 8)

- **Who:** led by Cardinal Michael Czerny S.J. (from Brno); involves seven Vatican institutions (Dicasteries for Integral Human Development, Doctrine of the Faith, Culture & Education, Communication; Pontifical Academies for Life, Sciences, Social Sciences).
- **Goals:** technical oversight, info sharing, policy coordination, dialogue, and AI-use rules — combining technical, ethical, legal, and social governance. References *Antiqua et Nova* (Jan 2025) and Pope Leo XIV's focus on human dignity, justice, and work.

---

### 10. Uber Vibe (Lecture 8)

- **What it is** (dated 10.12.2026): internal MCP-based app-building platform combining router, tests, and access. Agents' "skills" reference 66 tools with context.
- **Pipeline:** `Spec → Build → Check → Browser → Publish → Share` using live `spec.md`, E2E tests, identity passthrough (no stored passwords), and human confirmation within 30 min for deletion/transfer.
- **Reported impact:** `30,000+` AI apps (`7,500+/week`), `25,000+` users (~50% outside Engineering), `15,000` migrations in one day (`30,000+` lines of one-off migration code, 25M lines / 100 GB migrated in 2 weeks, up to 6× speedup), `100` hours/month saved, zero collisions/outages, and a 180-day inventory forecast.

> **Plain-English explanation (outside `class/`):**
> - **Identity passthrough:** the AI uses *your* existing permissions instead of storing a master password.
> - **E2E (End-to-End) tests:** automated checks that click through the app like a real user to make sure it actually works before publishing.
> - **Why it matters:** half the builders aren't even software engineers — internal AI tools let non-devs build safe, tested mini-apps.

---

### 11. UberBench (Lecture 8)

- **What it is** (dated 16.12.2026): internal coding benchmark built from **1,075 real tasks** (derived from ~50,000 sessions): go-code (363), Java (416), uber-one (296). Tested **19 models from 5 vendors**. AI share of PRs reported **above 70%** (15× growth in 8 months). Benchmark runtime cut from 3 days to under 2 hours.
- **Pipeline:** real PR → clean task → own sandbox → hidden tests (must initially fail) → leak prevention → scored tests/quality.
- **Key findings:**
  - Public small-repo benchmarks do **not** reflect huge real-world monorepos.
  - No single model wins every task — on go-code, 11 models tied for 1st, yet **cost per task varied >5×** (a model with 2× higher token price ended up *cheaper* because it read ~2× fewer tokens!).
  - Average engineering session: ~35 steps, 0.7–9M tokens, 2.5–23 min.
  - Takeaway: `S ≈ P × Q`, **“goal, not method”**, evaluate naming/scope/clean code/error handling, and pick models using real task-level measurements (since models change every few weeks).

> **Plain-English explanation (outside `class/`):**
> - **Monorepo:** one giant code repository containing millions of lines of code across many services — way harder for AI to navigate than tiny textbook puzzles.
> - **Hidden tests that must initially fail:** proves the AI actually *fixed* the bug instead of passing by luck or cheating by seeing the test answer beforehand ("leak prevention").
> - **Token price trap:** paying `$2` per million tokens can be *cheaper* than paying `$1` per million tokens if the smarter model solves the task using half as many tokens.

---

## Sources

- `class/2026_Lekce_02_Pokrocile_techniky.pdf`
- `class/Lekce_03-Uvod_do_agentu_a_Vlastnosti_prostredi.pdf`
- `class/2026_Lekce_06_CZ_Neinformovane_metody_-_BDI_.pdf`
- `class/2026_Lekce_07_CZ_Stochasticke_prostredi.pdf`
- `class/2026_Lekce_08_CZ_MAS.pdf`
