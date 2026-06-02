ALTER TABLE tenants ADD COLUMN logo_url TEXT;
ALTER TABLE tenants ADD COLUMN domain VARCHAR(180);
ALTER TABLE tenants ADD COLUMN currency VARCHAR(3) NOT NULL DEFAULT 'CLP';
ALTER TABLE tenants ADD COLUMN store_name VARCHAR(120) NOT NULL DEFAULT 'Vantiq Store';
ALTER TABLE tenants ADD COLUMN primary_color VARCHAR(20) NOT NULL DEFAULT '#0f766e';
ALTER TABLE tenants ADD COLUMN secondary_color VARCHAR(20) NOT NULL DEFAULT '#17202a';
ALTER TABLE tenants ADD COLUMN social_links TEXT;
ALTER TABLE tenants ADD COLUMN contact_email VARCHAR(180);
ALTER TABLE tenants ADD COLUMN phone VARCHAR(40);
ALTER TABLE tenants ADD COLUMN address VARCHAR(240);

ALTER TABLE tenants ADD CONSTRAINT uk_tenants_domain UNIQUE (domain);

UPDATE tenants
SET
    logo_url = '',
    domain = 'localhost',
    currency = 'CLP',
    store_name = name,
    primary_color = '#0f766e',
    secondary_color = '#17202a',
    social_links = '{}',
    contact_email = 'contacto@vantiq.local',
    phone = '+56 9 0000 0000',
    address = 'Santiago, Chile'
WHERE code = 'default';

INSERT INTO roles (id, name)
VALUES
    ('22222222-2222-2222-2222-222222222223', 'SUPER_ADMIN'),
    ('22222222-2222-2222-2222-222222222224', 'TENANT_ADMIN'),
    ('22222222-2222-2222-2222-222222222225', 'VENDEDOR'),
    ('22222222-2222-2222-2222-222222222226', 'OPERADOR'),
    ('22222222-2222-2222-2222-222222222227', 'CLIENTE');
