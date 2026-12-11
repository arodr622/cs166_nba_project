# NBA Player Database

## Requirements

- Java 8
- PostgreSQL 16 

## Optional refresh live data

10 seasons worth of data is already included in `nba_data/`, run the following script to download the latest games. Needs to be run locally, cs166 server only has Python 3.6, which is too old for nba_api which requires Python 3.10+.

```
python -m pip install nba_api
python etl/fetch_nba_data.py
```

## Starting Application

### 1. Start DB

```
cs166_db_start
```

### 2. Create and load the database

```
createdb -h localhost -p $PGPORT $USER"_nba_db"
psql -h localhost -p $PGPORT $USER"_nba_db" -f sql/create_tables.sql
psql -h localhost -p $PGPORT $USER"_nba_db" -f sql/load_data.sql
```

### 3. Compile and run

```
chmod +x compile.sh
./compile.sh
```

### 4. Stop DB when done
```
cs166_db_stop
```

