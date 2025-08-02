-- ユーザーテーブル
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    birth_date DATE NOT NULL,
    address TEXT NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(20) DEFAULT 'USER',
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 確定申告書テーブル
CREATE TABLE tax_returns (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    tax_year INTEGER NOT NULL,
    filing_status VARCHAR(20) NOT NULL, -- SINGLE, MARRIED, HEAD_OF_HOUSEHOLD
    total_income DECIMAL(15,2) DEFAULT 0,
    total_deductions DECIMAL(15,2) DEFAULT 0,
    taxable_income DECIMAL(15,2) DEFAULT 0,
    tax_amount DECIMAL(15,2) DEFAULT 0,
    refund_amount DECIMAL(15,2) DEFAULT 0,
    status VARCHAR(20) DEFAULT 'DRAFT', -- DRAFT, SUBMITTED, APPROVED, REJECTED
    submitted_at TIMESTAMP,
    approved_at TIMESTAMP,
    approved_by BIGINT REFERENCES users(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 収入テーブル
CREATE TABLE incomes (
    id BIGSERIAL PRIMARY KEY,
    tax_return_id BIGINT REFERENCES tax_returns(id) ON DELETE CASCADE,
    income_type VARCHAR(50) NOT NULL, -- SALARY, BUSINESS, RENTAL, INTEREST, etc.
    amount DECIMAL(15,2) NOT NULL,
    description TEXT,
    source VARCHAR(100),
    payment_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 控除テーブル
CREATE TABLE deductions (
    id BIGSERIAL PRIMARY KEY,
    tax_return_id BIGINT REFERENCES tax_returns(id) ON DELETE CASCADE,
    deduction_type VARCHAR(50) NOT NULL, -- MEDICAL, SOCIAL_INSURANCE, LIFE_INSURANCE, etc.
    amount DECIMAL(15,2) NOT NULL,
    description TEXT,
    document_path VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 扶養家族テーブル
CREATE TABLE dependents (
    id BIGSERIAL PRIMARY KEY,
    tax_return_id BIGINT REFERENCES tax_returns(id) ON DELETE CASCADE,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    relationship VARCHAR(20) NOT NULL, -- SPOUSE, CHILD, PARENT, etc.
    birth_date DATE NOT NULL,
    is_student BOOLEAN DEFAULT false,
    is_disabled BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 添付書類テーブル
CREATE TABLE attachments (
    id BIGSERIAL PRIMARY KEY,
    tax_return_id BIGINT REFERENCES tax_returns(id) ON DELETE CASCADE,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_type VARCHAR(50) NOT NULL,
    file_size BIGINT NOT NULL,
    description TEXT,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 申告履歴テーブル
CREATE TABLE tax_return_history (
    id BIGSERIAL PRIMARY KEY,
    tax_return_id BIGINT REFERENCES tax_returns(id) ON DELETE CASCADE,
    action VARCHAR(50) NOT NULL, -- CREATED, UPDATED, SUBMITTED, APPROVED, REJECTED
    performed_by BIGINT REFERENCES users(id),
    description TEXT,
    performed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 通知テーブル
CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(20) NOT NULL, -- INFO, WARNING, ERROR, SUCCESS
    is_read BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- インデックス作成
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_tax_returns_user_id ON tax_returns(user_id);
CREATE INDEX idx_tax_returns_tax_year ON tax_returns(tax_year);
CREATE INDEX idx_tax_returns_status ON tax_returns(status);
CREATE INDEX idx_incomes_tax_return_id ON incomes(tax_return_id);
CREATE INDEX idx_deductions_tax_return_id ON deductions(tax_return_id);
CREATE INDEX idx_dependents_tax_return_id ON dependents(tax_return_id);
CREATE INDEX idx_attachments_tax_return_id ON attachments(tax_return_id);
CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_notifications_is_read ON notifications(is_read);

-- 管理者ユーザーの作成
INSERT INTO users (username, email, password_hash, first_name, last_name, birth_date, address, role)
VALUES (
    'admin',
    'admin@taxreturn.com',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', -- password: admin123
    'システム',
    '管理者',
    '1990-01-01',
    '東京都千代田区1-1-1',
    'ADMIN'
); 