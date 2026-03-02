CREATE TABLE IF NOT EXISTS employees (
    employee_number VARCHAR(20) PRIMARY KEY,
    last_name VARCHAR(50),
    first_name VARCHAR(50),
    birthday DATE,
    address VARCHAR(200),
    phone_number VARCHAR(20),
    sss_number VARCHAR(20),
    philhealth_number VARCHAR(20),
    tin_number VARCHAR(20),
    pagibig_number VARCHAR(20),
    status VARCHAR(20),
    position VARCHAR(50),
    supervisor VARCHAR(100),
    basic_salary DECIMAL(10,2),
    rice_subsidy DECIMAL(10,2),
    phone_allowance DECIMAL(10,2),
    clothing_allowance DECIMAL(10,2),
    gross_semi_monthly DECIMAL(10,2),
    hourly_rate DECIMAL(10,2)
);

CREATE TABLE IF NOT EXISTS attendance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_number VARCHAR(20),
    date DATE,
    log_in TIME,
    log_out TIME,
    FOREIGN KEY (employee_number) REFERENCES employees(employee_number)
);

CREATE TABLE IF NOT EXISTS users (
    username VARCHAR(50) PRIMARY KEY,
    password_hash VARCHAR(64),
    role VARCHAR(20)
);

-- Leave Request Management Table
CREATE TABLE IF NOT EXISTS leave_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_number VARCHAR(50) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason VARCHAR(500) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    submitted_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reviewed_by VARCHAR(50),
    reviewed_date TIMESTAMP,
    FOREIGN KEY (employee_number) REFERENCES employees(employee_number)
);

CREATE INDEX IF NOT EXISTS idx_leave_employee ON leave_requests(employee_number);
CREATE INDEX IF NOT EXISTS idx_leave_status ON leave_requests(status);
);

CREATE TABLE IF NOT EXISTS leave_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_number VARCHAR(50) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason VARCHAR(500) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    submitted_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reviewed_by VARCHAR(50),
    reviewed_date TIMESTAMP,
    FOREIGN KEY (employee_number) REFERENCES employees(employee_number)
);

-- Optional: Create index for faster queries
CREATE INDEX IF NOT EXISTS idx_leave_employee ON leave_requests(employee_number);
CREATE INDEX IF NOT EXISTS idx_leave_status ON leave_requests(status);