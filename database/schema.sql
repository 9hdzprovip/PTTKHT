-- Schema tham khảo PostgreSQL. Ứng dụng mặc định tự tạo/cập nhật bảng bằng Hibernate.
CREATE TABLE IF NOT EXISTS departments (
  id BIGSERIAL PRIMARY KEY,
  department_name VARCHAR(120) NOT NULL UNIQUE,
  description VARCHAR(500),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS positions (
  id BIGSERIAL PRIMARY KEY,
  position_name VARCHAR(120) NOT NULL UNIQUE,
  allowance NUMERIC(15,2) NOT NULL DEFAULT 0,
  salary_coefficient NUMERIC(6,2) NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS employees (
  id BIGSERIAL PRIMARY KEY,
  employee_code VARCHAR(20) NOT NULL UNIQUE,
  full_name VARCHAR(120) NOT NULL,
  gender VARCHAR(10), birth_date DATE, phone VARCHAR(20) UNIQUE,
  email VARCHAR(120) NOT NULL UNIQUE,
  department_id BIGINT REFERENCES departments(id),
  position_id BIGINT REFERENCES positions(id),
  base_salary NUMERIC(15,2) NOT NULL DEFAULT 0,
  hire_date DATE NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  avatar_url VARCHAR(500), created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS user_accounts (
  id BIGSERIAL PRIMARY KEY,
  username VARCHAR(80) NOT NULL UNIQUE,
  email VARCHAR(120) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL,
  employee_id BIGINT UNIQUE REFERENCES employees(id),
  enabled BOOLEAN NOT NULL DEFAULT TRUE,
  last_login_at TIMESTAMP,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS leave_requests (
  id BIGSERIAL PRIMARY KEY,
  employee_id BIGINT NOT NULL REFERENCES employees(id),
  start_date DATE NOT NULL, end_date DATE NOT NULL,
  leave_type VARCHAR(30) NOT NULL, reason VARCHAR(1000) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  approved_by BIGINT REFERENCES user_accounts(id), approved_at TIMESTAMP,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CHECK(end_date >= start_date)
);
CREATE TABLE IF NOT EXISTS attendance_monthly (
  id BIGSERIAL PRIMARY KEY,
  employee_id BIGINT NOT NULL REFERENCES employees(id),
  month INT NOT NULL CHECK(month BETWEEN 1 AND 12), year INT NOT NULL,
  standard_working_days INT NOT NULL DEFAULT 22,
  working_days INT NOT NULL DEFAULT 0, leave_days INT NOT NULL DEFAULT 0,
  absent_days INT NOT NULL DEFAULT 0, overtime_hours NUMERIC(8,2) NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE(employee_id,month,year)
);
CREATE TABLE IF NOT EXISTS bonus_penalties (
  id BIGSERIAL PRIMARY KEY,
  employee_id BIGINT NOT NULL REFERENCES employees(id),
  month INT NOT NULL CHECK(month BETWEEN 1 AND 12), year INT NOT NULL,
  type VARCHAR(20) NOT NULL, amount NUMERIC(15,2) NOT NULL CHECK(amount>0),
  reason VARCHAR(500) NOT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS salary_monthly (
  id BIGSERIAL PRIMARY KEY,
  employee_id BIGINT NOT NULL REFERENCES employees(id),
  month INT NOT NULL CHECK(month BETWEEN 1 AND 12), year INT NOT NULL,
  base_salary NUMERIC(15,2) NOT NULL, allowance NUMERIC(15,2) NOT NULL,
  bonus_total NUMERIC(15,2) NOT NULL, penalty_total NUMERIC(15,2) NOT NULL,
  overtime_salary NUMERIC(15,2) NOT NULL, working_salary NUMERIC(15,2) NOT NULL,
  final_salary NUMERIC(15,2) NOT NULL, calculated_at TIMESTAMP NOT NULL,
  UNIQUE(employee_id,month,year)
);
CREATE TABLE IF NOT EXISTS activity_logs (
  id BIGSERIAL PRIMARY KEY, user_id BIGINT, username VARCHAR(255),
  module VARCHAR(80) NOT NULL, action VARCHAR(40) NOT NULL,
  description VARCHAR(1500) NOT NULL, month INT, year INT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
