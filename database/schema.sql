-- ============================================================================
-- SmartBiz – Business Management & Analytics Platform
-- Phase 1: Normalized MySQL 8 Database Schema (smartbiz_db)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS smartbiz_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE smartbiz_db;

-- ----------------------------------------------------------------------------
-- 1. USERS (Authentication & Role-Based Access Control)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(150) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role ENUM('ADMIN', 'MANAGER', 'EMPLOYEE') NOT NULL DEFAULT 'EMPLOYEE',
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  reset_token VARCHAR(255) NULL,
  reset_token_expires_at DATETIME NULL,
  last_login_at DATETIME NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_users_email UNIQUE (email),
  INDEX idx_users_role (role),
  INDEX idx_users_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. DEPARTMENTS
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS departments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(20) NOT NULL,
  name VARCHAR(100) NOT NULL,
  description TEXT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_departments_code UNIQUE (code),
  CONSTRAINT uq_departments_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. EMPLOYEES
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS employees (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  employee_code VARCHAR(30) NOT NULL,
  user_id BIGINT NULL,
  department_id BIGINT NOT NULL,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(150) NOT NULL,
  phone VARCHAR(30) NOT NULL,
  designation VARCHAR(100) NOT NULL,
  joining_date DATE NOT NULL,
  salary DECIMAL(12, 2) NOT NULL,
  status ENUM('ACTIVE', 'ON_LEAVE', 'TERMINATED') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_employees_code UNIQUE (employee_code),
  CONSTRAINT uq_employees_email UNIQUE (email),
  CONSTRAINT uq_employees_user UNIQUE (user_id),
  CONSTRAINT chk_employees_salary CHECK (salary >= 0),
  CONSTRAINT fk_employees_user FOREIGN KEY (user_id)
    REFERENCES users(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_employees_department FOREIGN KEY (department_id)
    REFERENCES departments(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  INDEX idx_employees_department (department_id),
  INDEX idx_employees_status (status),
  INDEX idx_employees_name (full_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. CUSTOMERS (CRM)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customers (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  customer_code VARCHAR(30) NOT NULL,
  customer_name VARCHAR(120) NOT NULL,
  email VARCHAR(150) NOT NULL,
  phone VARCHAR(30) NOT NULL,
  company_name VARCHAR(150) NULL,
  address VARCHAR(255) NULL,
  customer_type ENUM('INDIVIDUAL', 'SMB', 'ENTERPRISE') NOT NULL DEFAULT 'SMB',
  status ENUM('ACTIVE', 'INACTIVE', 'PROSPECT') NOT NULL DEFAULT 'ACTIVE',
  account_manager_id BIGINT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_customers_code UNIQUE (customer_code),
  CONSTRAINT uq_customers_email UNIQUE (email),
  CONSTRAINT fk_customers_account_manager FOREIGN KEY (account_manager_id)
    REFERENCES employees(id) ON DELETE SET NULL ON UPDATE CASCADE,
  INDEX idx_customers_status (status),
  INDEX idx_customers_type (customer_type),
  INDEX idx_customers_company (company_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. LEADS (Lead Management & Scoring)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS leads (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  lead_name VARCHAR(120) NOT NULL,
  email VARCHAR(150) NOT NULL,
  phone VARCHAR(30) NULL,
  company_name VARCHAR(150) NULL,
  source VARCHAR(80) NOT NULL DEFAULT 'WEBSITE',
  status ENUM('NEW', 'CONTACTED', 'QUALIFIED', 'PROPOSAL', 'CONVERTED', 'LOST') NOT NULL DEFAULT 'NEW',
  priority ENUM('LOW', 'MEDIUM', 'HIGH', 'URGENT') NOT NULL DEFAULT 'MEDIUM',
  estimated_budget DECIMAL(14, 2) NULL,
  engagement_score INT NOT NULL DEFAULT 0,
  budget_score INT NOT NULL DEFAULT 0,
  interest_score INT NOT NULL DEFAULT 0,
  total_score INT NOT NULL DEFAULT 0,
  follow_up_date DATE NULL,
  assigned_to_id BIGINT NULL,
  converted_customer_id BIGINT NULL,
  notes TEXT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT chk_leads_engagement CHECK (engagement_score BETWEEN 0 AND 40),
  CONSTRAINT chk_leads_budget CHECK (budget_score BETWEEN 0 AND 35),
  CONSTRAINT chk_leads_interest CHECK (interest_score BETWEEN 0 AND 25),
  CONSTRAINT chk_leads_total CHECK (total_score BETWEEN 0 AND 100),
  CONSTRAINT fk_leads_assigned_to FOREIGN KEY (assigned_to_id)
    REFERENCES employees(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_leads_converted_customer FOREIGN KEY (converted_customer_id)
    REFERENCES customers(id) ON DELETE SET NULL ON UPDATE CASCADE,
  INDEX idx_leads_status (status),
  INDEX idx_leads_priority (priority),
  INDEX idx_leads_assigned (assigned_to_id),
  INDEX idx_leads_followup (follow_up_date),
  INDEX idx_leads_score (total_score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 6. LEAD ACTIVITIES (Lead Follow-Ups & Customer Interaction History)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS lead_activities (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  lead_id BIGINT NULL,
  customer_id BIGINT NULL,
  performed_by_id BIGINT NULL,
  activity_type ENUM('CALL', 'EMAIL', 'MEETING', 'DEMO', 'FOLLOW_UP', 'NOTE') NOT NULL,
  subject VARCHAR(150) NOT NULL,
  description TEXT NULL,
  activity_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_lead_activities_lead FOREIGN KEY (lead_id)
    REFERENCES leads(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_lead_activities_customer FOREIGN KEY (customer_id)
    REFERENCES customers(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_lead_activities_employee FOREIGN KEY (performed_by_id)
    REFERENCES employees(id) ON DELETE SET NULL ON UPDATE CASCADE,
  INDEX idx_lead_activities_lead (lead_id),
  INDEX idx_lead_activities_customer (customer_id),
  INDEX idx_lead_activities_date (activity_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 7. DEALS (Sales & Revenue Pipeline)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS deals (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  deal_code VARCHAR(30) NOT NULL,
  title VARCHAR(150) NOT NULL,
  customer_id BIGINT NOT NULL,
  lead_id BIGINT NULL,
  sales_rep_id BIGINT NOT NULL,
  stage ENUM('NEW', 'NEGOTIATION', 'PROPOSAL', 'WON', 'LOST') NOT NULL DEFAULT 'NEW',
  deal_value DECIMAL(14, 2) NOT NULL,
  expected_close_date DATE NULL,
  closed_at DATETIME NULL,
  notes TEXT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_deals_code UNIQUE (deal_code),
  CONSTRAINT chk_deals_value CHECK (deal_value >= 0),
  CONSTRAINT fk_deals_customer FOREIGN KEY (customer_id)
    REFERENCES customers(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_deals_lead FOREIGN KEY (lead_id)
    REFERENCES leads(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_deals_sales_rep FOREIGN KEY (sales_rep_id)
    REFERENCES employees(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  INDEX idx_deals_stage (stage),
  INDEX idx_deals_customer (customer_id),
  INDEX idx_deals_sales_rep (sales_rep_id),
  INDEX idx_deals_closed_at (closed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 8. PROJECTS
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS projects (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  project_code VARCHAR(30) NOT NULL,
  name VARCHAR(150) NOT NULL,
  description TEXT NULL,
  customer_id BIGINT NULL,
  manager_id BIGINT NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE NULL,
  budget DECIMAL(14, 2) NULL,
  completion_percentage INT NOT NULL DEFAULT 0,
  status ENUM('PLANNED', 'IN_PROGRESS', 'ON_HOLD', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'PLANNED',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_projects_code UNIQUE (project_code),
  CONSTRAINT chk_projects_completion CHECK (completion_percentage BETWEEN 0 AND 100),
  CONSTRAINT chk_projects_budget CHECK (budget IS NULL OR budget >= 0),
  CONSTRAINT fk_projects_customer FOREIGN KEY (customer_id)
    REFERENCES customers(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_projects_manager FOREIGN KEY (manager_id)
    REFERENCES employees(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  INDEX idx_projects_status (status),
  INDEX idx_projects_manager (manager_id),
  INDEX idx_projects_dates (start_date, end_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 9. PROJECT MEMBERS (Many-to-Many Join between Projects & Employees)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS project_members (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  project_id BIGINT NOT NULL,
  employee_id BIGINT NOT NULL,
  project_role VARCHAR(80) NOT NULL DEFAULT 'MEMBER',
  assigned_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_project_members_pair UNIQUE (project_id, employee_id),
  CONSTRAINT fk_project_members_project FOREIGN KEY (project_id)
    REFERENCES projects(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_project_members_employee FOREIGN KEY (employee_id)
    REFERENCES employees(id) ON DELETE CASCADE ON UPDATE CASCADE,
  INDEX idx_project_members_employee (employee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 10. TASKS
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tasks (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  task_code VARCHAR(30) NOT NULL,
  title VARCHAR(180) NOT NULL,
  description TEXT NULL,
  project_id BIGINT NOT NULL,
  assigned_to_id BIGINT NOT NULL,
  created_by_id BIGINT NULL,
  status ENUM('TODO', 'IN_PROGRESS', 'REVIEW', 'COMPLETED') NOT NULL DEFAULT 'TODO',
  priority ENUM('LOW', 'MEDIUM', 'HIGH', 'URGENT') NOT NULL DEFAULT 'MEDIUM',
  due_date DATE NOT NULL,
  completed_at DATETIME NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_tasks_code UNIQUE (task_code),
  CONSTRAINT fk_tasks_project FOREIGN KEY (project_id)
    REFERENCES projects(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_tasks_assigned_to FOREIGN KEY (assigned_to_id)
    REFERENCES employees(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_tasks_created_by FOREIGN KEY (created_by_id)
    REFERENCES users(id) ON DELETE SET NULL ON UPDATE CASCADE,
  INDEX idx_tasks_project (project_id),
  INDEX idx_tasks_assigned_to (assigned_to_id),
  INDEX idx_tasks_status (status),
  INDEX idx_tasks_priority (priority),
  INDEX idx_tasks_due_date (due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 11. NOTIFICATIONS
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS notifications (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  recipient_user_id BIGINT NOT NULL,
  title VARCHAR(150) NOT NULL,
  message TEXT NOT NULL,
  type ENUM(
    'TASK_ASSIGNED',
    'DEADLINE_APPROACHING',
    'TASK_OVERDUE',
    'LEAD_ASSIGNED',
    'PROJECT_UPDATED',
    'DEAL_STATUS_CHANGED',
    'SYSTEM'
  ) NOT NULL,
  reference_module VARCHAR(50) NULL,
  reference_id BIGINT NULL,
  is_read TINYINT(1) NOT NULL DEFAULT 0,
  read_at DATETIME NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_notifications_user FOREIGN KEY (recipient_user_id)
    REFERENCES users(id) ON DELETE CASCADE ON UPDATE CASCADE,
  INDEX idx_notifications_recipient_read (recipient_user_id, is_read),
  INDEX idx_notifications_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 12. AUDIT LOGS
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS audit_logs (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  actor_user_id BIGINT NULL,
  actor_email VARCHAR(150) NOT NULL,
  action_type VARCHAR(50) NOT NULL,
  module_name VARCHAR(60) NOT NULL,
  record_id BIGINT NULL,
  description TEXT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_audit_logs_actor FOREIGN KEY (actor_user_id)
    REFERENCES users(id) ON DELETE SET NULL ON UPDATE CASCADE,
  INDEX idx_audit_logs_actor (actor_user_id),
  INDEX idx_audit_logs_module (module_name),
  INDEX idx_audit_logs_action (action_type),
  INDEX idx_audit_logs_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
