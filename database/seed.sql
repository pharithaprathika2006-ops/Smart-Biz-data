-- ============================================================================
-- SmartBiz – Business Management & Analytics Platform
-- Sample Seed Data (smartbiz_db)
-- Sample demo password for seeded accounts: SmartBiz@123 (BCrypt cost 12)
-- Change all seeded credentials before any shared or production deployment.
-- ============================================================================

USE smartbiz_db;

INSERT INTO departments (id, code, name, description) VALUES
(1, 'ENG', 'Engineering', 'Software architecture, backend systems, and platform delivery'),
(2, 'SLS', 'Sales & Growth', 'Enterprise sales, pipeline management, and account growth'),
(3, 'OPS', 'Operations', 'Delivery management, customer onboarding, and PMO'),
(4, 'FIN', 'Finance', 'Financial planning, billing, and revenue operations');

INSERT INTO users (id, full_name, email, password_hash, role, is_active) VALUES
(1, 'Aarav Mehta', 'admin@smartbiz.local', '$2b$12$UMiRCchgvZMebWez.Q8dQuoIz8S1jhwzrjwihCFfkLNmp0vNt5WO.', 'ADMIN', 1),
(2, 'Priya Nair', 'manager@smartbiz.local', '$2b$12$UMiRCchgvZMebWez.Q8dQuoIz8S1jhwzrjwihCFfkLNmp0vNt5WO.', 'MANAGER', 1),
(3, 'Liam Carter', 'employee@smartbiz.local', '$2b$12$UMiRCchgvZMebWez.Q8dQuoIz8S1jhwzrjwihCFfkLNmp0vNt5WO.', 'EMPLOYEE', 1);

INSERT INTO employees (id, employee_code, user_id, department_id, full_name, email, phone, designation, joining_date, salary, status) VALUES
(1, 'EMP-1001', 1, 1, 'Aarav Mehta', 'admin@smartbiz.local', '+1-555-0101', 'Platform Administrator', '2024-01-15', 135000.00, 'ACTIVE'),
(2, 'EMP-1002', 2, 2, 'Priya Nair', 'manager@smartbiz.local', '+1-555-0102', 'Sales & Delivery Manager', '2024-03-10', 112000.00, 'ACTIVE'),
(3, 'EMP-1003', 3, 1, 'Liam Carter', 'employee@smartbiz.local', '+1-555-0103', 'Senior Full Stack Engineer', '2024-06-01', 98000.00, 'ACTIVE'),
(4, 'EMP-1004', NULL, 3, 'Sofia Alvarez', 'sofia.alvarez@smartbiz.local', '+1-555-0104', 'Operations Specialist', '2025-01-20', 78000.00, 'ACTIVE');

INSERT INTO customers (id, customer_code, customer_name, email, phone, company_name, address, customer_type, status, account_manager_id, created_at) VALUES
(1, 'CUST-2001', 'Elena Rostova', 'elena@northstar-logistics.example', '+1-555-0201', 'Northstar Logistics', '450 Harbor Ave, Seattle, WA', 'ENTERPRISE', 'ACTIVE', 2, '2026-06-15 10:00:00'),
(2, 'CUST-2002', 'Marcus Vance', 'mvance@greenleaf-retail.example', '+1-555-0202', 'Greenleaf Retail Group', '820 Oak St, Austin, TX', 'SMB', 'ACTIVE', 2, '2026-08-05 11:30:00'),
(3, 'CUST-2003', 'Hannah Kim', 'hannah@veritas-bio.example', '+1-555-0203', 'Veritas Biotech', '1200 Kendall Sq, Cambridge, MA', 'ENTERPRISE', 'ACTIVE', 2, '2026-10-12 09:15:00'),
(4, 'CUST-2004', 'Daniel Brooks', 'dbrooks@oakridge-studio.example', '+1-555-0204', 'Oakridge Design Studio', '75 Market St, Portland, OR', 'INDIVIDUAL', 'PROSPECT', 4, '2026-11-20 14:45:00');

