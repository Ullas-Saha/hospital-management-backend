#!/bin/bash
set -e

psql -v ON_ERROR_STOP=1 --username "postgres" --dbname "postgres" <<-EOSQL
	CREATE DATABASE "hoshino";
	GRANT ALL PRIVILEGES ON DATABASE "hoshino" TO "postgres";
EOSQL