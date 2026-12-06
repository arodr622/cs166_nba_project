# NBA Player Database

## Requirements

- Java 8
- PostgreSQL 16 

## 1. Start DB

```
cs166_db_start
```

## 2. Create and load the database

```
createdb -h localhost -p $PGPORT $USER"_nba_db"
psql -h localhost -p $PGPORT $USER"_nba_db" -f sql/create_tables.sql
psql -h localhost -p $PGPORT $USER"_nba_db" -f sql/load_data.sql
```

## 3. Compile and run

```
chmod +x compile.sh
./compile.sh
```

## 4. Stop DB
```
cs166_db_stop
```

