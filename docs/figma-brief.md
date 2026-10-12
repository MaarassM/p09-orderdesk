# Figma brief — P09 Order and inventory management

Working brief for the prototype (assignment section 4). Later it becomes the base for
`docs/design-rationale.md` and the Figma → Thymeleaf mapping table in the README.

## File setup

One Figma file, three pages (fits the free Starter limits):

1. `01 Wireframes` — greyscale, no styling. Keep it after hi-fi is done (graders want to see the evolution).
2. `02 Components` — the component set, built with components + auto layout.
3. `03 Screens` — hi-fi frames at 1440, plus 390 for the orders list and the order form.

Name every frame after its future template, e.g. `orders/list`, so the mapping table writes itself.

## Roles

| Role | Can do |
|---|---|
| CUSTOMER | Place orders, see own orders, cancel own pending order, send a message about an order |
| CLERK | See all orders, move orders through legal states, handle customer messages (AI inbox) |
| ADMIN | Everything a clerk can, plus manage products, stock and users |

## Order statuses (draft — confirm when the domain model is done)

`PENDING` → `CONFIRMED` → `SHIPPED` → `DELIVERED`; `CANCELLED` from `PENDING` or `CONFIRMED`.
The detail screen shows only the buttons for legal next states.

## Screens

| # | Frame | Template | Notes |
|---|---|---|---|
| 1 | Login | `login` | Username, password, language switcher HR/EN |
| 2 | Orders list | `orders/list` | Columns: order no., customer, date, total, status chip. Filter by status, sort, pagination. **Also at 390** |
| 3 | Orders list — empty | `orders/list` | Empty state with "Create your first order" button |
| 4 | Order form | `orders/form` | Customer, shipping address, order lines (product select, qty, unit price, line total), grand total. **Also at 390** |
| 5 | Order form — errors | `orders/form` | Empty customer + qty larger than available stock. Real messages, no lorem ipsum |
| 6 | Order detail | `orders/detail` | Lines, total, status chip, status history, action buttons for legal transitions, flash "Order created" |
| 7 | Products list | `products/list` | Name, SKU, price, on hand, reserved, available, low-stock chip |
| 8 | Product form | `products/form` | Name, SKU, price, stock quantity |
| 9 | Messages inbox (AI) | `messages/inbox` | Left: message list with AI category chip. Right: message text, linked order + real status, AI draft reply (editable), buttons Approve & queue / Reject. Label "AI suggestion — review before sending" |

Required minimum covered: list with data (2), empty (3), form (4), form with errors (5), detail (6), AI screen (9).

## Components (page 02)

Build these by hand with auto layout — AI output usually does not use it, and "copied rectangles" lose points.

1. Button — primary, secondary, disabled
2. Text input — default, focused, error (with message below)
3. Select — default, open, error
4. Table row — default, hover
5. Status chip — PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED + AI categories (Delay, Wrong item, Refund, Address change)
6. Flash message — success, error

Test every component with the Croatian label (it is usually longer).

## Clickable flow (presentation mode)

Orders list → "New order" → submit empty → errors shown → fix fields → save → order detail with flash → back to list.

## First Draft prompts

Use **First Draft** (inside Figma Design), not Figma Make: First Draft gives editable layers,
Make gives a code prototype that does not count as components/auto layout.
Log what you generated and what you changed in `docs/ai-usage.md`.

**Wireframes (page 01, wireframe library):**

> Low-fidelity greyscale wireframes for an internal web app of a small shop that manages orders and stock.
> Desktop 1440 wide. Top navigation: Orders, Products, Messages, language switch HR/EN, user menu.
> Screens: (1) login; (2) orders table with columns order number, customer, date, total, status, a status
> filter, pagination and a "New order" button; (3) the same list with no data and an empty-state message;
> (4) order form with customer, shipping address and an editable list of order lines (product, quantity,
> unit price, line total) with a grand total; (5) order detail with order lines, status history and action
> buttons Confirm, Ship, Cancel; (6) support inbox: list of customer messages on the left, selected message
> on the right with the linked order status, an AI-suggested category and an editable draft reply with
> Approve and Reject buttons.

**Hi-fi (page 03), one prompt per screen, e.g. order form with errors:**

> High-fidelity order form for a shop back-office web app, desktop 1440. Clean, neutral, high contrast
> (WCAG AA). Fields: customer (select), shipping address, order lines table (product select, quantity,
> unit price, line total, remove row), "Add line" button, grand total, Save and Cancel buttons.
> Show validation errors: customer field empty with message "Customer is required", and the second line's
> quantity 5 with message "Only 2 in stock". A red error flash at the top: "Please fix the highlighted fields".

After generating: swap the generated buttons, inputs, chips and flashes for your own components from page 02.
