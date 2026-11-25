CREATE USER evenuc_app WITH PASSWORD 'StudentVieApp';
GRANT ALL PRIVILEGES ON DATABASE evenuc TO evenuc_app;
GRANT ALL ON SCHEMA public TO evenuc_app;