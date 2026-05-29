-- Sparrow SQLite Schema

CREATE TABLE IF NOT EXISTS channel_info (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  project_code VARCHAR(50) NOT NULL,
  code VARCHAR(50) NOT NULL,
  name VARCHAR(255) NOT NULL,
  description VARCHAR(255),
  package_pre VARCHAR(255) NOT NULL,
  params TEXT,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE(project_code, code)
);

CREATE TABLE IF NOT EXISTS config (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  name VARCHAR(100) NOT NULL,
  value TEXT,
  is_public INTEGER NOT NULL DEFAULT 0,
  UNIQUE(name)
);

CREATE TABLE IF NOT EXISTS package_record (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  project_code VARCHAR(32) NOT NULL,
  version VARCHAR(50) NOT NULL,
  new_url VARCHAR(255) NOT NULL,
  channel_code VARCHAR(50) NOT NULL,
  params TEXT,
  update_time DATETIME,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE(project_code, channel_code, version)
);

CREATE TABLE IF NOT EXISTS project_info (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  project_code VARCHAR(50) NOT NULL,
  project_name VARCHAR(100) NOT NULL,
  description VARCHAR(255),
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  package_pre VARCHAR(255) NOT NULL,
  UNIQUE(project_code)
);

CREATE TABLE IF NOT EXISTS "user" (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  username VARCHAR(50) NOT NULL,
  password VARCHAR(100) NOT NULL,
  salt VARCHAR(20) NOT NULL,
  email VARCHAR(100),
  role VARCHAR(20) NOT NULL DEFAULT 'USER',
  status INTEGER NOT NULL DEFAULT 1,
  api_key VARCHAR(50),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE(username),
  UNIQUE(email)
);

-- Default admin user: root / Root@123.
INSERT OR IGNORE INTO "user" (id, username, password, salt, role, status)
VALUES (1, 'root', 'cf3e52f50fd210b5a5c62032d2cbb007', 'sparrow2024default', 'ADMIN', 1);
