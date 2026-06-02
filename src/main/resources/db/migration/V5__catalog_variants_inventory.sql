CREATE TABLE product_variants (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id),
    product_id UUID NOT NULL REFERENCES products(id),
    name VARCHAR(80) NOT NULL,
    option_value VARCHAR(120) NOT NULL,
    sku VARCHAR(100) NOT NULL,
    price_delta NUMERIC(12,2) NOT NULL,
    stock INTEGER NOT NULL,
    active BOOLEAN NOT NULL
);

CREATE UNIQUE INDEX ux_product_variants_tenant_sku ON product_variants(tenant_id, sku);

CREATE TABLE inventory_movements (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id),
    product_id UUID NOT NULL REFERENCES products(id),
    type VARCHAR(30) NOT NULL,
    quantity INTEGER NOT NULL,
    previous_stock INTEGER NOT NULL,
    resulting_stock INTEGER NOT NULL,
    reason VARCHAR(500) NOT NULL,
    created_by_user_id UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX ix_inventory_movements_tenant_created_at ON inventory_movements(tenant_id, created_at DESC);
CREATE INDEX ix_inventory_movements_product_created_at ON inventory_movements(product_id, created_at DESC);
