INSERT INTO currencies (id, code, name, symbol, is_active)
VALUES ('33333333-3333-3333-3333-333333333333', 'RUB', 'Российский рубль', '₽', true);

INSERT INTO deposits (id, user_id, name, amount, currency_id, interest_rate, created_at, completion_at)
VALUES (
    '66666666-6666-6666-6666-666666666666',
    '11111111-1111-1111-1111-111111111111',
    'Накопительный',
    1000.00,
    '33333333-3333-3333-3333-333333333333',
    12.00,
    '2026-01-01T00:00:00Z',
    '2027-01-01T00:00:00Z'
);
