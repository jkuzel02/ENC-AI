# 16 — Linear algebra, NumPy, and AI tutoring

## Course objectives and format

The seminar develops critical understanding of an AI tool through ethical perspectives, economic impact, and sociocultural dynamics. It reveals critical ethical dilemmas, questions company policies and information, and analyzes how business models shape user behavior and accessibility. Responsible AI involves synthesizing rules, media, and practice to identify harms, inequality, and misuse, with evaluation pillars of transparency, fairness, accountability, real-world data practices, and a vision of fair AI tools and relevant actors.

The format is written only, with no programming portion. Answers should be deep conceptual, critical, and analytical responses without code, typeset using LaTeX or Markdown. Suggested platforms are Overleaf, Notion, Ulysses, and Bear; final answers are submitted as PDF with correctly labeled and ordered pages in UIS.

## Why linear algebra and NumPy matter

Linear algebra is a mathematical foundation of AI and machine learning. Neural networks and optimization depend on matrix/vector computations, and modern LLMs rely directly on dense matrix multiplication. NumPy provides efficient numerical and vector operations for data transformation. Practical topics are scalar products, matrix multiplication, and distance calculations.

## Interactive AI-tutor template

Study task 1 expects a link to a transcript of an approximately 15–20 minute interactive AI-tutor conversation using a prompt such as:

```text
Teach me basic NumPy operations.
Keep the session ~15–20 minutes and interactive.
```

Guidelines are to adapt difficulty: two consecutive mistakes → slow down and simplify; two rapid correct answers → increase difficulty or add a twist. Use tiny deterministic examples, small numbers, short tables, ASCII diagrams, and code blocks; show step-by-step intermediate states; use at most two Python/NumPy blocks, each at most 20 lines, ideally only `import numpy as np`; do not solve graded work—refuse and provide a similar practice item; be concise, prioritize intuition, avoid unnecessary notation, and allow interruption and adaptation.

A suggested tutoring flow is:

1. Explain the core idea in at most six sentences: intuition, minimal notation, relevance, and one common pitfall.
2. Check in for at most 1–2 minutes with two short questions about prior exposure and goals.
3. Provide building exercises with intermediate states. The example uses a 4–5 node weighted graph and shows frontier/priority queue after 2–3 steps and which edges relax; equivalent small concrete traces can be used for DP/MDP/RL/logic/ML.
4. Give three quick checks of increasing difficulty; provide a hint first and reveal answers only after an attempt or request.
5. Give feedback on strengths, weaknesses, and concepts needing review.
6. Ask for session feedback on usefulness, pacing, and difficulty.
7. Finish with a 60-second recap.

## Matrix multiplication complexity

Given `A∈ℝ^{m×n}` and `B∈ℝ^{n×p}`, state the standard algorithm's Big-O time complexity for `AB` and justify it in 1–2 sentences:

```text
O(mnp).
```

The result has `mp` entries, and each entry requires a dot product of length `n`.

![Matrix multiplication dimensions and complexity](img/matrix-multiplication.svg)

## Einsum, einops, and written exercises

**Einsum/Einstein summation notation** concisely expresses operations on arrays, matrices, and tensors: matrix multiplication, tensor contractions, reshaping-related operations, and many other operations used in modern AI models. `einops` implements einsum notation in Python and can make code more readable. The import shown is:

```python
from einops import einsum, rearrange
```

Study task 3 expects another approximately 15–20 minute interactive AI-tutor transcript using the same tutoring template, beginning with:

```text
Teach me how einsum works and how to use the einops library with NumPy
```

For `X∈ℝ^{n×d}` and `w∈ℝ^{d}`, the written exercise asks for and briefly justifies:

1. Einsum string for `Xw`: `nd,d->n`. Shared label `d` is contracted; output retains `n`.
2. Einsum string for the pairwise-dot-product matrix `XX^T`: `nd,kd->nk`. Output entry `(n,k)` sums over shared dimension `d`.
3. Einsum string for `diag(X^T X)`, the squared norms of the columns of `X`: `nd,nd->d`. For each column `d`, the expression sums `X_{ij}^2` over rows `n`.

## AI tutor and NumPy details

- Evaluate AI tools not merely as ordinary users but as **informed reviewers**. NumPy supports **scalable data-transformation pipelines** and manipulation of **multidimensional matrices**.
- Study task 1 uses an AI chatbot—ChatGPT, Claude, Gemini, or Perplexity—to learn basic vector and matrix operations in NumPy (`import numpy as np`). The seminar frames interactive AI tutoring as an alternative to traditional static exercises.
- In the suggested tutoring flow, exercises should build on one another, but **multiple exercises may be given at the same time**. If code clarifies the topic, include one concise NumPy block.
- Study task 3 also requires a **link** to another approximately 15–20-minute interactive transcript. The PDF mentions an optional YouTube video for further Einsum help; its URL is absent from the extracted text, so no URL should be invented.

### Tutoring background

- CS221 requires basic **math and programming backgrounds**.

---

## Sources

- `class/2026_AI_Seminar_AI_Powered_CZ.pdf`.
