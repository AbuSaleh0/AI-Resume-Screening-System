-- ============================================
-- AI Resume Screening System - Database Schema
-- Database: SQLite
-- ============================================

-- Table: candidates
-- Stores uploaded candidate information
CREATE TABLE IF NOT EXISTS candidates (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    resume_text TEXT
);

-- Table: jobs
-- Stores job descriptions entered by the user
CREATE TABLE IF NOT EXISTS jobs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT,
    description TEXT NOT NULL
);

-- Table: results
-- Stores matching results between candidates and jobs
CREATE TABLE IF NOT EXISTS results (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    candidate_id INTEGER NOT NULL,
    job_id INTEGER NOT NULL,
    score REAL DEFAULT 0.0,
    matched_keywords TEXT,
    FOREIGN KEY (candidate_id) REFERENCES candidates(id),
    FOREIGN KEY (job_id) REFERENCES jobs(id)
);
