
Write-Host "Starting the PostgreSQL container..."
docker compose up --build -d

Write-Host "Waiting for the PostgreSQL container to initialize..."
Start-Sleep -Seconds 10

Write-Host "Setting up the database and user privileges..."

$psqlCmd = @"
CREATE DATABASE groovetraildb;
\c groovetraildb;
GRANT CONNECT ON DATABASE groovetraildb TO groovetrailuser;
GRANT CREATE ON DATABASE groovetraildb TO groovetrailuser;
GRANT USAGE ON SCHEMA public TO groovetrailuser;
GRANT CREATE ON SCHEMA public TO groovetrailuser;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO groovetrailuser;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO groovetrailuser;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON TABLES TO groovetrailuser;
"@

docker exec -i postgres-container psql -U groovetrailuser -d groovetraildb -c "$psqlCmd"

Write-Host "Database and user setup completed successfully!"
