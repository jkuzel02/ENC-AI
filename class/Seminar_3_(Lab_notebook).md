# Seminář 3 (Lab notebook): Pokročilý inženýring promptů a dynamika vzorkování modelů

<aside>
<img src="https://app.notion.com/icons/badge_gray.svg" alt="https://app.notion.com/icons/badge_gray.svg" width="40px" />

## Přehled a cíle semináře

V moderním kurikulu počítačových věd přechází návrh promptů od heuristického „hádání“ k empirickému softwarovému inženýrství. Toto cvičení vede studenty k systematické optimalizaci promptů pro velké jazykové modely (LLM), parametrů vzorkování (teplota $T$, $\text{Top-}p$) a strategií učení v kontextu (in-context learning).

S využitím teoretických principů ze **Stanfordu (CS221/HAI)**, **MIT CSAIL**, **Google Research**, **Anthropic** a **OpenAI** budete analyzovat, *proč* strukturální a parametrické volby mění podkladové podmíněné pravděpodobnostní rozdělení tokenů:

$P(w_t = i \mid w_{<t}) = \frac{\exp(z_i / T)}{\sum_{j} \exp(z_j / T)}$

</aside>

## Teoretický úvod (10 minut)

- **Škálování logitů a teplota ve funkci Softmax ($T$):**
    
    Teplota nemění váhy modelu ani uložené znalosti; přepočítává hodnoty logitů $z_i$ před aplikací normalizace softmax:
    
    - Pro $T \to 0$ se rozdělení blíží bodové koncentraci v bodě $\arg\max_i (z_i)$ (chamtivé dekódování / deterministický výstup).
    - Pro $T \to \infty$ se pravděpodobnostní rozdělení vyrovnává k rovnoměrnému rozdělení napříč slovníkem $V$, což zvyšuje entropii tokenů a výstupní variabilitu (včetně halucinací).

<aside>
<img src="https://app.notion.com/icons/science_gray.svg" alt="https://app.notion.com/icons/science_gray.svg" width="40px" />

V kontextu neuronových sítí a velkých jazykových modelů (LLM) je **logit** surové, nenormalizované skóre (reálné číslo), které model vygeneruje pro každý token ze svého slovníku těsně předtím, než jej přepočítá na pravděpodobnost.

</aside>

- **Integrace standardů z výzkumu a průmyslu:**
    - **Anthropic:** Upřednostňuje strukturované XML tagy (`<instructions>`, `<context>`, `<data>`) pro jasné vymezení hranic promptu a prevenci prompt injection.
    - **OpenAI:** Doporučuje explicitní oddělovače, vyžadování mezikroků („dát modelu čas na přemýšlení“) a přesnou specifikaci výstupního schématu.
    - **Google:** Zdůrazňuje oddělení systémových instrukcí, striktní vynucení JSON schématu a postupné uvažování (Chain-of-Thought).
    - **Stanford / MIT (CS221/CSAIL):** Zaměřuje se na formální evaluaci, stabilitu benchmarků, minimalizaci zkreslení (label bias) u pár-shot promtů a modularitu úloh.

## Úkol 1: Strukturální architektura promptu a delimitační meze 
(15 minut)

### Cíl úkolu

Převeďte nestrukturovaný a vágní prompt na produkční verzi s využitím strukturálních značek (XML/Markdown), oddělených rolí (system/user), explicitního formátování výstupu a negativních omezení.

### Pokyny k vypracování

1. Prohlédněte si **Výchozí prompt** níže.
2. Refaktorujte jej na **Optimalizovaný prompt** podle doporučení Anthropic a OpenAI:
    - Použijte XML značky (`<context>`, `<instructions>`, `<input>`, `<constraints>`, `<output_format>`).
    - Explicitně definujte roli a persona modelu.
    - Vynutíte přesný formát (např. čistý JSON bez markdownové omotávky).
3. Spusťte oba prompty v rozhraní API (např. Claude / GPT-4o / Gemini / Grok) při $T=0,2$ v 5 opakováních.
4. Zaznamenejte úspěšnost validace výstupního formátu.

#### Výchozí prompt (Nestrukturovaný)

```
Extrahuj všechny technické požadavky, rizika a termíny z tohoto textu projektového návrhu a dej mi to v JSONu. Nepřidávej žádný text navíc, ujisti se, že je to přesné a neinterpretej špatně data. Zde je text: [Vložte text]
```

