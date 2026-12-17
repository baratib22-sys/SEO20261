CREATE TABLE IF NOT EXISTS user_account (
    user_id        INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password       VARCHAR(100) NOT NULL,
    role           VARCHAR(20)  NOT NULL,
    account_status VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    locked_until   TIMESTAMP
);

CREATE TABLE IF NOT EXISTS project (
    project_id   INT AUTO_INCREMENT PRIMARY KEY,
    project_name VARCHAR(100) NOT NULL,
    description  VARCHAR(500),
    start_date   DATE,
    deadline     DATE,
    budget       DOUBLE,
    progress     DOUBLE DEFAULT 0,
    status       VARCHAR(20) DEFAULT 'Not Started'
);

ALTER TABLE user_account ADD COLUMN IF NOT EXISTS locked_until TIMESTAMP;
ALTER TABLE project ADD COLUMN IF NOT EXISTS description VARCHAR(500);

DROP TABLE IF EXISTS task;
DROP TABLE IF EXISTS report;
DROP TABLE IF EXISTS team_member;
