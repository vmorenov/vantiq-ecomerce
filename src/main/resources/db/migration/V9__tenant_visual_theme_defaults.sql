ALTER TABLE tenants ALTER COLUMN primary_color SET DEFAULT '#6D8FC0';
ALTER TABLE tenants ALTER COLUMN secondary_color SET DEFAULT '#355788';

UPDATE tenants
SET primary_color = '#6D8FC0'
WHERE LOWER(primary_color) = '#0f766e';

UPDATE tenants
SET secondary_color = '#355788'
WHERE LOWER(secondary_color) = '#17202a';
