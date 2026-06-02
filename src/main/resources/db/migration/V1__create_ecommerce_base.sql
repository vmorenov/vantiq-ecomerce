CREATE TABLE tenants (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    code VARCHAR(60) NOT NULL UNIQUE,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE roles (
    id UUID PRIMARY KEY,
    name VARCHAR(40) NOT NULL UNIQUE
);

CREATE TABLE users (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id),
    email VARCHAR(180) NOT NULL UNIQUE,
    name VARCHAR(140) NOT NULL,
    password_hash VARCHAR(512) NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE user_roles (
    user_id UUID NOT NULL REFERENCES users(id),
    role_id UUID NOT NULL REFERENCES roles(id),
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE categories (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id),
    name VARCHAR(120) NOT NULL,
    description VARCHAR(500),
    active BOOLEAN NOT NULL
);

CREATE TABLE products (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id),
    category_id UUID NOT NULL REFERENCES categories(id),
    name VARCHAR(160) NOT NULL,
    description VARCHAR(1000),
    sku VARCHAR(80) NOT NULL UNIQUE,
    price NUMERIC(12,2) NOT NULL,
    stock INTEGER NOT NULL,
    image_url VARCHAR(500),
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

INSERT INTO tenants (id, name, code, active, created_at)
VALUES ('11111111-1111-1111-1111-111111111111', 'Vantiq Store', 'default', true, CURRENT_TIMESTAMP);

INSERT INTO roles (id, name)
VALUES
    ('22222222-2222-2222-2222-222222222221', 'ADMIN'),
    ('22222222-2222-2222-2222-222222222222', 'CUSTOMER');

INSERT INTO categories (id, tenant_id, name, description, active)
VALUES
    ('33333333-3333-3333-3333-333333333331', '11111111-1111-1111-1111-111111111111', 'Tecnologia', 'Productos tecnologicos para uso diario.', true),
    ('33333333-3333-3333-3333-333333333332', '11111111-1111-1111-1111-111111111111', 'Hogar', 'Accesorios utiles para el hogar.', true),
    ('33333333-3333-3333-3333-333333333333', '11111111-1111-1111-1111-111111111111', 'Accesorios', 'Complementos seleccionados para la tienda.', true);

INSERT INTO products (id, tenant_id, category_id, name, description, sku, price, stock, image_url, active, created_at, updated_at)
VALUES
    ('44444444-4444-4444-4444-444444444441', '11111111-1111-1111-1111-111111111111', '33333333-3333-3333-3333-333333333331', 'Audifonos Bluetooth Vantiq', 'Audifonos inalambricos con estuche de carga y buena autonomia.', 'VNTQ-AUD-001', 29990.00, 25, 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=900&q=80', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('44444444-4444-4444-4444-444444444442', '11111111-1111-1111-1111-111111111111', '33333333-3333-3333-3333-333333333332', 'Lampara LED Escritorio', 'Lampara LED compacta con tres niveles de intensidad.', 'VNTQ-HOG-001', 18990.00, 18, 'https://images.unsplash.com/photo-1507473885765-e6ed057f782c?auto=format&fit=crop&w=900&q=80', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('44444444-4444-4444-4444-444444444443', '11111111-1111-1111-1111-111111111111', '33333333-3333-3333-3333-333333333333', 'Mochila Urbana Compacta', 'Mochila resistente para notebook y accesorios personales.', 'VNTQ-ACC-001', 34990.00, 12, 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=900&q=80', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
