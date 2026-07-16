-- StallLease Manager - canonical MySQL database design for the 9-day project
-- Purpose: complete schema for teacher review and MySQL deployment.
-- Default demo accounts use password: 123456
-- WARNING: this demo reset script deletes stalllease_manager before recreating it.
-- Do not run this file against a database that contains real business data.

DROP DATABASE IF EXISTS stalllease_manager;

CREATE DATABASE IF NOT EXISTS stalllease_manager
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE stalllease_manager;

SET NAMES utf8mb4;
SET time_zone = '+07:00';

-- =========================================================
-- 1. Identity and authentication
-- =========================================================

CREATE TABLE IF NOT EXISTS app_users (
  id BIGINT NOT NULL AUTO_INCREMENT,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(160) NOT NULL,
  phone VARCHAR(30) NULL,
  password_hash VARCHAR(100) NOT NULL,
  role VARCHAR(30) NOT NULL,
  enabled BOOLEAN NOT NULL DEFAULT TRUE,
  email_verified BOOLEAN NOT NULL DEFAULT FALSE,
  last_login_at DATETIME(6) NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  UNIQUE KEY uk_app_users_email (email),
  KEY idx_app_users_role (role),
  CONSTRAINT chk_app_users_role CHECK (role IN ('ADMIN', 'STAFF', 'USER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS password_reset_otps (
  id BIGINT NOT NULL AUTO_INCREMENT,
  email VARCHAR(160) NOT NULL,
  otp_hash VARCHAR(100) NOT NULL,
  expires_at DATETIME(6) NOT NULL,
  attempts INT NOT NULL DEFAULT 0,
  consumed_at DATETIME(6) NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  KEY idx_password_reset_otps_email (email),
  KEY idx_password_reset_otps_consumed (consumed_at),
  KEY idx_password_reset_otps_expires (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS email_verification_otps (
  id BIGINT NOT NULL AUTO_INCREMENT,
  email VARCHAR(160) NOT NULL,
  otp_hash VARCHAR(100) NOT NULL,
  expires_at DATETIME(6) NOT NULL,
  attempts INT NOT NULL DEFAULT 0,
  resend_count INT NOT NULL DEFAULT 0,
  last_sent_at DATETIME(6) NOT NULL,
  consumed_at DATETIME(6) NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  KEY idx_email_verification_otps_email (email),
  KEY idx_email_verification_otps_consumed (consumed_at),
  KEY idx_email_verification_otps_expires (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS system_settings (
  id BIGINT NOT NULL AUTO_INCREMENT,
  setting_key VARCHAR(80) NOT NULL,
  setting_value VARCHAR(500) NOT NULL,
  description VARCHAR(240) NOT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  UNIQUE KEY uk_system_settings_key (setting_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- 2. Tenant profile and documents
-- =========================================================

CREATE TABLE IF NOT EXISTS tenant_profiles (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  tenant_type VARCHAR(30) NOT NULL DEFAULT 'INDIVIDUAL',
  display_name VARCHAR(160) NOT NULL,
  phone VARCHAR(30) NULL,
  address VARCHAR(255) NULL,
  business_name VARCHAR(120) NULL,
  tax_code VARCHAR(80) NULL,
  business_line VARCHAR(120) NULL,
  notes TEXT NULL,
  verification_status VARCHAR(40) NOT NULL DEFAULT 'DRAFT',
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  UNIQUE KEY uk_tenant_profiles_user (user_id),
  KEY idx_tenant_profiles_status (verification_status),
  CONSTRAINT fk_tenant_profiles_user
    FOREIGN KEY (user_id) REFERENCES app_users (id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT chk_tenant_profiles_type CHECK (tenant_type IN ('INDIVIDUAL', 'BUSINESS')),
  CONSTRAINT chk_tenant_profiles_status CHECK (verification_status IN ('DRAFT', 'PENDING_REVIEW', 'VERIFIED', 'NEED_MORE_INFO', 'REJECTED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tenant_documents (
  id BIGINT NOT NULL AUTO_INCREMENT,
  tenant_profile_id BIGINT NOT NULL,
  document_type VARCHAR(40) NOT NULL,
  original_file_name VARCHAR(180) NOT NULL,
  stored_file_name VARCHAR(255) NOT NULL,
  storage_path VARCHAR(500) NOT NULL,
  content_type VARCHAR(100) NULL,
  file_size BIGINT NOT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  KEY idx_tenant_documents_profile (tenant_profile_id),
  KEY idx_tenant_documents_type (document_type),
  CONSTRAINT fk_tenant_documents_profile
    FOREIGN KEY (tenant_profile_id) REFERENCES tenant_profiles (id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT chk_tenant_documents_type CHECK (document_type IN ('ID_CARD', 'BUSINESS_LICENSE', 'INDUSTRY_LICENSE', 'OTHER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- 3. Area and stall catalog
-- =========================================================

CREATE TABLE IF NOT EXISTS areas (
  id BIGINT NOT NULL AUTO_INCREMENT,
  code VARCHAR(30) NOT NULL,
  name VARCHAR(120) NOT NULL,
  description TEXT NULL,
  floor_label VARCHAR(60) NULL,
  display_order INT NOT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  UNIQUE KEY uk_areas_code (code),
  KEY idx_areas_display_order (display_order)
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
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  UNIQUE KEY uk_stalls_code (code),
  KEY idx_stalls_area (area_id),
  KEY idx_stalls_status (status),
  KEY idx_stalls_type (type),
  KEY idx_stalls_grid (area_id, grid_row, grid_col),
  CONSTRAINT fk_stalls_area
    FOREIGN KEY (area_id) REFERENCES areas (id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT chk_stalls_type CHECK (type IN ('FOOD_COURT', 'KIOSK', 'SOUVENIR', 'RETAIL')),
  CONSTRAINT chk_stalls_status CHECK (status IN ('AVAILABLE', 'RESERVED', 'OCCUPIED', 'MAINTENANCE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS public_lease_inquiries (
  id BIGINT NOT NULL AUTO_INCREMENT,
  stall_id BIGINT NULL,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(160) NOT NULL,
  phone VARCHAR(30) NOT NULL,
  business_line VARCHAR(160) NOT NULL,
  desired_start_date DATE NULL,
  message TEXT NULL,
  status VARCHAR(30) NOT NULL DEFAULT 'NEW',
  staff_note TEXT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  KEY idx_public_inquiries_stall (stall_id),
  KEY idx_public_inquiries_status (status),
  KEY idx_public_inquiries_email (email),
  CONSTRAINT fk_public_inquiries_stall
    FOREIGN KEY (stall_id) REFERENCES stalls (id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT chk_public_inquiries_status CHECK (status IN ('NEW', 'CONTACTED', 'CONVERTED', 'CLOSED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- 4. Lease application, contract, payment/invoice
-- =========================================================

CREATE TABLE IF NOT EXISTS lease_applications (
  id BIGINT NOT NULL AUTO_INCREMENT,
  tenant_profile_id BIGINT NOT NULL,
  stall_id BIGINT NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  business_line VARCHAR(160) NOT NULL,
  note TEXT NULL,
  status VARCHAR(40) NOT NULL DEFAULT 'PENDING',
  review_note TEXT NULL,
  reviewed_by_id BIGINT NULL,
  reviewed_at DATETIME(6) NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  KEY idx_lease_applications_tenant (tenant_profile_id),
  KEY idx_lease_applications_stall (stall_id),
  KEY idx_lease_applications_status (status),
  KEY idx_lease_applications_reviewer (reviewed_by_id),
  CONSTRAINT fk_lease_applications_tenant
    FOREIGN KEY (tenant_profile_id) REFERENCES tenant_profiles (id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_lease_applications_stall
    FOREIGN KEY (stall_id) REFERENCES stalls (id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_lease_applications_reviewer
    FOREIGN KEY (reviewed_by_id) REFERENCES app_users (id)
    ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT chk_lease_applications_status CHECK (status IN ('PENDING', 'NEED_MORE_INFO', 'APPROVED', 'REJECTED', 'DEPOSIT_PENDING', 'DEPOSIT_PAID')),
  CONSTRAINT chk_lease_applications_dates CHECK (end_date >= start_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS lease_contracts (
  id BIGINT NOT NULL AUTO_INCREMENT,
  lease_application_id BIGINT NOT NULL,
  tenant_profile_id BIGINT NOT NULL,
  stall_id BIGINT NOT NULL,
  contract_number VARCHAR(60) NOT NULL,
  status VARCHAR(40) NOT NULL DEFAULT 'DRAFT',
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  deposit_amount DECIMAL(15,2) NOT NULL,
  monthly_rent DECIMAL(15,2) NOT NULL,
  terms TEXT NULL,
  created_by_id BIGINT NOT NULL,
  activated_at DATETIME(6) NULL,
  terminated_at DATETIME(6) NULL,
  termination_reason TEXT NULL,
  terminated_by_id BIGINT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  UNIQUE KEY uk_lease_contracts_application (lease_application_id),
  UNIQUE KEY uk_lease_contracts_number (contract_number),
  KEY idx_lease_contracts_tenant (tenant_profile_id),
  KEY idx_lease_contracts_stall (stall_id),
  KEY idx_lease_contracts_status (status),
  KEY idx_lease_contracts_created_by (created_by_id),
  KEY idx_lease_contracts_terminated_by (terminated_by_id),
  CONSTRAINT fk_lease_contracts_application
    FOREIGN KEY (lease_application_id) REFERENCES lease_applications (id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_lease_contracts_tenant
    FOREIGN KEY (tenant_profile_id) REFERENCES tenant_profiles (id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_lease_contracts_stall
    FOREIGN KEY (stall_id) REFERENCES stalls (id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_lease_contracts_created_by
    FOREIGN KEY (created_by_id) REFERENCES app_users (id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_lease_contracts_terminated_by
    FOREIGN KEY (terminated_by_id) REFERENCES app_users (id)
    ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT chk_lease_contracts_status CHECK (status IN ('DRAFT', 'ACTIVE', 'EXPIRED', 'TERMINATED')),
  CONSTRAINT chk_lease_contracts_dates CHECK (end_date >= start_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS payment_transactions (
  id BIGINT NOT NULL AUTO_INCREMENT,
  lease_application_id BIGINT NOT NULL,
  lease_contract_id BIGINT NULL,
  type VARCHAR(40) NOT NULL,
  status VARCHAR(40) NOT NULL DEFAULT 'UNPAID',
  amount DECIMAL(15,2) NOT NULL,
  billing_period VARCHAR(7) NULL,
  due_at DATETIME(6) NULL,
  paid_at DATETIME(6) NULL,
  payment_method VARCHAR(40) NULL,
  transaction_code VARCHAR(80) NULL,
  provider_transaction_code VARCHAR(80) NULL,
  provider_response_code VARCHAR(20) NULL,
  payment_initiated_at DATETIME(6) NULL,
  cancelled_at DATETIME(6) NULL,
  cancellation_reason TEXT NULL,
  note TEXT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  UNIQUE KEY uk_payment_monthly_invoice (lease_contract_id, type, billing_period),
  KEY idx_payment_application (lease_application_id),
  KEY idx_payment_contract (lease_contract_id),
  KEY idx_payment_type_status (type, status),
  KEY idx_payment_billing_period (billing_period),
  KEY idx_payment_due_at (due_at),
  KEY idx_payment_transaction_code (transaction_code),
  CONSTRAINT fk_payment_application
    FOREIGN KEY (lease_application_id) REFERENCES lease_applications (id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_payment_contract
    FOREIGN KEY (lease_contract_id) REFERENCES lease_contracts (id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT chk_payment_type CHECK (type IN ('DEPOSIT', 'MONTHLY_RENT')),
  CONSTRAINT chk_payment_status CHECK (status IN ('UNPAID', 'PAID', 'OVERDUE', 'CANCELLED')),
  CONSTRAINT chk_payment_method CHECK (payment_method IS NULL OR payment_method IN ('MOCK', 'VNPAY', 'MOMO', 'CASH')),
  CONSTRAINT chk_payment_billing_period CHECK (billing_period IS NULL OR billing_period LIKE '____-__')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS notifications (
  id BIGINT NOT NULL AUTO_INCREMENT,
  recipient_user_id BIGINT NOT NULL,
  notification_key VARCHAR(140) NOT NULL,
  type VARCHAR(40) NOT NULL,
  severity VARCHAR(30) NOT NULL,
  title VARCHAR(180) NOT NULL,
  message VARCHAR(600) NOT NULL,
  action_url VARCHAR(160) NULL,
  read_at DATETIME(6) NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  UNIQUE KEY uk_notifications_recipient_key (recipient_user_id, notification_key),
  KEY idx_notifications_recipient_read (recipient_user_id, read_at),
  KEY idx_notifications_type (type),
  CONSTRAINT fk_notifications_recipient
    FOREIGN KEY (recipient_user_id) REFERENCES app_users (id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT chk_notifications_type CHECK (type IN ('CONTRACT_EXPIRING', 'CONTRACT_EXPIRED', 'RENT_DUE_SOON', 'RENT_OVERDUE')),
  CONSTRAINT chk_notifications_severity CHECK (severity IN ('INFO', 'WARNING', 'DANGER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS support_requests (
  id BIGINT NOT NULL AUTO_INCREMENT,
  tenant_profile_id BIGINT NOT NULL,
  category VARCHAR(30) NOT NULL,
  priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
  status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
  subject VARCHAR(160) NOT NULL,
  description TEXT NOT NULL,
  staff_note TEXT NULL,
  assigned_to_id BIGINT NULL,
  resolved_at DATETIME(6) NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  KEY idx_support_tenant (tenant_profile_id),
  KEY idx_support_status_priority (status, priority),
  KEY idx_support_assigned_to (assigned_to_id),
  CONSTRAINT fk_support_tenant
    FOREIGN KEY (tenant_profile_id) REFERENCES tenant_profiles (id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_support_assigned_to
    FOREIGN KEY (assigned_to_id) REFERENCES app_users (id)
    ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT chk_support_category CHECK (category IN ('BILLING', 'CONTRACT', 'STALL', 'PROFILE', 'TECHNICAL', 'OTHER')),
  CONSTRAINT chk_support_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),
  CONSTRAINT chk_support_status CHECK (status IN ('OPEN', 'IN_PROGRESS', 'WAITING_TENANT', 'RESOLVED', 'CLOSED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================================================
-- 5. Demo seed data
-- =========================================================

SET @demo_password_hash = '$2a$10$PljycdIKcuFPiY1fjiMl0exIdhL335zO3Z77zLbypgx6ZXY0eKgoi';

INSERT INTO system_settings (setting_key, setting_value, description)
VALUES
  ('organization_name', 'StallLease Center', 'Tên đơn vị vận hành hiển thị trên hệ thống'),
  ('support_email', 'support@stalllease.local', 'Email tiếp nhận yêu cầu hỗ trợ'),
  ('support_phone', '0901 000 000', 'Số điện thoại hỗ trợ khách thuê'),
  ('deposit_hold_days', '7', 'Số ngày khách thuê được giữ chỗ để đặt cọc'),
  ('contract_expiry_warning_days', '30', 'Số ngày cảnh báo trước khi hợp đồng hết hạn')
ON DUPLICATE KEY UPDATE
  setting_value = VALUES(setting_value),
  description = VALUES(description),
  updated_at = CURRENT_TIMESTAMP(6);

INSERT INTO app_users (full_name, email, phone, password_hash, role, enabled, email_verified)
VALUES
  ('Quản trị viên', 'admin@gmail.com', '0901000001', @demo_password_hash, 'ADMIN', TRUE, TRUE),
  ('Nhân viên vận hành', 'staff@gmail.com', '0901000002', @demo_password_hash, 'STAFF', TRUE, TRUE),
  ('Khách thuê mẫu', 'user@gmail.com', '0901000003', @demo_password_hash, 'USER', TRUE, TRUE)
ON DUPLICATE KEY UPDATE
  full_name = VALUES(full_name),
  phone = VALUES(phone),
  password_hash = VALUES(password_hash),
  role = VALUES(role),
  enabled = VALUES(enabled),
  email_verified = VALUES(email_verified),
  updated_at = CURRENT_TIMESTAMP(6);

INSERT INTO tenant_profiles (
  user_id, tenant_type, display_name, phone, address, business_name,
  tax_code, business_line, notes, verification_status
)
VALUES (
  (SELECT id FROM app_users WHERE email = 'user@gmail.com'),
  'BUSINESS',
  'Công ty TNHH Mộc Nhiên',
  '0901000003',
  '12 Nguyễn Huệ, Quận 1, TP. Hồ Chí Minh',
  'Mộc Nhiên Coffee & Gifts',
  '0312345678',
  'Cà phê, đồ uống và quà lưu niệm',
  'Khách thuê mẫu dùng để demo hồ sơ, upload giấy tờ và luồng xét duyệt.',
  'PENDING_REVIEW'
)
ON DUPLICATE KEY UPDATE
  tenant_type = VALUES(tenant_type),
  display_name = VALUES(display_name),
  phone = VALUES(phone),
  address = VALUES(address),
  business_name = VALUES(business_name),
  tax_code = VALUES(tax_code),
  business_line = VALUES(business_line),
  notes = VALUES(notes),
  verification_status = VALUES(verification_status),
  updated_at = CURRENT_TIMESTAMP(6);

INSERT INTO areas (code, name, description, floor_label, display_order)
VALUES
  ('A', 'Khu A Food Court', 'Cụm ẩm thực trong nhà với lưu lượng khách cao, phù hợp các thương hiệu F&B.', 'Tầng 1 - Cánh Đông', 1),
  ('B', 'Khu B Kiosk Dịch vụ', 'Dãy kiosk nhỏ gần lối vào, phù hợp dịch vụ tiện ích và đồ uống nhanh.', 'Tầng 1 - Lối vào chính', 2),
  ('C', 'Khu C Lưu niệm', 'Khu bán hàng lưu niệm và sản phẩm địa phương, gần tuyến tham quan cuối.', 'Tầng 2 - Gallery', 3)
ON DUPLICATE KEY UPDATE
  name = VALUES(name),
  description = VALUES(description),
  floor_label = VALUES(floor_label),
  display_order = VALUES(display_order),
  updated_at = CURRENT_TIMESTAMP(6);

INSERT INTO stalls (
  area_id, code, name, type, size_m2, monthly_price, deposit_amount,
  status, description, image_url, grid_row, grid_col
)
VALUES
  ((SELECT id FROM areas WHERE code = 'A'), 'A-01', 'Gian ẩm thực cao cấp 1', 'FOOD_COURT', 19.00, 18750000.00, 37500000.00, 'AVAILABLE', 'Vị trí ẩm thực có hạ tầng điện nước và thông gió sẵn sàng. Trạng thái hiện tại: Sẵn sàng.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 1, 1),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-02', 'Gian ẩm thực cao cấp 2', 'FOOD_COURT', 20.00, 19500000.00, 39000000.00, 'OCCUPIED', 'Vị trí ẩm thực có hạ tầng điện nước và thông gió sẵn sàng. Trạng thái hiện tại: Đang thuê.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 1, 2),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-03', 'Gian ẩm thực cao cấp 3', 'FOOD_COURT', 21.00, 20250000.00, 40500000.00, 'RESERVED', 'Vị trí ẩm thực có hạ tầng điện nước và thông gió sẵn sàng. Trạng thái hiện tại: Đang giữ chỗ.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 1, 3),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-04', 'Gian ẩm thực cao cấp 4', 'FOOD_COURT', 22.00, 21000000.00, 42000000.00, 'MAINTENANCE', 'Vị trí ẩm thực có hạ tầng điện nước và thông gió sẵn sàng. Trạng thái hiện tại: Bảo trì.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 1, 4),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-05', 'Gian ẩm thực cao cấp 5', 'FOOD_COURT', 23.00, 21750000.00, 43500000.00, 'OCCUPIED', 'Vị trí ẩm thực có hạ tầng điện nước và thông gió sẵn sàng. Trạng thái hiện tại: Đang thuê.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 1, 5),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-06', 'Gian ẩm thực cao cấp 6', 'FOOD_COURT', 24.00, 22500000.00, 45000000.00, 'AVAILABLE', 'Vị trí ẩm thực có hạ tầng điện nước và thông gió sẵn sàng. Trạng thái hiện tại: Sẵn sàng.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 2, 1),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-07', 'Gian ẩm thực cao cấp 7', 'FOOD_COURT', 25.00, 23250000.00, 46500000.00, 'AVAILABLE', 'Vị trí ẩm thực có hạ tầng điện nước và thông gió sẵn sàng. Trạng thái hiện tại: Sẵn sàng.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 2, 2),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-08', 'Gian ẩm thực cao cấp 8', 'FOOD_COURT', 26.00, 24000000.00, 48000000.00, 'RESERVED', 'Vị trí ẩm thực có hạ tầng điện nước và thông gió sẵn sàng. Trạng thái hiện tại: Đang giữ chỗ.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 2, 3),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-09', 'Gian ẩm thực cao cấp 9', 'FOOD_COURT', 27.00, 24750000.00, 49500000.00, 'OCCUPIED', 'Vị trí ẩm thực có hạ tầng điện nước và thông gió sẵn sàng. Trạng thái hiện tại: Đang thuê.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 2, 4),
  ((SELECT id FROM areas WHERE code = 'A'), 'A-10', 'Gian ẩm thực cao cấp 10', 'FOOD_COURT', 28.00, 25500000.00, 51000000.00, 'AVAILABLE', 'Vị trí ẩm thực có hạ tầng điện nước và thông gió sẵn sàng. Trạng thái hiện tại: Sẵn sàng.', 'https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1200&q=80', 2, 5),

  ((SELECT id FROM areas WHERE code = 'B'), 'B-01', 'Kiosk dịch vụ 1', 'KIOSK', 9.00, 9450000.00, 18900000.00, 'AVAILABLE', 'Kiosk gọn, dễ nhận diện, phù hợp dịch vụ tốc độ cao. Trạng thái hiện tại: Sẵn sàng.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 1, 1),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-02', 'Kiosk dịch vụ 2', 'KIOSK', 10.00, 9900000.00, 19800000.00, 'OCCUPIED', 'Kiosk gọn, dễ nhận diện, phù hợp dịch vụ tốc độ cao. Trạng thái hiện tại: Đang thuê.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 1, 2),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-03', 'Kiosk dịch vụ 3', 'KIOSK', 11.00, 10350000.00, 20700000.00, 'RESERVED', 'Kiosk gọn, dễ nhận diện, phù hợp dịch vụ tốc độ cao. Trạng thái hiện tại: Đang giữ chỗ.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 1, 3),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-04', 'Kiosk dịch vụ 4', 'KIOSK', 8.00, 10800000.00, 21600000.00, 'MAINTENANCE', 'Kiosk gọn, dễ nhận diện, phù hợp dịch vụ tốc độ cao. Trạng thái hiện tại: Bảo trì.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 1, 4),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-05', 'Kiosk dịch vụ 5', 'KIOSK', 9.00, 11250000.00, 22500000.00, 'OCCUPIED', 'Kiosk gọn, dễ nhận diện, phù hợp dịch vụ tốc độ cao. Trạng thái hiện tại: Đang thuê.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 1, 5),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-06', 'Kiosk dịch vụ 6', 'KIOSK', 10.00, 11700000.00, 23400000.00, 'AVAILABLE', 'Kiosk gọn, dễ nhận diện, phù hợp dịch vụ tốc độ cao. Trạng thái hiện tại: Sẵn sàng.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 2, 1),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-07', 'Kiosk dịch vụ 7', 'KIOSK', 11.00, 12150000.00, 24300000.00, 'AVAILABLE', 'Kiosk gọn, dễ nhận diện, phù hợp dịch vụ tốc độ cao. Trạng thái hiện tại: Sẵn sàng.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 2, 2),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-08', 'Kiosk dịch vụ 8', 'KIOSK', 8.00, 12600000.00, 25200000.00, 'RESERVED', 'Kiosk gọn, dễ nhận diện, phù hợp dịch vụ tốc độ cao. Trạng thái hiện tại: Đang giữ chỗ.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 2, 3),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-09', 'Kiosk dịch vụ 9', 'KIOSK', 9.00, 13050000.00, 26100000.00, 'OCCUPIED', 'Kiosk gọn, dễ nhận diện, phù hợp dịch vụ tốc độ cao. Trạng thái hiện tại: Đang thuê.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 2, 4),
  ((SELECT id FROM areas WHERE code = 'B'), 'B-10', 'Kiosk dịch vụ 10', 'KIOSK', 10.00, 13500000.00, 27000000.00, 'AVAILABLE', 'Kiosk gọn, dễ nhận diện, phù hợp dịch vụ tốc độ cao. Trạng thái hiện tại: Sẵn sàng.', 'https://images.unsplash.com/photo-1528698827591-e19ccd7bc23d?auto=format&fit=crop&w=1200&q=80', 2, 5),

  ((SELECT id FROM areas WHERE code = 'C'), 'C-01', 'Gian lưu niệm 1', 'SOUVENIR', 13.00, 12550000.00, 25100000.00, 'AVAILABLE', 'Không gian trưng bày sáng, phù hợp quà tặng và sản phẩm địa phương. Trạng thái hiện tại: Sẵn sàng.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 1, 1),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-02', 'Gian lưu niệm 2', 'SOUVENIR', 14.00, 13100000.00, 26200000.00, 'OCCUPIED', 'Không gian trưng bày sáng, phù hợp quà tặng và sản phẩm địa phương. Trạng thái hiện tại: Đang thuê.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 1, 2),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-03', 'Gian lưu niệm 3', 'SOUVENIR', 15.00, 13650000.00, 27300000.00, 'RESERVED', 'Không gian trưng bày sáng, phù hợp quà tặng và sản phẩm địa phương. Trạng thái hiện tại: Đang giữ chỗ.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 1, 3),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-04', 'Gian lưu niệm 4', 'SOUVENIR', 16.00, 14200000.00, 28400000.00, 'MAINTENANCE', 'Không gian trưng bày sáng, phù hợp quà tặng và sản phẩm địa phương. Trạng thái hiện tại: Bảo trì.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 1, 4),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-05', 'Gian lưu niệm 5', 'SOUVENIR', 12.00, 14750000.00, 29500000.00, 'OCCUPIED', 'Không gian trưng bày sáng, phù hợp quà tặng và sản phẩm địa phương. Trạng thái hiện tại: Đang thuê.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 1, 5),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-06', 'Gian lưu niệm 6', 'SOUVENIR', 13.00, 15300000.00, 30600000.00, 'AVAILABLE', 'Không gian trưng bày sáng, phù hợp quà tặng và sản phẩm địa phương. Trạng thái hiện tại: Sẵn sàng.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 2, 1),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-07', 'Gian lưu niệm 7', 'SOUVENIR', 14.00, 15850000.00, 31700000.00, 'AVAILABLE', 'Không gian trưng bày sáng, phù hợp quà tặng và sản phẩm địa phương. Trạng thái hiện tại: Sẵn sàng.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 2, 2),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-08', 'Gian lưu niệm 8', 'SOUVENIR', 15.00, 16400000.00, 32800000.00, 'RESERVED', 'Không gian trưng bày sáng, phù hợp quà tặng và sản phẩm địa phương. Trạng thái hiện tại: Đang giữ chỗ.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 2, 3),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-09', 'Gian lưu niệm 9', 'SOUVENIR', 16.00, 16950000.00, 33900000.00, 'OCCUPIED', 'Không gian trưng bày sáng, phù hợp quà tặng và sản phẩm địa phương. Trạng thái hiện tại: Đang thuê.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 2, 4),
  ((SELECT id FROM areas WHERE code = 'C'), 'C-10', 'Gian lưu niệm 10', 'SOUVENIR', 12.00, 17500000.00, 35000000.00, 'AVAILABLE', 'Không gian trưng bày sáng, phù hợp quà tặng và sản phẩm địa phương. Trạng thái hiện tại: Sẵn sàng.', 'https://images.unsplash.com/photo-1512909006721-3d6018887383?auto=format&fit=crop&w=1200&q=80', 2, 5)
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
  updated_at = CURRENT_TIMESTAMP(6);

SELECT
  (SELECT COUNT(*) FROM app_users) AS total_users,
  (SELECT COUNT(*) FROM tenant_profiles) AS total_tenant_profiles,
  (SELECT COUNT(*) FROM areas) AS total_areas,
  (SELECT COUNT(*) FROM stalls) AS total_stalls,
  (SELECT COUNT(*) FROM stalls WHERE status = 'AVAILABLE') AS available_stalls;
