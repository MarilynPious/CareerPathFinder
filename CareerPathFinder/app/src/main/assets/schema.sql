-- Database schema for Career Path Finder
CREATE TABLE jobs (
    _id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT,
    qualifications TEXT,
    required_skills TEXT,
    courses TEXT
);

CREATE TABLE user_profiles (
    _id INTEGER PRIMARY KEY AUTOINCREMENT,
    skills TEXT,
    created_at INTEGER
);

CREATE TABLE job_suggestions (
    _id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_profile_id INTEGER,
    job_id INTEGER,
    match_percentage REAL,
    missing_skills TEXT
);
