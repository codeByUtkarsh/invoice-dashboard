CREATE TABLE app_user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  role VARCHAR(10) NOT NULL
);
CREATE TABLE invoice (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  number VARCHAR(20) NOT NULL UNIQUE,
  customer VARCHAR(100) NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  issue_date DATE NOT NULL,
  due_date DATE NOT NULL,
  paid_date DATE,
  status VARCHAR(10) NOT NULL,
  version BIGINT NOT NULL
);
CREATE INDEX idx_invoice_status_due ON invoice (status, due_date);
CREATE TABLE audit_entry (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  invoice_id BIGINT NOT NULL,
  invoice_number VARCHAR(20) NOT NULL,
  action VARCHAR(10) NOT NULL,
  changed_by VARCHAR(50) NOT NULL,
  changed_at TIMESTAMP(6) NOT NULL,
  details VARCHAR(1000) NOT NULL,
  FOREIGN KEY (invoice_id) REFERENCES invoice (id)
);
