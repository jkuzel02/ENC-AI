# 17 — AI news and industry context in the source slides

> **Source caution:** this note records claims printed in the lecture slides. They are time-sensitive, were not independently verified while preparing these notes, and should not be treated as current product documentation or exam facts. Sources are the news/market slides in Lectures 2, 3, 6, 7, and 8.

## Lecture 2: consumer AI market and providers

The slides report OpenAI/ChatGPT web traffic as 2× Gemini and 6× Claude, mobile MAU as 2.5× Gemini and 14× Claude, and approximately 3× more paying US users than Claude or Gemini. Growth drivers named are GPT-5.6 models Sol, Terra, Luna, and ChatGPT Work.

Anthropic/Claude is described as rising rapidly from September 2023 to a clear third place and surpassing Gemini in US paying users despite automatic Google migrations. Top-tier paying shares are reported as 7.3% at USD 100/month for Anthropic, 1.3% for Google, and 1.1% for OpenAI. Drivers named are Cowork, Claude Design, Fable 5, and media attention. Only 8% overlap between paying ChatGPT and Claude subscribers is reported, along with 127 new features/models in six months. Anthropic emphasizes prosumers, developers, and science; Google emphasizes multimodal/creative products; OpenAI spans B2C and enterprise.

The provider/product table gives:

| Provider | Focus/examples | Monetization noted |
|---|---|---|
| Anthropic | Prosumer/technical deep work; Code Review, Claude Science, Claude Design, Cowork | Subscription without ads; high ARPU. |
| Google | Creative/multimodal; Lyria 3 Pro audio/music, Gemini Omni | Ads plus subscription; automatic user migration. |
| OpenAI | Broad horizontal B2C/enterprise; ChatGPT Work, Sites, Dots, Health, Personal Finance, Job Search, Images 2.0 | Multiple tiers; broad reach plus advertising. |

## Lecture 3: Gemini and Google presentation news

The slides announce **Gemini 4 Argon** and a “Textbook biology, brought to life right in your browser” item; no further extracted detail is available for those two title slides.

The Google Workspace slide says five new agentic capabilities were added to reduce switching between applications. Gemini acts as a task **orchestrator** across Gmail, Drive, Docs, Sheets, Slides, and Chat, creating suggestions for documents, tables, or presentations from selected sources. The five workflows are:

1. Gemini finds the current project state and prepares a multi-slide presentation for management.
2. From a Drive folder and selected data sources, it creates a clear table for costs or specifications.
3. Based on a document, it prepares an email draft that can be reviewed and sent without leaving Docs.
4. Gmail can turn a complex email thread into a structured brief in Google Docs.
5. Gemini converts text in Docs into an editable slide package, optionally applying a company template or brand guidelines.

The slide cites Google Workspace, “Boost productivity with 5 new agentic AI capabilities,” cited 2026-10-15. These are introductory news slides, not the technical agent/environment lesson.

## Lecture 6: Mistral Vibe and Anthropic IPO news

**Mistral Vibe** is described as a combined AI assistant and coding agent covering conversation, research, documents, business automation, and agentic programming. The slide lists Work/Code/Automation capabilities, web/mobile/CLI/IDE/Slack/desktop interfaces, MCP and connectors, and Free/Pro/Education/Team/Enterprise pricing. It emphasizes European data residency, self-hosting, and enterprise automation.

The **Anthropic IPO** slide claims a USD 81.3B Nasdaq debut under `ANT`, a USD 83 share price, approximately USD 1.5T fully diluted valuation, and USD 107.3B total transaction capital including a USD 26B private placement. It names Google, Microsoft, Nvidia, and AMD as backers and cautions that later market prices can differ from the IPO price. These are claims within the slide text.

## Lecture 7: Claude Explore and Google Agentický Workspace

**Claude Explore** is described as beta from 9.12.2026: a gallery of reusable dashboards, calculators, documents, and mini-apps; private Team/Enterprise galleries and public curated gallery; one-click remixing into private copies; sandboxed shared apps without private account-data access; intended to prevent duplicate team work; public gallery unavailable in the EU/UK at launch.

