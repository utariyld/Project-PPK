-- Database initialization script for PostgreSQL
-- This script will be executed when the PostgreSQL container starts

-- Create database if not exists
-- (This is handled by POSTGRES_DB environment variable in docker-compose)

-- Create extensions if needed
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Grant permissions
GRANT ALL PRIVILEGES ON DATABASE ukm_ksr_logistics TO postgres;

-- Set timezone
SET timezone = 'Asia/Jakarta';