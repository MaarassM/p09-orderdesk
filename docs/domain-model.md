# Domain model — P09 Order and inventory management

A small shop takes orders and must never sell more than it has in stock.

![Entity diagram](domain_model_scheme/p09_entity_diagram_simple.png)

## Tables

| Table | What it stores |
|---|---|
| User | Everyone who logs in: customers, clerks and admins. Name, email, address, password, role. |
| Product | What the shop sells: name, SKU, price. |
| Stock | For each product: how many are on the shelf and how many are reserved for orders that are not shipped yet. |
| Order | One order of one customer: status and total. |
| Order line | One product inside an order: quantity and the price at the time of ordering. |
| Status history | Every status change of an order: from, to, who and when. |
| Customer message | A customer's message about an order, the AI's suggested category and reply, and the reply a clerk approved. |

## Relations

- One customer has many orders.
- One order has many order lines, and each line is one product. (This is the many-to-many with extra data: quantity and price.)
- One product has one stock record.
- One order has many status history entries.
- A customer message may be about an order, but does not have to be (optional relation).

## Order status

![Order status](domain_model_scheme/p09_order_status_and_stock.png)

Pending → Confirmed → Shipped → Delivered. An order can be cancelled only while it is Pending or Confirmed.
Any other change is refused.

## Stock rules

- Free to sell = on shelf − reserved.
- Order saved → stock is **reserved**.
- Order cancelled → reserved stock is **freed**.
- Order shipped → stock **leaves the shelf** (on shelf and reserved both go down).
- If there is not enough free stock, the order cannot be saved ("Only 2 in stock").

## The three hard requirements of the topic

1. **Two people buy the last item at the same time.** The database checks and reserves the stock in one step,
   so only one of them succeeds. A test will prove it.
2. **Only allowed status changes.** The arrows above are written in one place in the code (`OrderStatus`).
3. **Clicking "Save order" twice.** Each order form gets a unique request id, and the database accepts only one
   order per id.

## AI feature

A customer sends a message → the AI suggests a category (delay, wrong item, refund, address change) and writes a
reply using the order's real status → a clerk edits and approves it → a scheduled job sends it.
The AI never changes an order by itself.

## Open question

The topic does not say which scheduled job is the "domain job". Proposal: cancel orders that stay Pending for more
than 48 hours, so their reserved stock becomes free again. Ask the professor at M1.
