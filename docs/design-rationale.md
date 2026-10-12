# Design rationale — P09 Order and inventory management

Prototype: [Figma file](https://www.figma.com/design/4P4MWB7CeVPlbdyXkgsBTh) · export: `docs/prototype.pdf`

## Who the screens are for

| Role | Main job | Main screens |
|---|---|---|
| CLERK | Move orders through their states, answer customer messages | Orders list, order detail, AI inbox |
| ADMIN | Everything a clerk does, plus products and stock | Products list, product form |
| CUSTOMER | Place an order, follow its status | Orders list (own orders), order form, order detail |

The core rule of the topic is "never sell stock you do not have", so stock is visible wherever it matters: the
order form says "Only 2 in stock" next to the quantity, and the products list shows **Available = on hand − reserved**.

## Why this layout

- **Top navigation, not a sidebar.** There are only three sections (Orders, Products, Messages). A sidebar would take
  ~240 px from tables that need 6–8 columns. On mobile the links collapse into a menu button.
- **Centred 1200 px content column.** Wide enough for the orders table without horizontal scrolling, narrow enough
  that a row can be read in one sweep on a 1440 screen.
- **Table on desktop, cards on mobile.** Clerks compare status and totals across many orders, which a table does best.
  At 390 px six columns do not fit, so each order becomes a card (number + status on top, total at the bottom).
- **Order lines edited inside the order form.** `Order → OrderLine` is one aggregate and is saved in one POST
  (`lines[0].quantity`, …). Editing lines on a separate page would allow half-saved orders.
- **Errors in two places.** A red flash at the top says *that* something is wrong; the message under the field says
  *what*. Every error has an icon and text, so colour is never the only signal (WCAG 1.4.1). Messages are real
  texts for `messages.properties`, not lorem ipsum.
- **Only legal next steps on the detail screen.** A PENDING order shows *Confirm* and *Cancel*, nothing else, plus a
  short "Next allowed: …" note. This mirrors the state machine, which lives in one place in the service layer.
- **AI inbox as list + detail (like e-mail).** The AI part sits in its own violet panel labelled *"AI suggestion —
  review before sending"*. The category can be changed, the draft reply is editable, a line shows which live order
  data the reply used, and *Approve & queue* hands the reply to a scheduled outbox job. Nothing is sent automatically.
- **Croatian first-class.** Every component uses auto layout and was tested with Croatian labels (≈20–30 % longer)
  on the "Croatian label check" board on page `02 Components`.

## What I rejected and why

| Rejected | Reason |
|---|---|
| Sidebar navigation | Too heavy for three sections; takes width from the tables. |
| Modal dialog for the order form | Harder with server-rendered Thymeleaf; a full page fits POST-redirect-GET and flash messages. |
| Disabled buttons for illegal transitions | Hidden instead: a disabled *Ship* on a PENDING order invites "why can't I click this?". The note explains the next step. |
| Status shown by colour only | Fails WCAG 1.4.1; every chip has a text label (and a dot or AI sparkle). |
| Auto-sending AI replies | The topic requires a human to send; the AI only drafts. |
| Infinite scroll | Pagination maps 1:1 to Spring Data `Page` and to the REST `?page=&size=&sort=` parameters. |
| Figma Make (AI code prototype) | It does not produce real Figma components or auto layout, which the assignment requires. |
| Dark mode | Out of scope; colours are variables, so a second mode can be added later. |

## Colour and contrast (WCAG AA)

Colours are Figma variables with the same names as the planned CSS custom properties
(`color/text/primary` → `var(--color-text-primary)`). Ratios are calculated with the WCAG 2.x formula.
Body text needs **4.5:1**; component borders and icons need **3:1** (WCAG 1.4.11).

| Pair (text on background) | Hex | Ratio | Result |
|---|---|---|---|
| Primary text on white / page | #0F172A on #FFFFFF / #F8FAFC | 17.85 / 17.06 | Pass |
| Secondary text on white / grey header | #475569 on #FFFFFF / #F1F5F9 | 7.58 / 6.92 | Pass |
| Secondary text on hover row / AI panel | #475569 on #EFF6FF / #F5F3FF | 6.96 / 6.91 | Pass |
| Muted text on white / page | #64748B on #FFFFFF / #F8FAFC | 4.76 / 4.55 | Pass |
| Link on white / hover row | #1D4ED8 on #FFFFFF / #EFF6FF | 6.70 / 6.16 | Pass |
| White on primary / danger button | #FFFFFF on #1D4ED8 / #B91C1C | 6.70 / 6.47 | Pass |
| Error text on white / error flash | #B91C1C on #FFFFFF / #FEF2F2 | 6.47 / 5.91 | Pass |
| Success text on success flash | #166534 on #F0FDF4 | 6.81 | Pass |
| AI label on AI panel | #6D28D9 on #F5F3FF | 6.48 | Pass |
| Status chips (10 pairs, e.g. Pending #92400E on #FEF3C7) | — | 6.37 – 8.40 | Pass |
| Input / secondary-button border | #64748B on #FFFFFF | 4.76 | Pass (3:1 needed) |
| Focus border / error border | #2563EB / #DC2626 on #FFFFFF | 5.17 / 4.83 | Pass |
| Disabled text | #94A3B8 on #E2E8F0 | 2.08 | Exempt (inactive control, WCAG 1.4.3) |

**What the check changed.** The first version failed three times. I fixed all three in Figma:

1. Muted grey text on the blue hover row and on the violet AI panel was 4.37:1 and 4.34:1. It now uses the
   secondary grey (6.96:1 and 6.91:1).
2. The inactive HR/EN label in the language switch was 4.34:1 on its grey background. It now uses the secondary grey.
3. Input borders were `#CBD5E1` at 1.48:1, too faint to see where a field is. They are now `#64748B` (4.76:1).

Rule kept from this: muted grey is used only on white or the page background.

## Typography and spacing

Inter, 14 px body with 20 px line height, headings 28 / 20 / 16 px. Spacing and radius come from a 4 px scale
(`space/1` = 4 … `space/10` = 40). Buttons and fields are 36 px high. The mobile menu button and table rows are at
least 40 px, enough for touch.
