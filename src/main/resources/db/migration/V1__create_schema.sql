CREATE SEQUENCE users_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE books_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE borrows_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE users (
    id            BIGINT PRIMARY KEY,
    first_name    VARCHAR(50)  NOT NULL,
    last_name     VARCHAR(50)  NOT NULL,
    email         VARCHAR(255) UNIQUE NOT NULL,
    role          VARCHAR(255) NOT NULL,
    CHECK (role IN ('ADMIN', 'USER')),
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMP(6) NOT NULL,
    updated_at    TIMESTAMP(6)
);

CREATE TABLE books (
    id              BIGINT PRIMARY KEY,
    title           VARCHAR(255)  NOT NULL,
    author          VARCHAR(100)  NOT NULL,
    isbn            VARCHAR(20) UNIQUE NOT NULL,
    total_copies     INTEGER NOT NULL,
    CONSTRAINT ck_total_copies_amount CHECK (total_copies >= 1),
    available_copies INTEGER NOT NULL,
    CONSTRAINT ck_available_copies_amount CHECK (available_copies >= 0),
    created_at      TIMESTAMP(6) NOT NULL,
    updated_at      TIMESTAMP(6),
    version         INTEGER,
    CONSTRAINT ck_available_copies_less_total_copies CHECK (total_copies >= available_copies)
);

CREATE TABLE borrows (
    id          BIGINT PRIMARY KEY,
    user_id     BIGINT REFERENCES users(id) NOT NULL,
    book_id     BIGINT REFERENCES books(id) NOT NULL,
    borrow_date TIMESTAMP(6) NOT NULL,
    due_date    TIMESTAMP(6) NOT NULL,
    return_date TIMESTAMP(6)
);
