# AI usage log

## 2026-10-12 — Figma prototype (Claude Code + Figma MCP)

**Tool:** Claude (Claude Code) writing directly into the Figma file through the Figma MCP server.
**Input:** `docs/figma-brief.md`.
**File:** https://www.figma.com/design/4P4MWB7CeVPlbdyXkgsBTh

**What AI generated**
- Design tokens as Figma variables: colour primitives, semantic colours, spacing and radius, with CSS names (`var(--color-bg-primary)`).
- 7 text styles (Inter) and 21 icon components.
- Components with variants and auto layout: Button, Language switch, Text input, Select, Status chip, Flash message, Table row (Orders, Products), Pagination, Order card (mobile), Message item, Top nav (desktop, mobile).
- A "Croatian label check" board with HR labels on each component.
- 8 greyscale wireframes on page `01 Wireframes` (products list and form were added after the hi-fi screens, to cover all main screens).
- 13 hi-fi screens on page `03 Screens`: `orders/list`, `orders/list — empty`, `orders/form`, `orders/form — errors`, `orders/form — corrected`, `orders/detail`, `login`, `products/list`, `products/form`, `messages/inbox`, `orders/list — mobile`, `orders/form — mobile`.
- Clickable prototype: 42 links, 3 flow starting points (Create order, Login, Mobile orders).
- `docs/design-rationale.md` (layout reasons, rejected options, WCAG contrast table) and the mapping tables in `README.md`.
- Contrast fixes found by the check: input border `#CBD5E1` → `#64748B`; muted text on tinted backgrounds and in the language switch → secondary grey.

**Decisions the AI made that I should confirm**
- Added a third form state, `orders/form — corrected`, so the flow can show "fix fields → save".
- The new order in the flow is `#1049`; the list still starts at `#1048`.
- Only ADMIN sees Products; the inbox user is a CLERK.
- Approved AI replies are sent by a scheduled "outbox" job (ties the AI screen to LO7 jobs).

**Known issues found during generation**
- Swapping the Button icon reset the icon colour; it was fixed by re-colouring the icon after the swap.
- The Flash message text property showed the success text on the Error variant; the default was changed to a neutral text.

**What I checked / changed**
- _TODO: fill in what you reviewed, changed or rejected (e.g. colours, labels, statuses)._

## 2026-10-12 — Domain model and ADR 0001 (Claude Code)

**What AI generated:** `docs/domain-model.md` (tables, relations, order status, stock rules, scheduled-job
proposal), the two diagrams in `docs/domain_model_scheme/`, and `docs/adr/0001-persistence-model.md`.

**What I changed:** the first draft was too detailed (9 tables, long technical text). I asked for a simpler
version: 7 tables (customers merged into User, the AI reply merged into Customer message) and plain language.

**Why this needs my own review:** the assignment says modelling and concurrency reasoning are examined at the
defence. I must be able to explain every decision in these two files without notes.

**What I checked / changed**
- _TODO: which decisions you kept, changed or rejected, and the answers to the open questions at the end of `docs/domain-model.md`._

## 2026-10-12 to 2026-12-14 — Application code (Claude Code)

**What AI generated** (one commit per step, see `git log`):
- Empty Spring Boot project, Docker database, Flyway migrations with test data, entities and repositories.
- Orders list and detail, the N+1 fix (`docs/n-plus-one.md`), login with Spring Security.
- Order form with stock reservation and idempotent saving, status buttons, per-role access.
- Products screens for admins.
- AI inbox: `MessageAssistant` interface, a keyword-based stub, the Gemini client, approve / reject by a clerk, and a form for customers to send messages.
- REST API for orders and the AI suggestion, with ProblemDetail errors and the Swagger page.
- Note: until a `GEMINI_API_KEY` environment variable is set, the app uses the stub (`StubMessageAssistant`): it picks
  a category by keywords and returns a fixed reply with the order's status, so it does not really answer the question.
  With the key set, the app uses Google Gemini (`GeminiMessageAssistant`). The stub replies are temporary, only until
  Gemini is set up and tested in the M3 step; after that the stub is used only in tests and when there is no key.
- M1 feedback fixes: the keys table in `docs/domain-model.md`, the entity diagram with keys, and `docs/prototype.pdf` merged from the Figma export.

**What I checked / changed**
- I noticed "Only 0 in stock" message while testing, that should be fixed
- I found 500 error on the Swagger sort, fixed it
- I decided to improve the AI prompt after testing the real Gemini

