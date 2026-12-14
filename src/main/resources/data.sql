-- Synthetic data, generated with H2's SYSTEM_RANGE so it stays small in the repo.
-- Dates are relative to today, so questions like "last week" always return results.

INSERT INTO customers (id, full_name, city, segment, joined_on) VALUES
 (1, 'Amelia Clarke',   'London',     'RETAIL',   DATE '2019-03-14'),
 (2, 'Oliver Patel',    'Manchester', 'PREMIER',  DATE '2017-07-02'),
 (3, 'Isla Murphy',     'Edinburgh',  'RETAIL',   DATE '2021-11-20'),
 (4, 'Harry Okafor',    'Birmingham', 'BUSINESS', DATE '2015-01-09'),
 (5, 'Sophie Williams', 'Bristol',    'RETAIL',   DATE '2022-05-30'),
 (6, 'Arjun Mehta',     'London',     'PREMIER',  DATE '2018-09-18'),
 (7, 'Grace Evans',     'Cardiff',    'RETAIL',   DATE '2023-02-11'),
 (8, 'Northwind Ltd',   'Leeds',      'BUSINESS', DATE '2016-04-25'),
 (9, 'Jack Thompson',   'Glasgow',    'RETAIL',   DATE '2020-08-03'),
 (10,'Priya Shah',      'London',     'PREMIER',  DATE '2014-12-01');

INSERT INTO accounts (id, customer_id, type, currency, balance, opened_on)
SELECT X,
       MOD(X - 1, 10) + 1,
       CASE MOD(X, 3) WHEN 0 THEN 'SAVINGS' WHEN 1 THEN 'CURRENT' ELSE 'CREDIT_CARD' END,
       CASE WHEN MOD(X, 7) = 0 THEN 'EUR' ELSE 'GBP' END,
       ROUND(MOD(X * 7919, 250000) / 10.0 - 2000, 2),
       DATEADD('DAY', -MOD(X * 97, 3000), CURRENT_DATE)
FROM SYSTEM_RANGE(1, 18);

INSERT INTO payments (id, account_id, amount, scheme, status, failure_reason, payee_name, created_at)
SELECT X,
       MOD(X * 13, 18) + 1,
       ROUND(MOD(X * 104729, 500000) / 100.0 + 1, 2),
       CASE MOD(X, 4) WHEN 0 THEN 'FPS' WHEN 1 THEN 'CARD' WHEN 2 THEN 'BACS' ELSE 'CHAPS' END,
       CASE WHEN MOD(X, 11) = 0 THEN 'FAILED' WHEN MOD(X, 17) = 0 THEN 'PENDING' ELSE 'COMPLETED' END,
       CASE WHEN MOD(X, 11) = 0 THEN
           CASE MOD(X, 3) WHEN 0 THEN 'INSUFFICIENT_FUNDS' WHEN 1 THEN 'INVALID_ACCOUNT' ELSE 'FRAUD_SUSPECTED' END
       END,
       CASE MOD(X, 8)
           WHEN 0 THEN 'Tesco' WHEN 1 THEN 'British Gas' WHEN 2 THEN 'HMRC' WHEN 3 THEN 'Amazon'
           WHEN 4 THEN 'Landlord Ltd' WHEN 5 THEN 'TfL' WHEN 6 THEN 'Octopus Energy' ELSE 'Acme Supplies' END,
       DATEADD('MINUTE', -MOD(X * 4241, 60 * 24 * 90), CURRENT_TIMESTAMP)
FROM SYSTEM_RANGE(1, 600);
