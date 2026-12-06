#!/bin/bash
# setup_local.sh
# Tailored for Ubuntu Linux environment

echo "Starting PostgreSQL installation and setup for VanguardERP..."

# Update package lists
sudo apt-get update

# Install PostgreSQL
sudo apt-get install -y postgresql postgresql-contrib

# Start and enable PostgreSQL service
sudo systemctl start postgresql
sudo systemctl enable postgresql

# Switch to postgres user and run SQL commands
sudo -u postgres psql <<EOF
-- Create the role with password
CREATE ROLE vanguard_admin WITH LOGIN PASSWORD 'vanguard_secure_pwd';
-- Grant superuser to allow it to create schemas easily (or give explicit privileges)
ALTER ROLE vanguard_admin CREATEDB CREATEROLE SUPERUSER;

-- Create the database
CREATE DATABASE vanguard_erp OWNER vanguard_admin;
EOF

echo "Connecting to vanguard_erp to configure public schema..."

# Connect to the new DB to create the public.tenants table
sudo -u postgres psql -d vanguard_erp <<EOF
-- Ensure public schema exists
CREATE SCHEMA IF NOT EXISTS public;
-- Set ownership of public schema
ALTER SCHEMA public OWNER TO vanguard_admin;

-- Create the master tenants table in the public schema
CREATE TABLE IF NOT EXISTS public.tenants (
    tenant_id VARCHAR(50) PRIMARY KEY,
    company_name VARCHAR(100) NOT NULL,
    admin_email VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- Ensure vanguard_admin has all privileges
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO vanguard_admin;
EOF

echo "Setup complete! Database 'vanguard_erp' is ready on localhost:5432 with user 'vanguard_admin'"
