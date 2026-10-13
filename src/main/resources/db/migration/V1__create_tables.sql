-- "user" is a reserved word in PostgreSQL, so the table is called app_user
CREATE TABLE app_user (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    address       VARCHAR(200),
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('CUSTOMER', 'CLERK', 'ADMIN'))
);

CREATE TABLE product (
    id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sku   VARCHAR(30)    NOT NULL UNIQUE,
    name  VARCHAR(100)   NOT NULL,
    price NUMERIC(10, 2) NOT NULL CHECK (price >= 0)
);

-- reserved = promised to orders that are not shipped yet; it can never be more than what is on the shelf
CREATE TABLE stock_item (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id BIGINT  NOT NULL UNIQUE REFERENCES product (id),
    on_shelf   INTEGER NOT NULL CHECK (on_shelf >= 0),
    reserved   INTEGER NOT NULL DEFAULT 0 CHECK (reserved >= 0 AND reserved <= on_shelf)
);

-- "order" is a reserved word in SQL, so the table is called orders
-- request_id is unique, so the same order form cannot be saved twice
CREATE TABLE orders (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id      BIGINT         NOT NULL REFERENCES app_user (id),
    shipping_address VARCHAR(200)   NOT NULL,
    status           VARCHAR(20)    NOT NULL
        CHECK (status IN ('PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED')),
    total            NUMERIC(10, 2) NOT NULL DEFAULT 0,
    request_id       UUID           NOT NULL UNIQUE,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE TABLE order_line (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id   BIGINT         NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    product_id BIGINT         NOT NULL REFERENCES product (id),
    quantity   INTEGER        NOT NULL CHECK (quantity > 0),
    price      NUMERIC(10, 2) NOT NULL
);

-- changed_by is empty when a scheduled job changed the status
CREATE TABLE status_history (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id    BIGINT      NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    from_status VARCHAR(20),
    to_status   VARCHAR(20) NOT NULL,
    changed_by  BIGINT REFERENCES app_user (id),
    changed_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- order_id is optional: a message does not have to be about an order
-- ai_category / ai_reply are what the AI suggested, category / reply are what a clerk approved
CREATE TABLE customer_message (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id BIGINT      NOT NULL REFERENCES app_user (id),
    order_id    BIGINT REFERENCES orders (id) ON DELETE SET NULL,
    text        TEXT        NOT NULL,
    status      VARCHAR(20) NOT NULL CHECK (status IN ('NEW', 'APPROVED', 'SENT', 'REJECTED')),
    ai_category VARCHAR(20),
    ai_reply    TEXT,
    category    VARCHAR(20),
    reply       TEXT,
    received_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
