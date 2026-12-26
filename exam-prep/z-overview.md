# z — Přehled otázek k ústní zkoušce

> **Co tohle je:** Kompletní **banka procvičovacích otázek** zaměřená na hlavní **koncepty, srovnání a kompromisy** z `class/` (řazená podle poznámek `01`–`10`). Organizační věci ze seminářů, nastavení notebooků a specifická pravidla cvičných her (jako Gold Miners) jsou záměrně vynechány.
>
> *Upozornění:* Vyučující nezveřejnil oficiální seznam zkouškových okruhů. Tento seznam **není** předpovědí přesných otázek — slouží jen k tomu, abys si nanečisto ověřil, jestli dokážeš každý klíčový pojem vysvětlit nahlas vlastními slovy.

---

## 01 — Základy prompt engineeringu
*(Viz [01-prompt-engineering-foundations.md](01-prompt-engineering-foundations.md))*

1. Jaký je rozdíl mezi běžným chatováním s LLM a **prompt engineeringem**?
2. Vyjmenuj **šest hlavních složek** dobře navrženého promptu a vysvětli, k čemu každá slouží.
3. Proč jsou v promptu užitečné explicitní **oddělovače** (např. XML tagy nebo Markdown sekce)?
4. Co je **token** a proč tokeny vždy neodpovídají celým slovům?
5. Vysvětli vlastními slovy, co při zpracování promptu dělá **self-attention**.
6. Jaké tři hlavní **API role zpráv** (`system`, `user`, `assistant`) existují a čím se liší jejich účel a priorita?
7. Porovnej **zero-shot** a **few-shot** prompting. Kdy příklady pomáhají nejvíc?
8. Jak se liší **Chain-of-Thought (CoT)** od **Tree-of-Thought (ToT)**? Kdy se vyplatí vyšší cena ToT?
9. Jaký je rozdíl mezi **dekompozicí promptu** a **řetězením promptů (prompt chaining)**?
10. Co je **halucinace LLM**, proč vzniká a jaké techniky ji snižují?
11. Co určuje **ekonomiku tokenů** (vstupní vs. výstupní tokeny, kontextové okno, latence) a jak pomáhá **prompt caching**?
12. Co se děje s pozorností modelu u velmi dlouhých promptů (tlak na kontext / „lost in the middle“)?

---

## 02 — Pokročilé techniky promptingu a agentní vzory
*(Viz [02-advanced-prompt-engineering-and-agents.md](02-advanced-prompt-engineering-and-agents.md))*

13. Co je **RLHF** a jak může způsobit **mode collapse** (nízkou rozmanitost odpovědí)?
14. Co je **Verbalized Sampling (VS)** a jak se snaží mode collapse omezit?
15. Popiš alespoň tři **pokročilé strategie promptingu** z 2. přednášky a kdy bys každou použil.
16. Co jsou **rolové vzory (role-based patterns)**? Proč konkrétní role/persona mění výstup modelu?
17. Co je **model routing** a proč v **multi-model pipeline** kombinovat menší/levnější modely s většími/silnějšími?
18. Jaký je hlavní rozdíl mezi pevným **řetězcem promptů (prompt chain)** a autonomním **AI agentem**?
19. Vysvětli smyčku **ReAct** (*Thought → Action → Observation*). Proč omezuje čisté hádání?
20. Jaká jsou hlavní **rizika** autonomních LLM agentů (např. nekonečné smyčky, prompt injection, kaskádové chyby) a jak pomáhá **Human-in-the-Loop (HITL)**?
21. Proč týmy udržují **knihovnu promptů** se šablonami, pravidly a verzováním místo ad-hoc promptů?

---

## 03 — Agenti, prostředí, simulace a formulace problému
*(Viz [03-agents-environments-and-simulation.md](03-agents-environments-and-simulation.md))*

