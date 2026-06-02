ALTER TABLE products ADD COLUMN seo_title VARCHAR(180);
ALTER TABLE products ADD COLUMN seo_description VARCHAR(300);
ALTER TABLE tenants ADD COLUMN google_analytics_id VARCHAR(40);
ALTER TABLE tenants ADD COLUMN meta_pixel_id VARCHAR(40);
