DROP INDEX IF EXISTS game_season;
DROP INDEX IF EXISTS pgs_game__player_pts;

CREATE INDEX game_season
ON game 
USING BTREE (season_id);

CREATE INDEX pgs_game_player_pts
ON playergamestats
USING BTREE (game_id, player_id, points);