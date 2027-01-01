-- Creates the local development database. Run once:
--   sudo -u postgres psql < setup-database.sql
-- The password matches db.password in pom.xml and is for development only.
create role "faces_starter" login password 'faces_starter';
create database "faces_starter" owner "faces_starter";