**Google Agentický Workspace**, described as 9.12.2026 / Gemini 4 Neon, has Gemini agents performing multistep tasks across Gmail, Docs, Sheets, Slides, Drive, and Chat; personal and team “minis” with different accounts/access; a confirmation gateway for external actions such as email and calendar invitations; a sandbox/gateway for code, browsing, and external tools; an admin console for policies, usage, and costs; MCP-based integrations; and staged rollout.

Governance limitations printed in the slides are extensive: no CSE, Access Transparency/Management/Approvals support for these agents and agents cannot read/create CSE files; Context-Aware Access is not enforced on background agent actions; Workspace DLP does not scan prompts, memory, outputs, or third-party data; prompts/tasks are stored separately and history disabling, Data Export, Takeout, and Vault do not cover agents; domain transfer permanently deletes agents, settings, connectors, plans, memory, and history; HIPAA/BAA, ISO/SOC, FedRAMP, CJIS, ITAR, FINRA, SEC, PCI-DSS, Assured Controls, and Data Regions are described as unsupported; coworker agents may collide with user accounts and cannot receive a separate domain; personal/coworker agents can only be enabled organization-wide and deleted agents cannot be restored. The practical recommendation is that regulated organizations verify compliance before broad deployment.

## Lecture 8: Gemini Tasks, graphics, OpenAI Dots, Vatican, Uber

**Gemini Tasks** supports one-off or daily/weekly/monthly scheduled prompts, summaries, inbox/calendar overviews, and repeated research; manageable tasks and notifications; described for supported Google AI Pro/Ultra and Workspace plans on web/mobile.

**Gemini Nano Banana 3** is described as layered output with `Base`, `SVG & Text`, and `Alpha`; editable SVG text; claimed style consistency with a supplied brand manual.

**OpenAI Dots** provides contextual overviews, prompts, and quick actions embedded in workflows; modular interactions and user controls; described for staged EU/EEA/UK expansion with GDPR, privacy, and regional data-storage provisions.

The **Vatican AI commission** item says Cardinal Michael Czerny S.J. from Brno is described as leader; the commission has seven institutions; goals include technical oversight, information sharing, policy coordination, dialogue, and AI-use rules. The slide emphasizes interdisciplinary technical, ethical, legal, and social governance, references *Antiqua et Nova* from January 2025, and connects the topic to human dignity, justice, and work.

**Uber Vibe**, dated 10.12.2026 in the slide, is described as an MCP-based architecture combining router, tests, and access, with reported `30,000+` AI apps, `25,000+` users, `15,000` migrations in one day, and `100` hours/month saved. The pipeline is `Spec → Build → Check → Browser → Publish → Share`; it uses live `spec.md` and E2E tests, one-off migration code, identity passthrough instead of stored passwords, and human confirmation for deletion/transfer. Agents' “skills” reference 66 tools with context.

**UberBench**, dated 16.12.2026, reports AI share of pull requests above 70% and 15× growth over eight months. It uses 1,075 real tasks: go-code 363, Java 416, uber-one 296; 19 models from five vendors; and reduced benchmark time from three days to under two hours. The pipeline is real PR → clean task → own sandbox → hidden tests that must initially fail → leak prevention → scored tests/quality. Lessons printed are that public small-repo benchmarks do not represent large monorepos, no single model wins every task, and token price alone is misleading because total token consumption matters. Reported average engineering sessions are roughly 35 steps, 0.7–9 million tokens, and 2.5–23 minutes. The practical implication is to evaluate naming, scope control, clean code, and error handling, and choose models using measured task-level data.

## Additional slide details (time-sensitive and unverified)

### Lecture 2

- OpenAI/ChatGPT is described as having the broadest demographic reach, with a balanced gender/income ratio and dominance across most US states. The provider table also reports OpenAI advertising revenue at a **USD 1 billion run rate**.

### Lecture 6 — Mistral Vibe

