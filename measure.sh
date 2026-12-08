#!/bin/bash

set -e
set -o pipefail

DB="${USER}_nba_db"

# Remove indexes
psql -h localhost -p $PGPORT "$DB" -v ON_ERROR_STOP=1 < sql/drop_indexes.sql

echo "Query time without indexes"
cat <(echo '\timing') sql/queries.sql | psql -h localhost -p $PGPORT $USER'_nba_db' | grep Time | awk -F "Time" '{print "Query" FNR $2;}'

# create indexes
psql -h localhost -p "$PGPORT" $USER'_nba_db' -v ON_ERROR_STOP=1 < sql/create_indexes.sql > /dev/null

echo "Query time with indexes"
cat <(echo '\timing') sql/queries.sql |psql -h localhost -p $PGPORT $USER'_nba_db' | grep Time | awk -F "Time" '{print "Query" FNR $2;}'

