-- StageCraft Relational Database Schema (MySQL 8.0+)
-- Covers Primary Keys, Foreign Keys, CHECK constraints, and 1-to-Many / Many-to-Many relationships.

CREATE DATABASE IF NOT EXISTS stagecraft_db;
USE stagecraft_db;

CREATE TABLE IF NOT EXISTS productions (
    production_id VARCHAR(30) PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    genre VARCHAR(80) NOT NULL,
    description TEXT,
    estimated_budget DOUBLE NOT NULL CHECK (estimated_budget >= 0),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    director_id VARCHAR(30) NULL
);

CREATE TABLE IF NOT EXISTS actors (
    member_id VARCHAR(30) PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    contact_info VARCHAR(150) NOT NULL,
    base_compensation DOUBLE NOT NULL CHECK (base_compensation >= 0),
    character_name VARCHAR(120) NOT NULL,
    assigned_production_id VARCHAR(30) NULL,
    CONSTRAINT fk_actor_production
        FOREIGN KEY (assigned_production_id) REFERENCES productions(production_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS crew_members (
    member_id VARCHAR(30) PRIMARY KEY,
    role_type VARCHAR(30) NOT NULL,
    name VARCHAR(120) NOT NULL,
    contact_info VARCHAR(150) NOT NULL,
    base_compensation DOUBLE NOT NULL CHECK (base_compensation >= 0),
    department VARCHAR(80) NOT NULL,
    experience_years INT NOT NULL CHECK (experience_years >= 0),
    specialty VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS locations (
    location_id VARCHAR(30) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    address VARCHAR(255) NOT NULL,
    daily_rate DOUBLE NOT NULL CHECK (daily_rate >= 0),
    booked BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS equipment (
    equipment_id VARCHAR(30) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    category VARCHAR(80) NOT NULL,
    daily_rate DOUBLE NOT NULL CHECK (daily_rate >= 0),
    booked BOOLEAN NOT NULL DEFAULT FALSE,
    eq_condition VARCHAR(30) NOT NULL DEFAULT 'OPERATIONAL',
    next_maintenance_due DATE NULL
);

CREATE TABLE IF NOT EXISTS scenes (
    scene_id VARCHAR(30) PRIMARY KEY,
    scene_name VARCHAR(150) NOT NULL,
    production_id VARCHAR(30) NOT NULL,
    shooting_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    location_id VARCHAR(30) NULL,
    status VARCHAR(30) NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    deadline DATE NULL,
    CONSTRAINT fk_scene_production
        FOREIGN KEY (production_id) REFERENCES productions(production_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_scene_location
        FOREIGN KEY (location_id) REFERENCES locations(location_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS scene_equipment (
    scene_id VARCHAR(30) NOT NULL,
    equipment_id VARCHAR(30) NOT NULL,
    PRIMARY KEY (scene_id, equipment_id),
    CONSTRAINT fk_se_scene
        FOREIGN KEY (scene_id) REFERENCES scenes(scene_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_se_equipment
        FOREIGN KEY (equipment_id) REFERENCES equipment(equipment_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS expenses (
    expense_id VARCHAR(30) PRIMARY KEY,
    production_id VARCHAR(30) NOT NULL,
    category VARCHAR(100) NOT NULL,
    description TEXT,
    amount DOUBLE NOT NULL CHECK (amount > 0),
    expense_date DATE NOT NULL,
    CONSTRAINT fk_expense_production
        FOREIGN KEY (production_id) REFERENCES productions(production_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS crew_tasks (
    task_id VARCHAR(30) PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    assigned_crew_id VARCHAR(30) NOT NULL,
    production_id VARCHAR(30) NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    deadline DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    CONSTRAINT fk_task_crew
        FOREIGN KEY (assigned_crew_id) REFERENCES crew_members(member_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS maintenance_records (
    record_id VARCHAR(30) PRIMARY KEY,
    equipment_id VARCHAR(30) NOT NULL,
    maintenance_date DATE NOT NULL,
    repair_cost DOUBLE NOT NULL CHECK (repair_cost >= 0),
    description TEXT,
    CONSTRAINT fk_maint_equipment
        FOREIGN KEY (equipment_id) REFERENCES equipment(equipment_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS auditions (
    audition_id VARCHAR(30) PRIMARY KEY,
    candidate_name VARCHAR(120) NOT NULL,
    contact_info VARCHAR(150) NOT NULL,
    production_id VARCHAR(30) NULL,
    character_role VARCHAR(120) NOT NULL,
    audition_score DOUBLE NOT NULL DEFAULT 0.0,
    feedback TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'REGISTERED'
);

CREATE TABLE IF NOT EXISTS users (
    user_id VARCHAR(30) PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    username VARCHAR(60) NOT NULL UNIQUE,
    password_hash VARCHAR(128) NOT NULL,
    role VARCHAR(30) NOT NULL,
    linked_member_id VARCHAR(30) NULL
);
