-- Test data. All users have the password "demo123".
-- Ids are given out in insert order: users 1-6, products 1-8, orders 1-5.

INSERT INTO app_user (username, password_hash, full_name, email, address, role) VALUES
    ('admin',  '$2a$10$JhpJ2pnCGXj5.Q9krRcA8etrpXI/cTcuzKnHliE8zFSdAsrxewoym', 'Ivan Perković',  'admin@orderdesk.hr',       NULL,                                'ADMIN'),
    ('clerk',  '$2a$10$JhpJ2pnCGXj5.Q9krRcA8etrpXI/cTcuzKnHliE8zFSdAsrxewoym', 'Ana Kovač',      'clerk@orderdesk.hr',       NULL,                                'CLERK'),
    ('marko',  '$2a$10$JhpJ2pnCGXj5.Q9krRcA8etrpXI/cTcuzKnHliE8zFSdAsrxewoym', 'Marko Horvat',   'marko.horvat@example.com', 'Ilica 10, 10000 Zagreb',            'CUSTOMER'),
    ('ivana',  '$2a$10$JhpJ2pnCGXj5.Q9krRcA8etrpXI/cTcuzKnHliE8zFSdAsrxewoym', 'Ivana Babić',    'ivana.babic@example.com',  'Vukovarska 25, 21000 Split',        'CUSTOMER'),
    ('petar',  '$2a$10$JhpJ2pnCGXj5.Q9krRcA8etrpXI/cTcuzKnHliE8zFSdAsrxewoym', 'Petar Jurić',    'petar.juric@example.com',  'Korzo 5, 51000 Rijeka',             'CUSTOMER'),
    ('lucija', '$2a$10$JhpJ2pnCGXj5.Q9krRcA8etrpXI/cTcuzKnHliE8zFSdAsrxewoym', 'Lucija Marić',   'lucija.maric@example.com', 'Europska avenija 12, 31000 Osijek', 'CUSTOMER');

INSERT INTO product (sku, name, price) VALUES
    ('ACC-1042', 'Wireless mouse M220',     24.90),
    ('ACC-1107', 'USB-C hub 7-in-1',        39.00),
    ('PER-2201', 'Mechanical keyboard K3',  89.00),
    ('DSP-3310', '27" monitor U2724',      329.00),
    ('ACC-1188', 'Laptop stand Alu',        34.50),
    ('PER-2245', 'Webcam 1080p C920',       69.90),
    ('AUD-4402', 'Headset H700 ANC',       149.00),
    ('CAB-5001', 'HDMI cable 2 m',           9.90);

-- reserved = quantities in orders 3 (confirmed) and 4 (pending)
INSERT INTO stock_item (product_id, on_shelf, reserved) VALUES
    (1,  18, 2),
    (2,   3, 1),
    (3,  25, 1),
    (4,   0, 0),
    (5,  41, 0),
    (6,   5, 0),
    (7,  12, 0),
    (8, 120, 0);

INSERT INTO orders (customer_id, shipping_address, status, total, request_id, created_at) VALUES
    (3, 'Ilica 10, 10000 Zagreb',            'DELIVERED',  24.90, gen_random_uuid(), '2026-10-01 10:00+02'),
    (4, 'Vukovarska 25, 21000 Split',        'SHIPPED',   149.00, gen_random_uuid(), '2026-10-06 09:30+02'),
    (5, 'Korzo 5, 51000 Rijeka',             'CONFIRMED',  89.00, gen_random_uuid(), '2026-10-10 14:00+02'),
    (6, 'Europska avenija 12, 31000 Osijek', 'PENDING',    88.80, gen_random_uuid(), '2026-10-12 11:15+02'),
    (3, 'Ilica 10, 10000 Zagreb',            'CANCELLED',  69.90, gen_random_uuid(), '2026-10-08 16:45+02');

INSERT INTO order_line (order_id, product_id, quantity, price) VALUES
    (1, 1, 1,  24.90),
    (2, 7, 1, 149.00),
    (3, 3, 1,  89.00),
    (4, 1, 2,  24.90),
    (4, 2, 1,  39.00),
    (5, 6, 1,  69.90);

INSERT INTO status_history (order_id, from_status, to_status, changed_by, changed_at) VALUES
    (1, NULL,        'PENDING',   3, '2026-10-01 10:00+02'),
    (1, 'PENDING',   'CONFIRMED', 2, '2026-10-01 12:00+02'),
    (1, 'CONFIRMED', 'SHIPPED',   2, '2026-10-02 09:00+02'),
    (1, 'SHIPPED',   'DELIVERED', 2, '2026-10-04 15:00+02'),
    (2, NULL,        'PENDING',   4, '2026-10-06 09:30+02'),
    (2, 'PENDING',   'CONFIRMED', 2, '2026-10-06 11:00+02'),
    (2, 'CONFIRMED', 'SHIPPED',   2, '2026-10-07 10:00+02'),
    (3, NULL,        'PENDING',   5, '2026-10-10 14:00+02'),
    (3, 'PENDING',   'CONFIRMED', 2, '2026-10-10 16:00+02'),
    (4, NULL,        'PENDING',   6, '2026-10-12 11:15+02'),
    (5, NULL,        'PENDING',   3, '2026-10-08 16:45+02'),
    (5, 'PENDING',   'CANCELLED', 3, '2026-10-08 17:30+02');

INSERT INTO customer_message (customer_id, order_id, text, status, received_at) VALUES
    (4, 2,    'My order still hasn''t arrived. It was supposed to be here last Friday. Can you tell me where it is?', 'NEW', '2026-10-12 09:42+02'),
    (5, 3,    'Please deliver my order to my office instead: Savska 41, 10000 Zagreb.',                              'NEW', '2026-10-12 10:05+02'),
    (6, 4,    'I ordered two mice by mistake. Can I get my money back for one of them?',                              'NEW', '2026-10-12 12:30+02'),
    (3, NULL, 'Will the 27" monitor be back in stock soon?',                                                           'NEW', '2026-10-12 13:10+02');
