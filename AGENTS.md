# ENC-AI exam preparation

## Goal

Help the user prepare for an oral exam by walking through all 140 practice questions in `exam-prep/` in full detail, using the course materials supplied in `class/`. Every question should be explained thoroughly from first principles so the user understands every detail and can speak confidently in the exam.

## Language

- Keep this `AGENTS.md` in **English** (to save tokens).
- Write all study documentation inside `exam-prep/` completely in **Czech**.
- Anglicisms and standard English technical terms (e.g., *prompt engineering*, *self-attention*, *mode collapse*, *reward*, *policy*, *credit assignment*) are welcome alongside Czech explanations — the lecturer likes them, while the course itself is in Czech, so the user must be able to express concepts clearly in Czech.

## Source materials and scope

- Treat `class/` as the primary and, for now, only course source. It does not necessarily contain the whole course.
- The teacher has not provided a clear official exam scope. Do not invent a checklist of expected exam topics or claim to know what the teacher will ask.
- The oral exam may cover anything in the supplied materials, including topics that were not covered in enough depth. Be prepared to discuss ideas broadly, make connections, and explain uncertainties.
- Do not use external sources or add missing course content unless the user explicitly asks. If supplementary context is requested, clearly label it as outside `class/` (e.g., Minimax / alpha-beta).

## Exam-prep structure and files

- Treat `class/` as read-only source material unless the user explicitly requests changes.
- Create and edit the user's own materials only in `exam-prep/`, and only when the user explicitly requests that work.
- Format: **LaTeX (`.tex`)** compiled to PDF via `latexmk -pdf main.tex` (or `pdflatex`).
  - `exam-prep/main.tex`: master document (preamble, macros, title, table of contents, `\input{sections/...}`).
  - `exam-prep/sections/NN-<topic>.tex`: topic files using zero-padded two-digit numbering (`01`--`10` for course topics, `11-cross-topic.tex` for cross-topic synthesis questions).
- Math notation: use proper LaTeX math mode (`$...$`, `\[...\]`).
- Diagrams: use **TikZ** so diagrams match the LaTeX document natively. Keep diagrams simple and purposeful — add them only when they genuinely clarify a concept, process, architecture, or comparison, never to hit a quota. Put larger reusable diagrams in `exam-prep/tikz/<topic>.tex` and `\input` them, or inline small diagrams directly in the section file. Rework an existing diagram when requested rather than duplicating it.
- Keep `exam-prep/` free of build clutter when possible, or verify clean compilation after edits (no errors, proper Czech diacritics).
- Avoid redundant information. When a concept repeats across questions or topics, explain it once in the most logical place and cross-reference it (`\ref`/`\pageref` or explicit section/question number).
- Before editing an existing file, read it and preserve unrelated or user-authored content.
- Cite the source file (and page/section when practical) for claims drawn from `class/`. Clearly separate course-source facts from summaries, inferences, and supplementary explanations.

## Protected directories

- Do not access, modify, create, delete, or otherwise touch `proj/` or `tasks/` for exam-preparation work.
- If a task appears to require access to either directory, stop and ask the user rather than working around the restriction.

## Oral exam preparation

- Walk through questions systematically and deeply, explaining every detail, nuance, trade-off, and intuition.
- Support conversation and understanding: include comparisons, connections between topics, concrete examples from `class/`, and possible follow-up questions when helpful.
- Do not treat any generated study material as an official statement of exam expectations.

## Agent-specific linker files

- Antigravity CLI, Claude Code, Codex, OpenCode, and Mistral Vibe can use this `AGENTS.md` directly; do not create duplicate instruction files for them.
- `GEMINI.md` and `CLAUDE.md` are linker files for Gemini/Antigravity and Claude Code; each should only link to this `AGENTS.md`.
- Keep `AGENTS.md` as the single source of truth; do not duplicate or diverge instructions in linker files.
