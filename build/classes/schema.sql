CREATE TABLE IF NOT EXISTS user_account (
    user_id        INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password       VARCHAR(100) NOT NULL,
    role           VARCHAR(20)  NOT NULL,
    account_status VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE IF NOT EXISTS team_member (
    member_id INT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(100) NOT NULL,
    email     VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS project (
    project_id   INT AUTO_INCREMENT PRIMARY KEY,
    project_name VARCHAR(100) NOT NULL,
    start_date   DATE,
    deadline     DATE,
    budget       DOUBLE,
    progress     DOUBLE DEFAULT 0,
    status       VARCHAR(20) DEFAULT 'Not Started'
);

CREATE TABLE IF NOT EXISTS task (
    task_id    INT AUTO_INCREMENT PRIMARY KEY,
    title      VARCHAR(100) NOT NULL,
    priority   VARCHAR(20),
    due_date   DATE,
    status     VARCHAR(20) DEFAULT 'To Do',
    project_id INT REFERENCES project(project_id),
    member_id  INT REFERENCES team_member(member_id)
);

CREATE TABLE IF NOT EXISTS report (
    report_id   INT AUTO_INCREMENT PRIMARY KEY,
    report_type VARCHAR(30),
    date_range  VARCHAR(50),
    content     CLOB
);
