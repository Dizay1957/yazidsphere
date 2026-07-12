CREATE TABLE products(id UUID PRIMARY KEY,sku VARCHAR(80) NOT NULL UNIQUE,slug VARCHAR(160) NOT NULL UNIQUE,name VARCHAR(180) NOT NULL,description TEXT,category VARCHAR(100),price NUMERIC(12,2) NOT NULL CHECK(price>0),currency VARCHAR(3) NOT NULL DEFAULT 'USD',image_url TEXT,active BOOLEAN NOT NULL DEFAULT TRUE,created_at TIMESTAMPTZ NOT NULL,updated_at TIMESTAMPTZ NOT NULL,version BIGINT NOT NULL DEFAULT 0);
INSERT INTO products(id,sku,slug,name,description,category,price,currency,active,created_at,updated_at,version) VALUES
('10000000-0000-0000-0000-000000000001','HOME-001','arc-table-lamp','Arc Table Lamp','Warm, sculptural light for quiet corners.','Home',149,'USD',true,now(),now(),0),
('10000000-0000-0000-0000-000000000002','HOME-002','still-ceramic-set','Still Ceramic Set','Hand-finished stoneware for daily rituals.','Home',86,'USD',true,now(),now(),0),
('10000000-0000-0000-0000-000000000003','TECH-001','orbit-headphones','Orbit Headphones','Immersive sound, refined comfort.','Tech',229,'USD',true,now(),now(),0),
('10000000-0000-0000-0000-000000000004','LIFE-001','field-carryall','Field Carryall','An adaptable companion in recycled canvas.','Lifestyle',118,'USD',true,now(),now(),0),
('10000000-0000-0000-0000-000000000005','TECH-002','tempo-speaker','Tempo Speaker','Room-filling sound in a compact form.','Tech',179,'USD',true,now(),now(),0),
('10000000-0000-0000-0000-000000000006','LIFE-002','contour-bottle','Contour Bottle','Double-wall steel, shaped for the hand.','Lifestyle',42,'USD',true,now(),now(),0);
