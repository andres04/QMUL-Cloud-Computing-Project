-- Role-based access policies for the Cloud SQL database (bag-db)
--
-- The application should not connect as the postgres admin account, so
-- two restricted roles are created following the principle of least privilege:
--   ecommerce_app      - used by the Django application. It can read, insert,
--                        update and delete rows, but cannot drop tables or
--                        alter the schema.
--   ecommerce_readonly - for reporting and inspection only. It can read data
--                        but cannot modify anything, and has no access to the
--                        user accounts table where password hashes are stored.
--
-- Passwords below are placeholders. Real passwords are set directly on the
-- server and are never committed to the repository.

-- Application role
CREATE ROLE ecommerce_app LOGIN PASSWORD 'CHANGE_ME';
GRANT CONNECT ON DATABASE ecommerce_db TO ecommerce_app;
GRANT USAGE ON SCHEMA public TO ecommerce_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO ecommerce_app;
-- Required so new rows can be assigned auto-incrementing IDs
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO ecommerce_app;

-- Read-only role
CREATE ROLE ecommerce_readonly LOGIN PASSWORD 'CHANGE_ME';
GRANT CONNECT ON DATABASE ecommerce_db TO ecommerce_readonly;
GRANT USAGE ON SCHEMA public TO ecommerce_readonly;
GRANT SELECT ON ALL TABLES IN SCHEMA public TO ecommerce_readonly;
-- Remove access to user accounts so password hashes cannot be read
REVOKE SELECT ON accounts_user FROM ecommerce_readonly;