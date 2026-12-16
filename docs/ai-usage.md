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
- I connected Figma to Claude and solved the account problems myself: the free plan's tool-call limit, moving the
  work to my Algebra account and giving that account edit access to the file.
- I reviewed the wireframes and noticed that the Products screens existed in the hi-fi screens but not in the
  wireframes. I asked why, and two product wireframes were added so all main screens are covered.
- I asked for the design rationale and the README mapping table. The contrast check found three colour pairs below
  WCAG AA; they were fixed in Figma before the rationale was written.
- I accepted the AI's design decisions listed above (third form state, Products only for ADMIN, a scheduled job for
  sending approved replies).
- I exported the screens from Figma myself for `docs/prototype.pdf`.

## 2026-10-12 — Domain model and ADR 0001 (Claude Code)

**What AI generated:** `docs/domain-model.md` (tables, relations, order status, stock rules, scheduled-job
proposal), the two diagrams in `docs/domain_model_scheme/`, and `docs/adr/0001-persistence-model.md`.

**What I changed:** the first draft was too detailed (9 tables, long technical text). I asked for a simpler
version: 7 tables (customers merged into User, the AI reply merged into Customer message) and plain language.

**Why this needs my own review:** the assignment says modelling and concurrency reasoning are examined at the
defence. I must be able to explain every decision in these two files without notes.

**What I checked / changed**
- I read the first draft and rejected it: it was too long and technical to explain at the defence. I asked for a
  much simpler version and accepted the result (7 tables, customers merged into User, the AI reply merged into
  Customer message).
- I asked the AI to explain the entity diagram notation (boxes, keys, 1 / n) until I could read it myself, and
  I made the two diagram images in `docs/domain_model_scheme/`.
- I had the three hard requirements of the topic explained in plain words (two buyers and the last item, allowed
  status changes, no double orders) and checked that the domain model covers all three.
- Hosting: I first wanted Cloudflare; after learning that it cannot run a Spring Boot server, I chose Render + Neon.
  For the AI I chose a free provider (Google Gemini).
- After the M1 feedback I asked for primary and foreign keys in the diagram; a keys table and a new diagram were
  added.
- Still open: I will ask the professor whether cancelling orders left Pending for 48 hours counts as the topic's
  scheduled job.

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
- Before the code started I set the rules with the agent: only what the assignment requires, I follow the work and understand what the agent suggests or writes, and a short plan with an explanation of the flow before each feature.
- I approved every step before it was committed (one commit per step).
- I ran the app from IntelliJ against the Docker database and tested it by hand as customer, clerk and admin:
  login and logout, creating, editing and deleting orders, stock messages, status buttons, products and messages.
- I noticed the "Only 0 in stock" message while ordering a product that is out of stock; it should say "Out of
  stock" and is on the list of fixes before the final submission.
- I found a 500 error on the Swagger page when listing orders and reported it; it was fixed so that the sort fields
  are shown separately and a broken sort gives 400.


