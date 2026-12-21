# ENC-AI exam preparation

## Goal

Help the user prepare for an oral exam using the course materials supplied in `class/`. The user is creating their own study materials in `exam-prep/`.

## Source materials and scope

- Treat `class/` as the primary and, for now, only course source. It does not necessarily contain the whole course.
- The teacher has not provided a clear official exam scope. Do not invent a checklist of expected exam topics or claim to know what the teacher will ask.
- The oral exam may cover anything in the supplied materials, including topics that were not covered in enough depth. Be prepared to discuss ideas broadly, make connections, and explain uncertainties.
- Do not use external sources or add missing course content unless the user explicitly asks. If supplementary context is requested, clearly label it as outside `class/`.

## Exam-prep structure and files

- Treat `class/` as read-only source material unless the user explicitly requests changes.
- Create and edit the user's own materials only in `exam-prep/`, and only when the user explicitly requests that work.
- Start with `exam-prep/README.md`: explain the contents, provide a logical reading order, and link to or map the lecture/topic notes. Include a source inventory so every supplied item in `class/` is accounted for.
- Organize the notes by lecture and topic in a clear, logical sequence. Make it easy to find each topic and to follow connections between related topics.
- Name each topic file `NN-<topic>.md`, where `NN` is a zero-padded two-digit order number, such as `01-<topic>.md` and `02-<topic>.md`.
- Write mathematical notation as plain Unicode/text or fenced text blocks. Do not use LaTeX math delimiters or commands; the user's Markdown viewer does not render them.
- When a diagram clarifies a process, architecture, or comparison, keep it a simple chart. Add inline SVG icons only when they make the relationship easier to understand; avoid decorative complexity. Rework an existing diagram when the user requests changes rather than creating a duplicate.
- Review topic notes for diagram-worthy concepts; do not add a diagram merely to reach a per-note quota. Administrative and time-sensitive material may remain text-only.
- Keep the diagram source at `exam-prep/drawio/<topic>.drawio` and its SVG rendering at `exam-prep/img/<topic>.svg`, using the same base filename for both. Embed the SVG in the relevant topic note and list it in `exam-prep/README.md`. Keep the source and rendering consistent with the notes and validate both XML and SVG.
- Cover 100% of the information in the supplied materials, including lectures, seminars, worksheets, and notebooks. Do not silently omit source material.
- Avoid redundant information. When the source repeats an idea, state it once in the most logical place and use cross-references instead of repeating the explanation.
- Before editing an existing file, read it and preserve unrelated or user-authored content.
- Cite the source file, including the section or page when practical, for claims drawn from the course materials. Separate course-source facts from your own summaries, inferences, and supplementary explanations.
- Practical examples are not required by default. Only if they are clearly useful, create very simple practice material in `exam-prep/practice/<topic>/`, using a separate subdirectory for each topic. Practice must not replace coverage of the source material.

## Protected directories

- Do not access, modify, create, delete, or otherwise touch `proj/` or `tasks/` for exam-preparation work.
- If a task appears to require access to either directory, stop and ask the user rather than working around the restriction.

## Oral exam preparation

- Support conversation and understanding rather than only producing static summaries.
- When useful, include key concepts, comparisons, connections between topics, and possible follow-up questions.
- Do not treat any generated study material as an official statement of exam expectations.

## Agent-specific linker files

- Antigravity CLI, Claude Code, Codex, OpenCode, and Mistral Vibe can use this `AGENTS.md` directly; do not create duplicate instruction files for them.
- `GEMINI.md` and `CLAUDE.md` are linker files for Gemini/Antigravity and Claude Code; each should only link to this `AGENTS.md`.
- Keep `AGENTS.md` as the single source of truth; do not duplicate or diverge instructions in linker files.
