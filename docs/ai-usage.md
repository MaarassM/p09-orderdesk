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

**What I checked / changed**
- _TODO: fill in what you reviewed, changed or rejected (e.g. colours, labels, statuses)._

**Known issues found during generation**
- Swapping the Button icon reset the icon colour; it was fixed by re-colouring the icon after the swap.
- The Flash message text property showed the success text on the Error variant; the default was changed to a neutral text.
