-- Retrieve a selected player's individual game statistics during a specified season.

SELECT p.name, g.game_date, g.season_id, pgs.minutes_played, pgs.points, pgs.rebounds, pgs.assists, pgs.plus_minus
FROM playergamestats pgs, player p, game g 
WHERE g.season_id = '2026-27' AND g.game_id = pgs.game_id AND pgs.player_id = p.player_id AND p.name = 'Jayson Tatum'
ORDER BY g.game_date DESC;


-- Retrieve the top 10 players by average points per game during a specified season, including their average
-- rebounds and assists per game.

SELECT p.name, ROUND(AVG(points),2) AS avg_points, ROUND(AVG(rebounds),2) AS avg_rebounds, 
       ROUND(AVG(assists),2) AS avg_assists
FROM playergamestats pgs, player p, game g 
WHERE g.season_id = '2026-27' AND g.game_id = pgs.game_id AND pgs.player_id = p.player_id
GROUP BY p.name, p.player_id
ORDER BY avg_points DESC NULLS LAST
LIMIT 10;

-- Find players whose average points per game exceed the overall player-game scoring average for a specified season.

SELECT p.name, ROUND(AVG(points),2) AS avg_points
FROM playergamestats pgs, player p, game g 
WHERE g.season_id = '2026-27' AND g.game_id = pgs.game_id AND pgs.player_id = p.player_id
GROUP by p.name, p.player_id 
HAVING AVG(pgs.points) > (SELECT AVG(points)
                          FROM playergamestats pgs2, game g2 
                          WHERE pgs2.game_id = g2.game_id AND g2.season_id = '2026-27'
                          )
ORDER BY avg_points DESC NULLS LAST
LIMIT 10;

-- Find teams that won every completed home game during a specified season and month

SELECT DISTINCT t.team_name 
FROM team t, game g 
WHERE g.season_id = '2023-24' AND EXTRACT(MONTH FROM g.game_date) = 12 AND EXTRACT(YEAR FROM g.game_date) = 2023
      AND t.team_id = g.home_team_id AND g.winner_team_id IS NOT NULL  
      AND NOT EXISTS (
            SELECT 1
            FROM game g2
            WHERE g2.season_id = '2023-24' AND EXTRACT(MONTH FROM g2.game_date) = 12 
                  AND EXTRACT(YEAR FROM g2.game_date) = 2023 AND g2.winner_team_id IS NOT NULL 
                  AND g2.home_team_id = t.team_id AND g2.home_team_id != g2.winner_team_id
      )
LIMIT 10;

-- Rank teams by win percentage during a specified season.

SELECT t.team_name, ts.wins, ts.losses, RANK() OVER (ORDER BY (100.0 * ts.wins / (ts.wins + ts.losses)) DESC) AS ranking,
       ROUND((100.0 * ts.wins) / (ts.wins + ts.losses), 2) AS win_pct
FROM team t, teamseason ts 
WHERE (wins + losses) != 0 AND ts.season_id = '2023-24' AND t.team_id = ts.team_id 
ORDER BY ranking
LIMIT 10;

-- Compare a selected player's field goal, three-point, and free throw percentages across multiple seasons.

SELECT p.name, sm.season_id, sm.fg_pct, sm.three_pt_pct, sm.ft_pct 
FROM player p, shotmetrics sm
WHERE p.name = 'Jayson Tatum' AND p.player_id = sm.player_id 
ORDER BY sm.season_id DESC
LIMIT 10;