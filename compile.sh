cd "$(dirname "$0")"

DB_NAME=cs166_nba
DB_PORT=${PGPORT:-5432}
DB_USER=postgres

export CLASSPATH=$CLASSPATH:$PWD/lib/postgresql-42.7.4.jar:$PWD/out

mkdir -p out
javac -d out src/*.java

java NBADatabase $USER"_nba_db" $PGPORT $USER
