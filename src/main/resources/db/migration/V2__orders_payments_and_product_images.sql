ALTER TABLE products ALTER COLUMN image_url TYPE TEXT;

CREATE TABLE orders (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id),
    user_id UUID NOT NULL REFERENCES users(id),
    order_number VARCHAR(26) NOT NULL UNIQUE,
    status VARCHAR(40) NOT NULL,
    total NUMERIC(12,2) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE order_items (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders(id),
    product_id UUID NOT NULL REFERENCES products(id),
    product_name VARCHAR(180) NOT NULL,
    sku VARCHAR(80) NOT NULL,
    unit_price NUMERIC(12,2) NOT NULL,
    quantity INTEGER NOT NULL,
    line_total NUMERIC(12,2) NOT NULL
);

CREATE TABLE payments (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders(id),
    provider VARCHAR(40) NOT NULL,
    status VARCHAR(40) NOT NULL,
    amount NUMERIC(12,2) NOT NULL,
    buy_order VARCHAR(26) NOT NULL UNIQUE,
    session_id VARCHAR(61) NOT NULL,
    token VARCHAR(80),
    redirect_url VARCHAR(255),
    authorization_code VARCHAR(40),
    response_code INTEGER,
    payment_type_code VARCHAR(20),
    card_last_digits VARCHAR(16),
    accounting_date VARCHAR(10),
    transaction_date VARCHAR(60),
    raw_response TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