22. Jak **senzory** a **aktuátory** propojují agenta s prostředím?
23. Porovnej hlavní **architektury agentů**: **náhodný**, **jednoduchý reflexní**, **reflexní s modelem**, **cílově orientovaný**, **užitkově orientovaný** a **učící se** agent.
24. Který typ agenta zvládne **dočasnou ztrátu dat ze senzorů** (částečnou pozorovatelnost) a proč?
25. Dvě platné trasy vedou do stejného cíle. Jak mezi nimi rozhodne **cílově orientovaný** a jak **užitkově orientovaný** agent?
26. Jaký je rozdíl mezi **rozhodováním** (výběr jedné akce teď) a **plánováním** (návrh posloupnosti akcí dopředu)?
27. Vysvětli **pět klasických vlastností prostředí** (ke každé dej příklad na obě strany):
    - plně vs. částečně pozorovatelné
    - deterministické vs. stochastické
    - epizodické vs. sekvenční
    - statické vs. semidynamické vs. dynamické
    - diskrétní vs. spojité
28. Jak přidání **šachových hodin** změní klasifikaci prostředí šachů?
29. Proč je **poker** částečně pozorovatelný, zatímco **vrhcáby (backgammon)** plně pozorovatelné? Mohou být obě hry stochastické?
30. Vysvětli **PEAS** (*Performance, Environment, Actuators, Sensors*) na příkladu **Vacuum World** (nebo jiném příkladu).
31. Proč může **stavový prostor** růst exponenciálně (`9 × 2^9 = 4 608` pro 3×3 vs. `16 × 2^16 = 1 048 576` pro 4×4)?
32. Proč **dynamické** prostředí rozbije pevnou trasu, která předpokládá, že už uklizené buňky zůstanou čisté?
33. Proč reálná prostředí a modely před řešením **zjednodušujeme** a jaký je v tom kompromis?
34. Proč agenty před nasazením **simulujeme**? Čím se liší `Run-Eval-Environment` od `Run-Environment`?
35. Co tvoří **dobře definovaný problém** (počáteční stav, akce, přechodová funkce, test cíle, cena cesty / kritérium úspěchu, omezení)? Proč je zadání *„Najdi nejlepší podnikatelský nápad“* špatně definované?
36. Porovnej **jednostavové**, **vícestavové**, **stochastické** a **explorační** problémy. Uveď vždy jeden příklad algoritmu.
37. Jaká čtyři pole má datová struktura **`Problem`** pro vyhledávací algoritmy?

---

## 04 — Neinformované prohledávání a deterministické plánování
*(Viz [04-uninformed-search.md](04-uninformed-search.md))*

38. Co je **přechodový systém** a co znamenají `S`, `A`, `γ`, `I` a `G`? Co dělá problém **deterministickým**?
39. Jaký je rozdíl mezi **neinformovaným (slepým)** a **informovaným (heuristickým)** prohledáváním?
40. Jaký je rozdíl mezi **stromovou** a **grafovou** verzí prohledávání? Jak může cyklus chytit stromovou verzi do smyčky a jak to řeší grafová?
41. Co uchovávají množiny **`fringe` (hranice)** a **`explored` (prozkoumané)**?
42. Co znamená, že je algoritmus **úplný (complete)** vs. **optimální (optimal)**? Může být úplný, ale ne optimální?
43. Co znamenají symboly složitosti **`b`**, **`d`**, **`m`**, **`l`**, **`C*`** a **`ε`**?
44. Vysvětli **BFS** (*Breadth-First Search*): datová struktura (FIFO), úplnost, optimálnost a proč je jeho hlavní slabinou **paměť**.
45. Vysvětli **DFS** (*Depth-First Search*): datová struktura (LIFO), úplnost, optimálnost a proč má mnohem nižší paměťové nároky než BFS.
46. Vysvětli **DLS** (*Depth-Limited Search*): co se stane pro `l < d`, `l = d` a `l > d`?
47. Vysvětli **IDS** (*Iterative Deepening Search*): proč má stejnou asymptotickou časovou složitost jako BFS, i když práci opakuje, a proč šetří paměť?
48. Vysvětli **BIDI** (*Bidirectional Search*): co musíš znát pro zpětné hledání, co zaručuje optimálnost a proč je v mezích složitosti `d/2`?
49. Vysvětli **UCS** (*Uniform-Cost Search*): jak řadí prioritní frontu (`g`), proč čeká na vybrání cíle z fronty a co pokazí **cykly s nulovou cenou**?
50. Kdy se UCS chová stejně jako BFS? Když přímý tah stojí `6` a dvoutahová cesta `3`, kterou vybere BFS a kterou UCS?

