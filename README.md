# P09 — Order and inventory management

A small shop app that takes orders and never sells stock it does not have.
Spring Boot 4.1 · Java 25 · Thymeleaf · PostgreSQL.

## Run locally

Needs Java 25, Maven and Docker.

```bash
docker compose up -d
mvn spring-boot:run
```

The app runs on http://localhost:8081 and the database on port 5440.

## Demo accounts

All demo accounts use the password `demo123`.

| Username | Role | Can do |
|---|---|---|
| `admin` | ADMIN | Everything a clerk can, plus products and stock |
| `clerk` | CLERK | All orders, status changes, customer messages |
| `marko`, `ivana`, `petar`, `lucija` | CUSTOMER | Own orders |

## REST API

Documentation and a "try it out" page: http://localhost:8081/swagger-ui.html (log in on the app first, or call the
API with HTTP Basic). Errors are returned as ProblemDetail JSON.

```bash
curl -u clerk:demo123 "http://localhost:8081/api/orders?page=0&size=10&sort=total,desc"
```

| Request | Answers |
|---|---|
| `GET /api/orders` (paging and sorting) | 200 |
| `GET /api/orders/{id}` | 200, 403, 404 |
| `POST /api/orders` with header `Idempotency-Key` | 201 + Location, 400, 422 (not enough stock) |
| `PUT /api/orders/{id}` | 200, 409 (not pending), 422 |
| `DELETE /api/orders/{id}` | 204, 409 |
| `POST /api/orders/{id}/status` | 200, 403, 409 (step not allowed) |
| `POST /api/messages/{id}/suggestion` (AI) | 200, 403, 503 (AI not available) |

## Technology choices

- Hosting: Render (application) + Neon (PostgreSQL), both free and without a payment card.
- AI provider: Google Gemini API, free tier (key from Google AI Studio).

## Milestones

The project is work in progress, so `main` on GitHub can be a few commits ahead of the last milestone.
Each milestone that was handed in has a git tag with exactly the code that was sent:

| Tag | Milestone |
|---|---|
| `m1` | M1 |
| `m2` | M2 — the same code as the ZIP sent on Moodle |

## Prototype

- Figma: https://www.figma.com/design/4P4MWB7CeVPlbdyXkgsBTh (pages: `01 Wireframes`, `02 Components`, `03 Screens`)
- PDF export: [docs/prototype.pdf](docs/prototype.pdf)
- Design rationale and contrast check: [docs/design-rationale.md](docs/design-rationale.md)
- Clickable flow (Figma presentation mode, start point "Create order (clerk)"):
  orders list → New order → Save → validation errors → corrected → Save → order detail with flash → back to list

### Screens → Thymeleaf templates

Routes are the planned ones; update this table when the controllers exist.

| Figma frame | Template | Route | Roles |
|---|---|---|---|
| [`login`](https://www.figma.com/design/4P4MWB7CeVPlbdyXkgsBTh?node-id=21-789) | `templates/login.html` | `GET /login` | all |
| [`orders/list`](https://www.figma.com/design/4P4MWB7CeVPlbdyXkgsBTh?node-id=10-2) | `templates/orders/list.html` | `GET /orders?status=&page=&sort=` | CUSTOMER (own), CLERK, ADMIN |
| [`orders/list — empty`](https://www.figma.com/design/4P4MWB7CeVPlbdyXkgsBTh?node-id=21-688) | `templates/orders/list.html` (`th:if="${page.empty}"`) | `GET /orders` | as above |
| [`orders/form`](https://www.figma.com/design/4P4MWB7CeVPlbdyXkgsBTh?node-id=20-300) | `templates/orders/form.html` | `GET /orders/new`, `GET /orders/{id}/edit` | CUSTOMER, CLERK, ADMIN |
| [`orders/form — errors`](https://www.figma.com/design/4P4MWB7CeVPlbdyXkgsBTh?node-id=20-463) | `templates/orders/form.html` (re-rendered with `BindingResult`) | `POST /orders` | as above |
| [`orders/form — corrected`](https://www.figma.com/design/4P4MWB7CeVPlbdyXkgsBTh?node-id=20-635) | `templates/orders/form.html` | — (state, not a route) | as above |
| [`orders/detail`](https://www.figma.com/design/4P4MWB7CeVPlbdyXkgsBTh?node-id=21-562) | `templates/orders/detail.html` | `GET /orders/{id}`, `POST /orders/{id}/status` → redirect + flash | CUSTOMER (own), CLERK, ADMIN |
| [`products/list`](https://www.figma.com/design/4P4MWB7CeVPlbdyXkgsBTh?node-id=22-708) | `templates/products/list.html` | `GET /products` | ADMIN |
| [`products/form`](https://www.figma.com/design/4P4MWB7CeVPlbdyXkgsBTh?node-id=22-1071) | `templates/products/form.html` | `GET /products/new`, `GET /products/{id}/edit`, `POST /products` | ADMIN |
| [`messages/inbox`](https://www.figma.com/design/4P4MWB7CeVPlbdyXkgsBTh?node-id=23-1098) | `templates/messages/inbox.html` | `GET /messages?selected={id}`, `POST /messages/{id}/approve`, `POST /messages/{id}/reject` | CLERK, ADMIN |
| [`orders/list — mobile`](https://www.figma.com/design/4P4MWB7CeVPlbdyXkgsBTh?node-id=24-1269) | `templates/orders/list.html` (cards below 768 px) | `GET /orders` | as desktop |
| [`orders/form — mobile`](https://www.figma.com/design/4P4MWB7CeVPlbdyXkgsBTh?node-id=24-1396) | `templates/orders/form.html` (one card per line below 768 px) | `GET /orders/new` | as desktop |

### Components → fragments and CSS

| Figma component | Implementation |
|---|---|
| Variables (`color/*`, `space/*`, `radius/*`) | `static/css/tokens.css` — CSS custom properties with the same names, e.g. `var(--color-bg-primary)` |
| Top nav, Top nav (mobile), Language switch | `templates/fragments/layout.html :: nav` (`?lang=hr` / `?lang=en`) |
| Button (Primary / Secondary / Danger) | `.btn .btn-primary` / `.btn-secondary` / `.btn-danger` |
| Text input, Select | `templates/fragments/form.html :: input(field, label)` / `:: select(field, label, options)` with `th:errors` |
| Status chip | `templates/fragments/chip.html :: chip(status)` → `.chip .chip-{status}` |
| Flash message | `templates/fragments/flash.html :: flash` (reads `success` / `error` flash attributes) |
| Table row / Orders, Table row / Products | `<tr>` markup in the list templates |
| Order card (mobile) | Markup in `orders/list.html`, shown below 768 px |
| Pagination | `templates/fragments/pagination.html :: pagination(page)` |
| Message item | Markup in `messages/inbox.html` |

### Deviations from the prototype

| Screen | Prototype | Implementation | Reason |
|---|---|---|---|
| `products/form` | *Delete product* button | No delete | Products that appear in old orders cannot be removed from the database; the order history must stay correct. |
| `orders/form` | *Add line* button adds rows | Always 5 product rows, empty rows are ignored | Works without JavaScript. |
| `orders/detail` | Customer can cancel own pending order | Customer deletes own pending order instead | Same result (stock is freed), one rule less. |
