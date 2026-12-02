DROP TABLE IF EXISTS accounts_transaction;
DROP TABLE IF EXISTS accounts;
DROP TABLE IF EXISTS customer;

CREATE TABLE IF NOT EXISTS customer (
    customer_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS accounts (
    account_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    account_number VARCHAR(30) UNIQUE NOT NULL,
    account_type VARCHAR(30) NOT NULL,
    balance NUMERIC(15, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_account_customer
        FOREIGN KEY (customer_id)
        REFERENCES customer(customer_id)
);

CREATE TABLE IF NOT EXISTS accounts_transaction (
    transaction_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_id BIGINT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount NUMERIC(15, 2) NOT NULL,
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_transaction_account
        FOREIGN KEY (account_id)
        REFERENCES accounts(account_id)
);


insert into customer(first_name,last_name, email) values ('krishnan','muthukumar', 'krish@abc.com');

insert into customer(first_name,last_name, email) values ('ramu','muthukumar', 'ramu@abc.com');

insert into customer(first_name,last_name, email) values ('meenal','muthukumar', 'meenal@abc.com');

insert into accounts(customer_id, account_number,account_type,balance) values (1, 'ACC-001','SAVINGS',100);

insert into accounts(customer_id, account_number,account_type,balance) values (2, 'ACC-002','SAVINGS',200);