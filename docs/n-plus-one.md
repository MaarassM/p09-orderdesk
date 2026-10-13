# N+1 problem on the orders list

**Where:** the orders list (`/orders`) shows each order's customer name.
`Order.customer` is `LAZY`, so the customer is loaded only when the page uses it.

## Before — 1 query for the orders + 1 query per customer

```sql
select o1_0.id, o1_0.created_at, o1_0.customer_id, ... from orders o1_0
order by o1_0.created_at desc offset ? rows fetch first ? rows only

select u1_0.id, u1_0.address, u1_0.email, u1_0.full_name, ... from app_user u1_0 where u1_0.id=?
select u1_0.id, u1_0.address, u1_0.email, u1_0.full_name, ... from app_user u1_0 where u1_0.id=?
select u1_0.id, u1_0.address, u1_0.email, u1_0.full_name, ... from app_user u1_0 where u1_0.id=?
select u1_0.id, u1_0.address, u1_0.email, u1_0.full_name, ... from app_user u1_0 where u1_0.id=?
```

5 queries for 5 orders. With 10 orders from 10 customers on a page it would be 11.

## Fix

`OrderRepository.findAll(Pageable)` gets an entity graph, so the customer is loaded together with the order:

```java
@Override
@EntityGraph(attributePaths = "customer")
Page<Order> findAll(Pageable pageable);
```

## After — 1 query

```sql
select o1_0.id, o1_0.created_at, c1_0.id, c1_0.address, c1_0.email, c1_0.full_name, ...
from orders o1_0 left join app_user c1_0 on c1_0.id=o1_0.customer_id
order by o1_0.created_at desc offset ? rows fetch first ? rows only
```

**How I measured:** started the app with `--logging.level.org.hibernate.SQL=debug`, opened `/orders` and counted the
queries in the log.
