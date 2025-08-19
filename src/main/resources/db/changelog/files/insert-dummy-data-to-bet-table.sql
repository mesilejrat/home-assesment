--liquibase formatted sql
--changeset lejrat.mesi:2
INSERT INTO bet (user_id, event_id, event_market_id, event_winner_id, bet_amount, bet_status)
VALUES
    (201, 1101, 2101, 3101, 25.00,  'UNSETTLED'),
    (202, 1102, 2102, 3102, 50.00,  'UNSETTLED'),
    (203, 1103, 2103, 3103, 75.50,  'UNSETTLED'),
    (204, 1104, 2104, 3104, 100.00, 'UNSETTLED'),
    (205, 1105, 2105, 3105, 60.00,  'UNSETTLED'),
    (206, 1106, 2106, 3106, 120.00, 'UNSETTLED'),
    (207, 1107, 2107, 3107, 200.00, 'UNSETTLED'),
    (208, 1108, 2108, 3108, 35.75,  'UNSETTLED'),
    (209, 1109, 2109, 3109, 300.00, 'UNSETTLED'),
    (210, 1110, 2110, 3110, 500.00, 'SETTLED');