INSERT INTO leads (id, lead_name, email, phone, company_name, source, status, priority, estimated_budget, engagement_score, budget_score, interest_score, total_score, follow_up_date, assigned_to_id, converted_customer_id, notes) VALUES
(1, 'Elena Rostova', 'elena@northstar-logistics.example', '+1-555-0201', 'Northstar Logistics', 'REFERRAL', 'CONVERTED', 'HIGH', 85000.00, 36, 32, 22, 90, '2026-06-10', 2, 1, 'Converted to Enterprise account'),
(2, 'Noah Sterling', 'noah@apex-manufacturing.example', '+1-555-0302', 'Apex Manufacturing', 'WEBSITE', 'QUALIFIED', 'URGENT', 120000.00, 35, 33, 21, 89, '2026-12-12', 2, NULL, 'Requested technical architecture review'),
(3, 'Clara Chen', 'clara@meridian-fin.example', '+1-555-0303', 'Meridian Financial', 'LINKEDIN', 'PROPOSAL', 'HIGH', 64000.00, 30, 28, 20, 78, '2026-12-14', 2, NULL, 'Proposal sent for Q1 rollout'),
(4, 'Omar Farooq', 'omar@horizon-energy.example', '+1-555-0304', 'Horizon Energy', 'CONFERENCE', 'CONTACTED', 'MEDIUM', 42000.00, 22, 20, 16, 58, '2026-12-16', 4, NULL, 'Initial discovery call completed'),
(5, 'Grace Patel', 'grace@cobalt-cloud.example', '+1-555-0305', 'Cobalt Cloud', 'WEBSITE', 'NEW', 'LOW', 18000.00, 12, 10, 12, 34, '2026-12-20', 4, NULL, 'Downloaded product brochure');

INSERT INTO lead_activities (lead_id, customer_id, performed_by_id, activity_type, subject, description, activity_date) VALUES
(1, 1, 2, 'DEMO', 'Enterprise Platform Walkthrough', 'Completed live workflow and reporting demo for Northstar leadership.', '2026-06-08 14:00:00'),
(2, NULL, 2, 'CALL', 'Technical Requirements Discovery', 'Confirmed MySQL & SSO integration scope.', '2026-12-02 10:30:00'),
(3, NULL, 2, 'EMAIL', 'Sent Annual Pricing Proposal', 'Shared 12-month enterprise seat proposal.', '2026-12-05 16:15:00'),
(NULL, 2, 2, 'MEETING', 'Q4 Business Review', 'Reviewed SLA metrics and expansion roadmap.', '2026-11-28 11:00:00');

INSERT INTO deals (id, deal_code, title, customer_id, lead_id, sales_rep_id, stage, deal_value, expected_close_date, closed_at, notes) VALUES
(1, 'DEAL-3001', 'Northstar Fleet ERP Rollout', 1, 1, 2, 'WON', 85000.00, '2026-07-01', '2026-06-28 15:00:00', 'Signed annual enterprise agreement'),
(2, 'DEAL-3002', 'Greenleaf Omnichannel Analytics', 2, NULL, 2, 'WON', 42500.00, '2026-09-15', '2026-09-14 17:30:00', 'Closed in Q3'),
(3, 'DEAL-3003', 'Veritas Lab Operations Suite', 3, NULL, 2, 'WON', 67000.00, '2026-11-10', '2026-11-08 12:00:00', 'Multi-department deployment'),
(4, 'DEAL-3004', 'Northstar Phase 2 Expansion', 1, NULL, 2, 'PROPOSAL', 54000.00, '2026-12-28', NULL, 'Pending procurement sign-off'),
(5, 'DEAL-3005', 'Oakridge Starter Package', 4, NULL, 4, 'LOST', 12000.00, '2026-11-30', '2026-11-29 09:00:00', 'Deferred to next fiscal year');