---

## 05 — Informované prohledávání a heuristiky
*(Viz [05-informed-search.md](05-informed-search.md))*

51. Jak lze znalostí o úloze zmenšit prohledávaný prostor *ještě před* zavedením heuristické funkce (např. pravidla u nádob s vodou)?
52. Jednou větou: co vyjadřuje **heuristická funkce `h(v_i)`** a proč používáme hrubý odhad místo přesné zbývající ceny?
53. Jaká jsou **čtyři pravidla** pro správnou heuristickou funkci (`h(v) ≥ 0`, `h(g) = 0`, **přípustná / admissible**, **konzistentní / consistent**)?
54. Jak spolu souvisí **konzistence** a **přípustnost**? Která vlastnost automaticky implikuje druhou?
55. Vysvětli **podmínku konzistence** (`h(v_i) ≤ c(v_i, v_j, a_k) + h(v_j)`) vlastními slovy.
56. V 8-hlavolamu porovnej **`h_1` (počet chybně umístěných kostek)** a **`h_2` (Manhattanská vzdálenost)**. Proč je `h_2` informativnější (přičemž obě jsou `≤ h*`)?
57. Co je **uspořádané prohledávání (best-first search)** — prioritní fronta řazená podle hodnotící funkce **`f`**?
58. Porovnej **hladové heuristické hledání (Greedy best-first search)** (`f = h`) a **A\*** (`f = g + h`). Proč se může Greedy nechat napálit a vybrat dražší cestu?
59. Porovnej úplnost a optimálnost **stromového Greedy**, **grafového Greedy** a **grafového A\***. Jaká podmínka zaručuje optimálnost grafového A\*?
60. Co je hlavní praktické úzké hrdlo **A\*** u složitých úloh? Vyjmenuj **čtyři paměťově úsporné varianty** A\* (`IDA*`, `Bidirectional A*`, `MA*`, `SMA*`).
61. Co měří **efektivní faktor větvení `b*`**? Je lepší nižší nebo vyšší hodnota a jaká je ideální?
62. Pokud platí `h_1 ≥ h_2` v každém stavu (obě přípustné), jak se porovnají `b*(h_1)` a `b*(h_2)`? Proč je nutné heuristiky porovnávat statisticky na mnoha úlohách?
63. Co je **relaxace problému** a proč je přesná optimální cena relaxované úlohy zaručeně **přípustná**?
64. Přiřaď `h_1` a `h_2` z 8-hlavolamu k uvolněným pravidlům pohybu, ze kterých vznikají.
65. Jak zkombinuješ více přípustných heuristik do jedné (`max`)? Jaký je matematický háček u tvrzení z přednášky ohledně **konzistence**?
66. Jak mohou **metapravidla** (řídicí znalosti) usměrňovat prohledávání jinak než heuristická funkce?

---

## 06 — BDI, Procedural Reasoning Systems (PRS) a Jason
*(Viz [06-bdi-prs-and-jason.md](06-bdi-prs-and-jason.md))*

