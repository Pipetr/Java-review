CREATE TABLE borrowers (
    borrower_id     NUMBER PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    email           VARCHAR(100) UNIQUE NOT NULL,
    fine_balance    NUMBER DEFAULT 0
);

CREATE TABLE checkout_log (
    log_id          NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    isbn            VARCHAR(13),
    borrower_id     NUMBER,
    action          VARCHAR(20),
    action_date     TIMESTAMP DEFAULT  SYSTIMESTAMP,
    CONSTRAINT fk_log_book  FOREIGN KEY (isbn) REFERENCES books(isbn)
);

INSERT INTO borrowers VALUES (1, 'Alice Chen', 'alice@library.com', 0);
INSERT INTO borrowers VALUES (2, 'Brian Osei', 'brian@library.com', 0);
INSERT INTO borrowers VALUES (3, 'Carla Reyes', 'carla@library.com', 0);

COMMIT;