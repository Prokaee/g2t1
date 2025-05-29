-- init.sql
DO
$$
BEGIN
   IF NOT EXISTS (
      SELECT FROM pg_database WHERE datname = 'groovetraildb'
   ) THEN
      CREATE DATABASE groovetraildb;
END IF;
END
$$;

\c groovetraildb;

GRANT CONNECT ON DATABASE groovetraildb TO groovetrailuser;
GRANT CREATE ON DATABASE groovetraildb TO groovetrailuser;

GRANT USAGE ON SCHEMA public TO groovetrailuser;
GRANT CREATE ON SCHEMA public TO groovetrailuser;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO groovetrailuser;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO groovetrailuser;

ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON TABLES TO groovetrailuser;