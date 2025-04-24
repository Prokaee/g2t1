#!/bin/bash

if [ "$(id -u)" -eq 0 ]; then
    echo "Please do not run this script as root. Run as a regular user."
    exit 1
fi

# Step 1: Start the Docker container (if not already running)
echo "Starting the PostgreSQL container..."
sudo docker-compose up --build -d

# Step 2: Wait for the container to initialize
echo "Waiting for the PostgreSQL container to initialize..."
sleep 10

# Step 3: Connect to the container and run SQL commands for database creation and user grants
echo "Setting up the database and user privileges..."

sudo docker exec -it postgres-container psql -U groovetrailuser -d groovetraildb << EOF
-- Create the database (if not already created)
CREATE DATABASE IF NOT EXISTS groovetraildb;

-- Connect to the database
\c groovetraildb;

-- Grant privileges to the user
GRANT CONNECT ON DATABASE groovetraildb TO groovetrailuser;
GRANT CREATE ON DATABASE groovetraildb TO groovetrailuser;

-- Grant necessary schema privileges
GRANT USAGE ON SCHEMA public TO groovetrailuser;
GRANT CREATE ON SCHEMA public TO groovetrailuser;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO groovetrailuser;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO groovetrailuser;

-- Grant default privileges for future tables
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON TABLES TO groovetrailuser;

EOF

# Step 4: Output success message
echo "Database and user setup completed successfully!"