#### Refaktorovaný referenční prompt (Strukturovaný)

```xml
<system_instructions>
Jste zkušený systémový architekt a technický auditor. Vaším úkolem je analyzovat projektovou dokumentaci a extrahovat strukturovaná metadata do striktního formátu JSON.
</system_instructions>

<instructions>
1. Analyticky projděte text uvedený v tagu <input_document>.
2. Extrahujte tři klíče na nejvyšší úrovni:
   - "technical_requirements": Pole konkrétních inženýrských předpokladů.
   - "identified_risks": Pole řetězců shrnujících provozní nebo technická rizika.
   - "deadlines": Pole objektů ve tvaru {"milestone": string, "date_iso": "YYYY-MM-DD" nebo null}.
3. Dodržujte striktnost: Neodvozujte data, která nejsou v dokumentu výslovně uvedena.
</instructions>

<constraints>
- Výstup MUSÍ být výhradně validní JSON.
- NEBALTE výstup do markdownových bloků kódu (např. NEPOUŽÍVEJTE ```json ... ```).
- NEUVÁDĚJTE žádný úvodní ani závěrečný konverzační text.
</constraints>

<input_document>
{ZÁSTUPNÝ_TEXT_DOKUMENTU}
</input_document>
```

### Analytické otázky

- Porovnejte konzistenci formátu výstupu během 5 opakování.
- Vysvětlete, jak explicitní XML tagy zabraňují nechtěnému spuštění instrukcí obsažených v datech (tzv. *prompt injection*).

## Úkol 2: Dynamika parametrů - Profilování teploty a vzorkování (20 minut)

### Cíl úkolu

Analýza vlivu teploty ($T$) a nucleus samplingu ($\text{Top-}p$) na dva odlišné typy úloh:

1. **Úloha A (Deterministický refaktorink kódu):** Oprava logické/syntaktické chyby v algoritmu.
2. **Úloha B (Generování hraničních testovacích stavů):** Návrh netriviálních testovacích vstupů pro grafový algoritmus.

<aside>
<img src="https://app.notion.com/icons/science_gray.svg" alt="https://app.notion.com/icons/science_gray.svg" width="40px" />

**Nucleus sampling** (v API vývojářských nástrojů označovaný jako parametr **`$Top-p$`**) je metoda dynamického ořezávání pravděpodobnostního rozdělení tokenů při generování textu, která omezuje výběr pouze na nejpravděpodobnější kandidáty, jejichž kumulativní pravděpodobnost dosáhne zvoleného prahu $p$ (např. 0,9 neboli 90 %).

</aside>

### Příprava kódu

Spusťte následující skript v prostředí Python (Google Colab / Jupyter Notebook) a porovnejte variabilitu výstupů.

```python
import os

def query_llm_sampling_experiment(
    prompt: str,
    system_instruction: str,
    temperature: float,
    top_p: float = 1.0,
    num_samples: int = 3) -> list[str]:
    """
    Provádí experiment se vzorkováním při různých nastaveních teploty.
    Upravte volání podle použitého API (OpenAI, Anthropic, Google GenAI).
    """
    results = []
    for i in range(num_samples):
        # Skeletons / API call wrapper
        pass
    return results

TASK_A_PROMPT = """
Opravte logickou chybu v této implementaci binárního vyhledávání a vraťte POUZE opravenou funkci v Pythonu:

def binary_search(arr, target):
    low, high = 0, len(arr)
    while low <= high:
        mid = (low + high) // 2
        if arr[mid] == target:
            return mid
        elif arr[mid] < target:
            low = mid
        else:
            high = mid
    return -1
"""

TEMPERATURE_REGIMES = [0.0, 0.2, 0.7, 1.2]
```

> **Inženýrské doporučení (OpenAI / Google):** Při ladění parametrů výstupu měňte **buď** Teplotu (`$T$`), **nebo** `$Top-p$`, ale ne obojí současně. Pokud nastavíte nízkou teplotu ($T=0{,}1$), ořežete rozdělení ještě před aplikací `$Top-p$` a interakce obou parametrů se hůře předvídá.
> 

### Srovnávací matice nastavení parametrů

