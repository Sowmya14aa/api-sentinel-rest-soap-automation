-- API Sentinel MySQL 8 Schema
-- Reference DDL matching JPA entities in app/

CREATE DATABASE IF NOT EXISTS api_sentinel
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE api_sentinel;

CREATE TABLE IF NOT EXISTS user_accounts (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    email         VARCHAR(120) NOT NULL UNIQUE,
    full_name     VARCHAR(100) NOT NULL,
    password_hash VARCHAR(120) NOT NULL,
    role          ENUM('ADMIN', 'USER') NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS departments (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    code       VARCHAR(20) NOT NULL UNIQUE,
    name       VARCHAR(100) NOT NULL UNIQUE,
    location   VARCHAR(120),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS employees (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name    VARCHAR(50) NOT NULL,
    last_name     VARCHAR(50) NOT NULL,
    email         VARCHAR(120) NOT NULL UNIQUE,
    phone         VARCHAR(20) NOT NULL,
    job_title     VARCHAR(80) NOT NULL,
    salary        DECIMAL(12, 2) NOT NULL CHECK (salary > 0),
    hire_date     DATE NOT NULL,
    status        ENUM('ACTIVE', 'ON_LEAVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    department_id BIGINT NOT NULL,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_employees_department
        FOREIGN KEY (department_id) REFERENCES departments(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_employees_department (department_id),
    INDEX idx_employees_status (status)
);