67. Co znamenají písmena **B**, **D** a **I** u **BDI agenta**?
68. Jaký je rozdíl mezi **teoretickým** a **praktickým usuzováním**?
69. Jaké jsou **dvě fáze praktického usuzování** (deliberace vs. means-ends reasoning) a na jakou otázku každá odpovídá?
70. Na **Bratmanově příkladu s basketbalem** vysvětli rozdíl mezi **přáním (desire)** a **záměrem (intention)**.
71. Vlastními slovy: co v BDI agentovi dělají funkce **`brf`**, **`options`**, **`filter`** a **`plan`**?
72. Jak **STRIPS** popisuje akce (předpoklady, **Add**, **Delete** seznamy) a proč BDI/PRS systémy většinou dávají přednost **knihovně plánů**?
73. Projdi krok za krokem **řídicí smyčku BDI**. Kdy se vnitřní smyčka zastaví a kdy agent **přehodnocuje (reconsider)** nebo **přeplánuje**?
74. Porovnej strategie oddanosti cíli: **slepá (blind)**, **jednosměrná (single-minded)** a **otevřená (open-minded)**.
75. Porovnej **odvážného (bold)** a **opatrného (cautious)** agenta. V jakém typu prostředí je lepší který?
76. Jaký je kompromis mezi *příliš malým* a *příliš častým* přehodnocováním záměrů?
77. Co je **PRS** (*Procedural Reasoning System*), jaké jsou **tři části PRS plánu** (*goal, context, body*) a co leží na **zásobníku záměrů (intention stack)**?
78. Jak původní PRS vybíral mezi plány (**meta-plány**) oproti modernímu přístupu (**expected-gain / utility**)?
79. Vysvětli strukturu **`trigger : context <- body`** v jazyce **AgentSpeak** (a význam prefixů `+`, `-`, `!`, `?`).
80. Jaký je rozdíl mezi **negací selháním (`not`)** a **silnou negací (`~`)**?
81. Jaký je rozdíl mezi **kontrolou kontextu** a **dotazovacím plánem (query plan, `+?`)**?
82. Jaký je rozdíl mezi **akcí v prostředí** a **interní akcí** (s tečkou na začátku) v AgentSpeak?
83. Proč by **výpadek senzoru (`None`)** při vnímání *neměl* smazat dosavadní přesvědčení / mapu agenta?
84. Porovnej **centralizovaného lídra** a **decentralizovaný broadcast** (`tell` / `achieve` / `untell`) při koordinaci týmu BDI agentů.

---

## 07 — Rozhodování ve stochastickém prostředí
*(Viz [07-stochastic-decision-making.md](07-stochastic-decision-making.md))*

85. Co dělá prostředí **stochastickým**?
86. Jaký je rozdíl mezi **rozhodovací proměnnou**, **náhodnou proměnnou**, **možným světem `ω`** a **užitkem `u(ω)`**?
87. Jak se počítá **očekávaný užitek (Expected Utility, `EU`)** a kterou akci racionální agent vybere?
88. Může mít akce s **nejlepším jednotlivým koncem** přesto *nižší* `EU` než bezpečnější volba? Vysvětli na příkladu doručovacího robota (`100` vs. `83`).
89. Co v **rozhodovacím stromu** znamenají **čtverec**, **kruh** a **trojúhelník**?
90. Co v **rozhodovací síti** znamenají **obdélník**, **elipsa** a **kosočtverec**? Proč jsou sítě pro větší úlohy lepší než stromy?
91. Jaké **tři různé významy** mají šipky v obecné rozhodovací síti (do rozhodovacího, náhodného a užitkového uzlu)?
92. Vysvětli rozdíl mezi `počasí → předpověď` a `předpověď → deštník` v příkladu s deštníkem.
93. Co je **politika (policy)** v rozhodovací síti (a proč to *není* jen samotná předpověď/pozorování)?
94. Vysvětli **tři kroky `Value_elimination(DN)`** (ořezání zbytečných uzlů, vysčítání náhodných uzlů, výběr maxima `EU`).
95. Vlastními slovy: jak **eliminace proměnných (`VE_DN`)** řeší větší sekvenční sítě bez procházení všech politik?
96. Jaké jsou čtyři složky **MDP** (**`S`, `A`, `P`, `R`**) a jaké předpoklady o prostředí MDP klade?
97. Co říká **Markovova vlastnost**?
98. Co dělá **diskontní faktor `γ` (0–1)** s okamžitými vs. budoucími odměnami?
99. Porovnej **Value Iteration** a **Policy Iteration**: jak každý funguje, který konverguje rychleji, který je lepší pro **velké** stavové prostory (a proč) a který počítá přesné hodnoty?
100. Jaká jsou ukončovací kritéria u **Value Iteration**?

