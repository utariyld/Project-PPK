-- Database initialization script for MySQL
-- This script will be executed when the MySQL container starts

-- Create database if not exists
-- (This is handled by MYSQL_DATABASE environment variable in docker-compose)

-- Create user if not exists and grant permissions
CREATE USER IF NOT EXISTS 'ukm_ksr_user'@'%' IDENTIFIED BY 'password';
GRANT ALL PRIVILEGES ON ukm_ksr_logistics.* TO 'ukm_ksr_user'@'%';
GRANT ALL PRIVILEGES ON ukm_ksr_logistics.* TO 'root'@'%';

-- Set timezone
SET time_zone = '+07:00';

-- Flush privileges to ensure changes take effect
FLUSH PRIVILEGES;