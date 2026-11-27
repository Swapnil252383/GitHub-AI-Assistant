-- Run this script in the Neon SQL Editor.
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS hstore;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

SELECT extname FROM pg_extension
WHERE extname IN ('vector', 'hstore', 'uuid-ossp');