---

## 08 — Multiagentní systémy (MAS)
*(Viz [08-multi-agent-systems.md](08-multi-agent-systems.md))*

101. Jaké dvě složky má **každý** MAS? Co znamená **příroda (nature)** v MAS? Musí všichni agenti sledovat stejnou strategii?
102. Porovnej **čtyři typy MAS**: **kooperativní**, **kompetitivní**, **hierarchický** a **heterogenní**.
103. Co značí `u_S`, `u_C` a `u_M`? Odliš **kooperaci**, **koordinaci**, **konflikt**, **kompetitivní kooperaci**, **koexistenci**, **alianci** a **asymetrickou interakci**.
104. Porovnej **tři komunikační kanály**: **přímý**, **nepřímý přes prostředí** a **nepřímý přes zprostředkovatele** (výhody a nevýhody každého).
105. Co je **blackboard** (a jeho moderní části: blackboard, knowledge sources, řídicí vrstva)? Jak se liší od **service directory (adresáře služeb)**?
106. Jaký je rozdíl mezi **pasivním** a **aktivním** zprostředkovatelem? Odliš role **mediator**, **broker** a **facilitator**.
107. Vyjmenuj prvky **sociálního modelu** (role/hierarchie, normy, sociální motivace, důvěra/reputace, sociální síť) a proč zlepšují škálovatelnost.
108. Projdi průběh **Contract Net Protocol (CNP)** od první zprávy **CFP** (*Call for Proposal*).
109. Porovnej **anglickou**, **holandskou** a **first sealed-bid** aukci.
110. Stručně vysvětli **argumentační** a **hlasovací** protokoly (a po jedné nevýhodě od každého).
111. Odliš **pět komunikačních režimů**: **broadcast**, **multicast**, **unicast**, **point-to-point** a **flooding**.
112. Odliš **šest typů dialogu**: **inquiry**, **persuasion**, **negotiation**, **deliberation**, **explanation** a **settlement**.
113. Jakých je **7 elementárních typů zpráv** (`Query`, `Inform`, `Request`, `Confirm`, `Refuse`, `Propose`, `Status`) a **6 polí** obecné zprávy?
114. Odliš **syntaxi**, **sémantiku** a **pragmatiku** u komunikačního jazyka agentů.
115. Rozepiš zkratky **KQML** a **FIPA ACL**. Jak spolu souvisí a jaké jsou jejich výhody/nevýhody?
116. Porovnej **JSON-LD**, **SOAP** (*Envelope, Header, Body*) a **REST** (`GET`, `POST`, `PUT`, `DELETE`).

---

## 09 — Teorie her, evoluce a Minimax
*(Viz [09-game-theory-and-evolution.md](09-game-theory-and-evolution.md))*