| **Teplota (T)** | **Top-p** | **Vhodnost pro úlohu** | **Teoretické chování modelu** | **Hlavní riziko / Chyba** |
| --- | --- | --- | --- | --- |
| **0.0** | 1.0 | Deterministický kód, matematika, extrakce | Chamtivé dekódování ($\arg\max$). Nulová entropie. | Uvíznutí v opakujících se smyčkách tokenů. |
| **0.2** | 0.95 | Extrakce dat, refaktorink kódu | Nízká variance. Výběr z nejvýznamnější pravděpodobnostní hmoty. | Minimální kreativita při hledání alternativ. |
| **0.7** | 0.90 | Obecná asistence, konverzace | Střední variance. Vyvážený poměr mezi koherencí a lexikální pestrostí. | Občasné odchylky od striktního formátu JSON. |
| **1.2** | 0.85 | Návrh kreativy, testování hranic | Vysoká variance. Zploštění rozdílů logitů, vzorkování z chvostu rozdělení. | Syntaktická neplatnost, halucinace, rozpad struktury. |

### Pokyny k měření

1. Spusťte **Úlohu A** pro hodnoty $T = 0,0; 0,2; 0,7; 1,2$ (5 opakování). Spočtěte metriku **Exact Match (EM)**.
2. Spusťte **Úlohu B** pro $T = 0,0$ vs $T = 0,8$. Spočtěte metriku **Distinct-2 n-gram ratio** (míra lexikální rozmanitosti):
    
    $\text{Distinct-2} = \frac{\text{Unikátní bigramy}}{\text{Celkový počet bigramů}}$
    

## Úkol 3: Učení v kontextu (In-Context Learning & Kalibrace) 
(15 minut)

### Cíl úkolu

V souladu s principy **Stanford CS221** sestavíte vyvážené prompty s několika příklady (few-shot), které kalibrují klasifikační model a eliminují **zkreslení většinovým štítkem (Majority Label Bias)** a **předsudek novosti (Recency Bias)**.

### Definice problému

Klasifikace komentářů při revizi kódu (Code Review) do kategorií `[APPROVED, CHANGES_REQUESTED, COMMENT]`.

#### Chybné výchozí zadání (Zkreslené)

```
Classify code review comments.

Review: "LGTM, clean logic." -> APPROVED
Review: "Looks fine." -> APPROVED
Review: "Nice work, merging." -> APPROVED
Review: "This will overflow the stack if n > 10000." ->
```

#### Kalibrovaný referenční prompt (Vyvážený a strukturovaný)

```xml
<system_instructions>
Klasifikujte příchozí komentáře z pull requestu do právě jedné třídy: [APPROVED, CHANGES_REQUESTED, COMMENT].
Dodržujte formát předvedený v ukázkách.
</system_instructions>

<examples>
<example>
<review>LGTM! Názvy proměnných jsou přehledné a testy procházejí.</review>
<thought>Komentář vyjadřuje výslovný souhlas bez požadavků na změnu.</thought>
<label>APPROVED</label>
</example>

<example>
<review>Tato rekurze nemá chráněnou bázovou podmínku a způsobí přetečení zásobníku pro n > 1000.</review>
<thought>Komentář identifikuje kritickou chybu, kterou je nutné před sloučením opravit.</thought>
<label>CHANGES_REQUESTED</label>
</example>

<example>
<review>Zvažovali jste použití množiny (HashSet) místo seznamu pro vyhledávání v O(1)?</review>
<thought>Komentář nabízí architektonické zlepšení, ale neblokuje schválení.</thought>
<label>COMMENT</label>
</example>
</examples>

<input_review>
Ukazatelová aritmetika vypadá bezpečně, ale přidejte prosím krátký docstring vysvětlující výpočet offsetu.
</input_review>
```

#### **Postup měření a porovnání:**

1. Spusťte **neoptimalizovaný výchozí prompt** na 10 nejednoznačných komentářích z revize kódu. Změřte přesnost klasifikace (accuracy).
2. Spusťte **kalibrovaný referenční prompt** na stejné testovací sadě.
3. **Perturbační test (metodika Stanford CS221)**: Obrat’te pořadí příkladů v bloku `<examples>`. Sledujte, zda dochází k posunu v distribuci výstupů (analýza zkreslení pořadím / Recency Bias).“

## Úkol 4: Komplexní uvažování a dekomponované řetězce (20 minut)

### Cíl úkolu

Implementace pokročilých vzorů uvažování (**Chain-of-Thought (CoT)** a **Scratchpad**) na základě doporučení Google DeepMind, OpenAI a Anthropic. Studenti navrhnou prompt pro ověření matice přístupových práv (RBAC).