INSERT INTO projects (id, project_code, name, description, customer_id, manager_id, start_date, end_date, budget, completion_percentage, status) VALUES
(1, 'PROJ-4001', 'Northstar ERP Integration', 'End-to-end CRM and billing integration for Northstar Logistics.', 1, 2, '2026-07-05', '2026-12-30', 65000.00, 67, 'IN_PROGRESS'),
(2, 'PROJ-4002', 'Greenleaf Analytics Portal', 'Executive BI dashboards and automated monthly reporting.', 2, 2, '2026-09-20', '2026-11-25', 32000.00, 100, 'COMPLETED'),
(3, 'PROJ-4003', 'Veritas Compliance Workflow', 'Task automation and audit logging deployment.', 3, 1, '2026-11-15', '2027-02-15', 48000.00, 33, 'IN_PROGRESS');

INSERT INTO project_members (project_id, employee_id, project_role) VALUES
(1, 2, 'PROJECT_MANAGER'),
(1, 3, 'LEAD_ENGINEER'),
(2, 3, 'ENGINEER'),
(3, 3, 'LEAD_ENGINEER'),
(3, 4, 'OPERATIONS_ANALYST');

INSERT INTO tasks (id, task_code, title, description, project_id, assigned_to_id, created_by_id, status, priority, due_date, completed_at) VALUES
(1, 'TASK-5001', 'Configure Customer Sync API', 'Implement paginated customer synchronization endpoints.', 1, 3, 2, 'COMPLETED', 'HIGH', '2026-10-15', '2026-10-14 16:00:00'),
(2, 'TASK-5002', 'Validate Revenue Reconciliation', 'Verify WON-only deal recognition logic across reporting views.', 1, 3, 2, 'COMPLETED', 'HIGH', '2026-11-10', '2026-11-09 14:20:00'),
(3, 'TASK-5003', 'Finalize UAT Sign-off Checklist', 'Prepare acceptance test scenarios with client team.', 1, 3, 2, 'IN_PROGRESS', 'URGENT', '2026-12-05', NULL),
(4, 'TASK-5004', 'Deploy BI Export Templates', 'Deliver PDF and XLSX executive templates.', 2, 3, 2, 'COMPLETED', 'MEDIUM', '2026-11-20', '2026-11-19 11:00:00'),
(5, 'TASK-5005', 'Audit Log Retention Policy', 'Configure admin-only audit log query indexes.', 3, 3, 1, 'TODO', 'HIGH', '2026-12-11', NULL),
(6, 'TASK-5006', 'Stakeholder Onboarding Workshop', 'Run training session for Veritas managers.', 3, 4, 1, 'REVIEW', 'MEDIUM', '2026-12-18', NULL);

INSERT INTO notifications (recipient_user_id, title, message, type, reference_module, reference_id, is_read) VALUES
(3, 'New Task Assigned: Audit Log Retention Policy', 'Task TASK-5005 in project Veritas Compliance Workflow is due on 2026-12-11.', 'TASK_ASSIGNED', 'TASK', 5, 0),
(3, 'Task Overdue: Finalize UAT Sign-off Checklist', 'Task TASK-5003 was due on 2026-12-05.', 'TASK_OVERDUE', 'TASK', 3, 0),
(2, 'Deal Closed WON: Veritas Lab Operations Suite', 'Deal DEAL-3003 ($67,000.00) was marked as WON.', 'DEAL_STATUS_CHANGED', 'DEAL', 3, 1);

INSERT INTO audit_logs (actor_user_id, actor_email, action_type, module_name, record_id, description) VALUES
(1, 'admin@smartbiz.local', 'CREATE', 'PROJECT', 3, 'Created project Veritas Compliance Workflow'),
(2, 'manager@smartbiz.local', 'CONVERT', 'LEAD', 1, 'Converted lead Elena Rostova to customer CUST-2001'),
(2, 'manager@smartbiz.local', 'UPDATE', 'DEAL', 3, 'Updated deal Veritas Lab Operations Suite (stage: WON)');