117. Popiš výplatní matici **Vězňova dilematu**. Proč je **`(D, D)`** racionální **Nashovou rovnováhou** v jednorázové hře?
118. Co se stane v **konečném opakovaném** Vězňově dilematu, když **oba hráči znají přesně poslední kolo** (zpětná indukce / backward induction)?
119. Proč se může **spolupráce udržet**, když je počet kol **neznámý**?
120. Porovnej strategie **Always Defect**, **Always Cooperate**, **Tit-for-Tat (`TFT`)**, **Tit for Two Tats**, **Grim Trigger** a **Win-Stay, Lose-Shift (`WSLS`)**.
121. Proč byl **Tit-for-Tat** tak úspěšný v Axelrodových turnajích?
122. Co je **cheap talk** a proč je to důležité u LLM agentů?
123. Jak se v **evolučních simulacích** určuje pravděpodobnost reprodukce a co se stane, když do čistě spolupracující populace vstoupí `AlwaysDefect`?
124. *(Doplněno mimo `class/`, v `Lekce_03` s. 39 je jen zmínka:)* Co v **Minimaxu** optimalizuje hráč **MAX** a co **MIN**?
125. *(Doplněno mimo `class/`)* Vysvětli **alpha-beta prořezávání** na intuici se dvěma dveřmi. Změní výsledný vybraný tah? Kdy **smíš** větev přeskočit a kdy **musíš** kontrolovat dál?

---

## 10 — Multiagentní posilované učení (MARL)
*(Viz [10-multiagent-reinforcement-learning.md](10-multiagent-reinforcement-learning.md))*

126. Co je **MARL** a jak se **Q-learning agent** liší od řešení **MDP** pomocí Value Iteration nebo Policy Iteration?
127. Co uchovává **`Q`-tabulka** a jaké jsou **3 opakující se kroky** Q-learningu?
128. Co řídí **`α`** (rychlost učení), **`γ`** (diskontní faktor) a **`ε`** (explorace v **`ε`-greedy**)? Co se stane pro `γ = 0`, `ε = 0` nebo `ε = 1`?
129. Co je **Joint-Action Learning (`JAL`)** a proč jeho prostor akcí vybuchuje jako **`|A|^n`**?
130. Jak **sdílená politika (shared policy / self-play)** tomuhle výbuchu zabrání a co tím obětuje?
131. Co je **DQN** (*Deep Q-Network*) a jakou roli hrají **experience replay** a **target network**?
132. Vysvětli dva klasické problémy MARL: **credit assignment (přiřazení zásluh)** a **non-stationarity (nestacionarita)**.
133. Porovnej čtyři kritéria optimality týmu: **Nashova rovnováha**, **Paretovo optimum**, **sociální blahobyt (`Σ U_i`)** a **sociální férovost (`Π U_i`)**.

---

## Propojovací otázky napříč tématy (nadstavba k ústní zkoušce)

134. **Plánování vs. učení vs. jednání:** Porovnej **neinformované hledání** (`04`), **A\*** (`05`), **BDI/PRS** (`06`), **plánování v MDP** (`07`) a **Q-learning** (`10`). Co agent ví předem v každém případě?
135. **Hierarchie agentů:** Sleduj skok od **jednoduchého reflexního** → **reflexního s modelem** → **cílově orientovaného / hledání** → **užitkově orientovaného / teorie rozhodování** → **BDI** → **učícího se (RL/MARL)**.
136. **Nezaměňuj „greedy“:** Porovnej **Greedy best-first search** (`05`, `f = h`) a **`ε`-greedy** (`10`, explorace vs. exploitace).
137. **Kde se objevují čísla pro rozhodování:** Porovnej **heuristiku (`h`)**, **užitek (`u`)** a **Q-hodnotu (`Q(s, a)`)**.
138. **Deterministické vs. stochastické:** Proč **A\*** počítá s deterministickým světem, zatímco **rozhodovací sítě**, **MDP** a **Q-learning** zvládají nejistotu?
139. **Jeden agent vs. více agentů:** Co se rozbije, když do stejného světa dáš víc agentů najednou (neúplná info o ostatních, režie komunikace, **nestacionarita**, **credit assignment**, **Nash vs. sociální blahobyt**)?
140. **Klasické MAS vs. LLM agenti:** Porovnej **klasické MAS protokoly** (`CNP`, `KQML`, `FIPA ACL`, `blackboard`) s **moderními LLM agentními vzory** (`ReAct`, `model routing`, `prompt chaining`, `HITL`).
