-- StallLease Manager - Day 1 MySQL database script
-- Import file nay neu ban muon tao database bang MySQL thay vi dung H2 demo profile.
-- Script nay khong DROP bang/du lieu. Neu chay lai, seed data se duoc update theo code duy nhat.

CREATE DATABASE IF NOT EXISTS stalllease_manager
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE stalllease_manager;

CREATE TABLE IF NOT EXISTS areas (
  id BIGINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(30) NOT NULL,
  name VARCHAR(120) NOT NULL,
  description TEXT NULL,
  floor_label VARCHAR(60) NULL,
  display_order INT NOT NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_areas_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS stalls (
  id BIGINT NOT NULL AUTO_INCREMENT,
  area_id BIGINT NOT NULL,
  code VARCHAR(40) NOT NULL,
  name VARCHAR(120) NOT NULL,
  type VARCHAR(40) NOT NULL,
  size_m2 DECIMAL(10,2) NOT NULL,
  monthly_price DECIMAL(15,2) NOT NULL,
  deposit_amount DECIMAL(15,2) NOT NULL,
  status VARCHAR(40) NOT NULL,
  description TEXT NULL,
  image_url VARCHAR(255) NULL,
  grid_row INT NOT NULL,
  grid_col INT NOT NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_stalls_code (code),
  KEY idx_stalls_area_id (area_id),
  KEY idx_stalls_status (status),
  KEY idx_stalls_type (type),
  CONSTRAINT fk_stalls_area
    FOREIGN KEY (area_id)
    REFERENCES areas (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO areas (code, name, description, floor_label, display_order, created_at, updated_at)
VALUES
  ('A', 'Khu A Food Court', 'Cum am thuc trong nha voi luu luong khach cao, phu hop cac thuong hieu F&B.', 'Tang 1 - Canh dong', 1, NOW(6), NOW(6)),
  ('B', 'Khu B Kiosk Dich vu', 'Day kiosk nho gan loi vao, phu hop dich vu tien ich va do uong nhanh.', 'Tang 1 - Loi vao chinh', 2, NOW(6), NOW(6)),
  ('C', 'Khu C Luu niem', 'Khu ban hang luu niem va san pham dia phuong, gan tuyen tham quan cuoi.', 'Tang 2 - Gallery', 3, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
  name = VALUES(name),
  description = VALUES(description),
  floor_label = VALUES(floor_label),
  display_order = VALUES(display_order),
  updated_at = NOW(6);

INSERT INTO stalls (
  area_id, code, name, type, size_m2, monthly_price, deposit_amount, status,
  description, image_url, grid_row, grid_col, created_at, updated_at
)
VALUES
  ((SELECT id FROM areas WHERE code = 'A'), 'A-01', 'Premium F&B Stall 1', 'FOOD_COURT', 19.00, 18750000.00, 37500000.00, 'AVAILABLE', 'Vi tri am thuc co ha tang dien nuoc va thong gio san sang. Trang thai hien tai: AVAILABLE.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 1, 1, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-02', 'Premium F&B Stall 2', 'FOOD_COURT', 20.00, 19500000.00, 39000000.00, 'OCCUPIED', 'Vi tri am thuc co ha tang dien nuoc va thong gio san sang. Trang thai hien tai: OCCUPIED.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 1, 2, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-03', 'Premium F&B Stall 3', 'FOOD_COURT', 21.00, 20250000.00, 40500000.00, 'RESERVED', 'Vi tri am thuc co ha tang dien nuoc va thong gio san sang. Trang thai hien tai: RESERVED.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 1, 3, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-04', 'Premium F&B Stall 4', 'FOOD_COURT', 22.00, 21000000.00, 42000000.00, 'MAINTENANCE', 'Vi tri am thuc co ha tang dien nuoc va thong gio san sang. Trang thai hien tai: MAINTENANCE.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 1, 4, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-05', 'Premium F&B Stall 5', 'FOOD_COURT', 23.00, 21750000.00, 43500000.00, 'OCCUPIED', 'Vi tri am thuc co ha tang dien nuoc va thong gio san sang. Trang thai hien tai: OCCUPIED.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 1, 5, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-06', 'Premium F&B Stall 6', 'FOOD_COURT', 24.00, 22500000.00, 45000000.00, 'AVAILABLE', 'Vi tri am thuc co ha tang dien nuoc va thong gio san sang. Trang thai hien tai: AVAILABLE.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 2, 1, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-07', 'Premium F&B Stall 7', 'FOOD_COURT', 25.00, 23250000.00, 46500000.00, 'AVAILABLE', 'Vi tri am thuc co ha tang dien nuoc va thong gio san sang. Trang thai hien tai: AVAILABLE.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 2, 2, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-08', 'Premium F&B Stall 8', 'FOOD_COURT', 26.00, 24000000.00, 48000000.00, 'RESERVED', 'Vi tri am thuc co ha tang dien nuoc va thong gio san sang. Trang thai hien tai: RESERVED.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 2, 3, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-09', 'Premium F&B Stall 9', 'FOOD_COURT', 27.00, 24750000.00, 49500000.00, 'OCCUPIED', 'Vi tri am thuc co ha tang dien nuoc va thong gio san sang. Trang thai hien tai: OCCUPIED.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 2, 4, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-10', 'Premium F&B Stall 10', 'FOOD_COURT', 28.00, 25500000.00, 51000000.00, 'AVAILABLE', 'Vi tri am thuc co ha tang dien nuoc va thong gio san sang. Trang thai hien tai: AVAILABLE.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 2, 5, NOW(6), NOW(6)),

  ((SELECT id FROM areas WHERE code = 'B'), 'B-01', 'Service Kiosk 1', 'KIOSK', 9.00, 9450000.00, 18900000.00, 'AVAILABLE', 'Kiosk gon, de nhan dien, phu hop dich vu toc do cao. Trang thai hien tai: AVAILABLE.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 1, 1, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-02', 'Service Kiosk 2', 'KIOSK', 10.00, 9900000.00, 19800000.00, 'OCCUPIED', 'Kiosk gon, de nhan dien, phu hop dich vu toc do cao. Trang thai hien tai: OCCUPIED.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 1, 2, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-03', 'Service Kiosk 3', 'KIOSK', 11.00, 10350000.00, 20700000.00, 'RESERVED', 'Kiosk gon, de nhan dien, phu hop dich vu toc do cao. Trang thai hien tai: RESERVED.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 1, 3, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-04', 'Service Kiosk 4', 'KIOSK', 8.00, 10800000.00, 21600000.00, 'MAINTENANCE', 'Kiosk gon, de nhan dien, phu hop dich vu toc do cao. Trang thai hien tai: MAINTENANCE.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 1, 4, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-05', 'Service Kiosk 5', 'KIOSK', 9.00, 11250000.00, 22500000.00, 'OCCUPIED', 'Kiosk gon, de nhan dien, phu hop dich vu toc do cao. Trang thai hien tai: OCCUPIED.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 1, 5, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-06', 'Service Kiosk 6', 'KIOSK', 10.00, 11700000.00, 23400000.00, 'AVAILABLE', 'Kiosk gon, de nhan dien, phu hop dich vu toc do cao. Trang thai hien tai: AVAILABLE.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 2, 1, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-07', 'Service Kiosk 7', 'KIOSK', 11.00, 12150000.00, 24300000.00, 'AVAILABLE', 'Kiosk gon, de nhan dien, phu hop dich vu toc do cao. Trang thai hien tai: AVAILABLE.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 2, 2, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-08', 'Service Kiosk 8', 'KIOSK', 8.00, 12600000.00, 25200000.00, 'RESERVED', 'Kiosk gon, de nhan dien, phu hop dich vu toc do cao. Trang thai hien tai: RESERVED.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 2, 3, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-09', 'Service Kiosk 9', 'KIOSK', 9.00, 13050000.00, 26100000.00, 'OCCUPIED', 'Kiosk gon, de nhan dien, phu hop dich vu toc do cao. Trang thai hien tai: OCCUPIED.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 2, 4, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-10', 'Service Kiosk 10', 'KIOSK', 10.00, 13500000.00, 27000000.00, 'AVAILABLE', 'Kiosk gon, de nhan dien, phu hop dich vu toc do cao. Trang thai hien tai: AVAILABLE.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 2, 5, NOW(6), NOW(6)),

  ((SELECT id FROM areas WHERE code = 'C'), 'C-01', 'Souvenir Boutique 1', 'SOUVENIR', 13.00, 12550000.00, 25100000.00, 'AVAILABLE', 'Khong gian trung bay sang, phu hop qua tang va san pham dia phuong. Trang thai hien tai: AVAILABLE.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 1, 1, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-02', 'Souvenir Boutique 2', 'SOUVENIR', 14.00, 13100000.00, 26200000.00, 'OCCUPIED', 'Khong gian trung bay sang, phu hop qua tang va san pham dia phuong. Trang thai hien tai: OCCUPIED.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 1, 2, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-03', 'Souvenir Boutique 3', 'SOUVENIR', 15.00, 13650000.00, 27300000.00, 'RESERVED', 'Khong gian trung bay sang, phu hop qua tang va san pham dia phuong. Trang thai hien tai: RESERVED.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 1, 3, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-04', 'Souvenir Boutique 4', 'SOUVENIR', 16.00, 14200000.00, 28400000.00, 'MAINTENANCE', 'Khong gian trung bay sang, phu hop qua tang va san pham dia phuong. Trang thai hien tai: MAINTENANCE.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 1, 4, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-05', 'Souvenir Boutique 5', 'SOUVENIR', 12.00, 14750000.00, 29500000.00, 'OCCUPIED', 'Khong gian trung bay sang, phu hop qua tang va san pham dia phuong. Trang thai hien tai: OCCUPIED.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 1, 5, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-06', 'Souvenir Boutique 6', 'SOUVENIR', 13.00, 15300000.00, 30600000.00, 'AVAILABLE', 'Khong gian trung bay sang, phu hop qua tang va san pham dia phuong. Trang thai hien tai: AVAILABLE.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 2, 1, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-07', 'Souvenir Boutique 7', 'SOUVENIR', 14.00, 15850000.00, 31700000.00, 'AVAILABLE', 'Khong gian trung bay sang, phu hop qua tang va san pham dia phuong. Trang thai hien tai: AVAILABLE.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 2, 2, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-08', 'Souvenir Boutique 8', 'SOUVENIR', 15.00, 16400000.00, 32800000.00, 'RESERVED', 'Khong gian trung bay sang, phu hop qua tang va san pham dia phuong. Trang thai hien tai: RESERVED.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 2, 3, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-09', 'Souvenir Boutique 9', 'SOUVENIR', 16.00, 16950000.00, 33900000.00, 'OCCUPIED', 'Khong gian trung bay sang, phu hop qua tang va san pham dia phuong. Trang thai hien tai: OCCUPIED.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 2, 4, NOW(6), NOW(6)),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-10', 'Souvenir Boutique 10', 'SOUVENIR', 12.00, 17500000.00, 35000000.00, 'AVAILABLE', 'Khong gian trung bay sang, phu hop qua tang va san pham dia phuong. Trang thai hien tai: AVAILABLE.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 2, 5, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
  area_id = VALUES(area_id),
  name = VALUES(name),
  type = VALUES(type),
  size_m2 = VALUES(size_m2),
  monthly_price = VALUES(monthly_price),
  deposit_amount = VALUES(deposit_amount),
  status = VALUES(status),
  description = VALUES(description),
  image_url = VALUES(image_url),
  grid_row = VALUES(grid_row),
  grid_col = VALUES(grid_col),
  updated_at = NOW(6);

SELECT
  (SELECT COUNT(*) FROM areas) AS total_areas,
  (SELECT COUNT(*) FROM stalls) AS total_stalls,
  (SELECT COUNT(*) FROM stalls WHERE status = 'AVAILABLE') AS available_stalls;