- **Free:** `USD 0`; **Pro:** `USD 14.99/month` with 15 GB and `USD 25.50` API credits; **Education:** `USD 5.99/month` for verified students with `USD 15` monthly API credits; **Team:** `USD 24.99/user/month` with 30 GB/user, domain verification, and data/connector export; **Enterprise:** custom models/agents, SAML SSO, audit logs, white-labeling, and on-premises deployment.
- Work/Code/Automation include internal-document research and reports, whole-repo coding/tests/refactoring/migrations with automatic PR opening, and repeated-task automation with MCP and 100+ connectors.
- Stated limitations are rapid Free-tier exhaustion, verifying code in one's own repository, and managing agent permissions.

### Lecture 6 — Anthropic IPO

- The slide reports 980M shares sold (956.4M company + 23.6M insiders), trading debut on 19 Nov 2026 after pricing on 18 Nov, offering close on 20 Nov, and a price above the `USD 70–78` target band.
- It reports an `USD 81B` annualized run rate as of 31 Oct, H1 2026 revenue of `USD 16.3B`, and operating income of `USD 1.6B`; printed sources are Reuters, Anthropic Investor Relations, CNBC, and Yahoo Finance.

### Lecture 7 — Claude Explore

- Categories: Productivity, Learning & study, Personal finance, Data visualization, Creative writing, and Games. The public gallery is usable without login; administrators can highlight useful artifacts for newcomers; the remix example is **“add approval step”**.

### Lecture 7 — Google Agentický Workspace

- Personal minis act under the user's identity with access only to permitted files. Team minis use their own verified Workspace account (`name@agents.yourcompany.com`) and start with zero access to Drive, calendar, and cloud PC.
- Co-presence includes Chat/Docs mentions and comments, cursor movement, and edit suggestions with version history. Unconsented data is not human-reviewed or used to train the basic Gemini models.
- The admin console is `gemini.admin.google.com`; MCP integrations include Jira, M365, Salesforce, ServiceNow, and Slack.
- Rollout specifics include Business Standard/Plus Starter web/mobile only, Enterprise/regulated residency in early 2027, later Enterprise Starter/Education/personal Google One waves, and team minis preceding personal and multi-user collaboration.
- Workspace Intelligence is off for Gmail, Drive, Calendar, and Chat agents; only basic service on/off controls apply.

### Lecture 8

- **Gemini Tasks:** tasks can be created directly in chat or from the Scheduled actions menu; users can view, pause, edit, and delete active tasks and receive notifications when results are ready.
- **OpenAI Dots:** users can customize triggers, pause active Dots, and transparently manage workspace permissions. Rollout covers supported ChatGPT Plus, Team, and Enterprise plans on web and desktop/mobile applications.
- **Vatican AI commission:** the seven source-named institutions are Dikasteria pro podporu integrálního lidského rozvoje; Dikasteria pro nauku víry; Dikasteria pro kulturu a vzdělání; Dikasteria pro komunikaci; Papežské akademie pro život; Papežské akademie věd; and Papežské akademie společenských věd. The slide also connects the item to Pope Leo XIV's emphasis on human dignity, justice, and work.
- **Uber Vibe:** 7,500+ apps per week, approximately 50% of users outside Engineering, agents writing 30,000+ lines of one-off migration code, 25M lines (100 GB) migrated in two weeks with up to 6× speedup, and human confirmation for deletion/transfer within 30 minutes.
- **UberBench:** the 1,075 tasks were derived from approximately 50,000 sessions. On go-code, 11 models shared first place and price per task differed by more than 5×; a model with 2× the token price was cheaper because it read approximately 2× fewer tokens. The slide says models change every few weeks.

### Final lecture 6–8 details

- Mistral Vibe was formerly named **Le Chat**; the slide compares it with **Cursor / GitHub Copilot Workspace**.
- The Anthropic IPO item also mentions the **SpaceX USD 75B record** and compute-capex/adoption risks.
- Governance qualification: ordinary DLP for **Drive, Chat, and Gmail still applies**; the restrictions are through **Gemini DLP rules**.
- Uber Vibe includes zero collisions/outages and a **180-day inventory forecast**.
- UberBench includes `S≈P×Q`, **“goal, not method”**, and the engineer role of designing measurement.