#### Srovnávací matice strategií

```
[Standard Direct Prompting]
Input ───► Model Direct Generation ───► Final Answer  (High Risk of Calculation Errors)

[Chain-of-Thought / Scratchpad Prompting]
Input ───►  Step-by-Step Analysis (<scratchpad>)  ───►  Verification ───► Final Answer
```

#### Produkční šablona: Prompt s vyhrazeným mezikrokem (Scratchpad)

<aside>
<img src="https://app.notion.com/icons/light-bulb_gray.svg" alt="https://app.notion.com/icons/light-bulb_gray.svg" width="40px" />

Nechte si prompt nejdříve zanalyzovat než jej spustíte!

</aside>

```xml
<system_instructions>
Jste bezpečnostní inženýr a specialisté na formální verifikaci.
Ověřujete politiku řízení přístupu na základě rolí (RBAC).
Před vydáním konečného verdiktu MUSÍTE provést analýzu krok za krokem uvnitř bloku <scratchpad>.
</system_instructions>

<task_description>
Určete, zda má uživatel 'Dev_04' oprávnění provést 'DB_DROP_TABLE' na databázi 'Prod_Database'.

Pravidla politiky:
1. Role: [Admin, Developer, Auditor].
2. Admin: Plná práva.
3. Developer: Zápis na Staging; Pouze pro čtení na Prod_Database, POKUD NENÍ aktivní příznak 'Emergency_Override'.
4. Auditor: Pouze pro čtení ve všech prostředích.
5. Uživatel 'Dev_04' má přiřazené role: [Developer].
6. Aktivní příznaky: ['Emergency_Override'].
</task_description>

<instructions>
Analýzu proveďte ve dvou fázích:

1. <scratchpad>:
   - Vypište aktivní role uživatele.
   - Vyhodnoťte příslušná pravidla.
   - Posuďte podmíněné příznaky.
   - Formulujte mezikroky logického odvození.

2. <verdict>:
   - Uveďte výhradně "ALLOWED" nebo "DENIED".
   - Přidejte jednověté formální zdůvodnění.
</instructions>
```

#### **Praktický úkol**

1. Spusťte prompt pro bezpečnostní logiku **bez instrukce** `<scratchpad>` (přímá odpověď / Direct Answer).
2. Spusťte prompt pro bezpečnostní logiku **s instrukcí** `<scratchpad>`.
3. Otestujte výkonnost (benchmark) na testovací sadě 5 komplexních dotazů na logiku RBAC (včetně záporných omezení a hraničních případů s dvojitou negací).
4. Zaznamenejte zvýšení přesnosti a výpočetní režii (nárůst latence a nákladů na tokeny v poměru ke zvýšení správnosti).

## Přehled doporučení z praxe

|  | DOPORUČENÍ PRO PRAXI A VÝZKUM |
| --- | --- |
| Stanford (CS221) | • Vyhodnocujte prompty na testovacích sadách (metriky EM, F1).
• Kontrolujte zkreslení v distribuci tříd u few-shot příkladů. |
| MIT CSAIL | • Rozkládejte složité úlohy do modulárních řetězců (pipelines).
• Využívejte striktní sémantická schémata na vstupu i výstupu. |
| Google Research | • Používejte System Instructions pro invariantní pravidla.
• Nastavujte T=0.0 pro strukturované formáty (JSON, SQL). |
| Anthropic | • Vymezujte vstupní data a kontekst pomocí XML tagů.
• Předvyplňujte výstup modelu (prefilling) pro dodržení syntaxe. |
| OpenAI | • Dejte modelu „čas na přemýšlení“ pomocí bloků pro mezikroky.
• Měňte buď teplotu T, nebo Top-p, nikdy obě veličiny současně. |

## Výstupy a podmínky (10 minut)

Odevzdejte samostatný Markdown dokument obsahující:

1. **Artefakt z Úkolu 1:** Refaktorovaný prompt a vyhodnocení úpěšnosti validace JSONu.
2. **Tabulka z Úkolu 2:** Závislost teploty na metrikách Exact Match a Distinct-2.
3. **Výsledky z Úkolu 3:** Matice záměn (confusion matrix) před a po kalibraci few-shot promptu.
4. **Srovnání z Úkolu 4:** Přesnost přímého vyhodnocení vůči vyhodnocení s vyhrazeným mezikrokem (`<scratchpad>`).