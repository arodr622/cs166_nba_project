DROP TABLE IF EXISTS TeamGameStats;
DROP TABLE IF EXISTS ShotMetrics;
DROP TABLE IF EXISTS PlayerGameStats;
DROP TABLE IF EXISTS Game;
DROP TABLE IF EXISTS DraftHistory;
DROP TABLE IF EXISTS HeadCoach;
DROP TABLE IF EXISTS TeamSeason;
DROP TABLE IF EXISTS Player;
DROP TABLE IF EXISTS Season;
DROP TABLE IF EXISTS Team;

CREATE TABLE Team (
    team_ID TEXT PRIMARY KEY, 
    team_name TEXT NOT NULL UNIQUE,
    city TEXT NOT NULL, 
    conference TEXT NOT NULL, 

    CHECK (conference IN ('Eastern', 'Western'))
);

CREATE TABLE Season (
    season_ID TEXT PRIMARY KEY, 
    start_year INTEGER NOT NULL,
    end_year INTEGER NOT NULL, 

    UNIQUE (start_year, end_year),

    CHECK (end_year = start_year + 1)
);

CREATE TABLE Player (
    player_ID TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    position TEXT NOT NULL, 
    height_cm INTEGER,
    weight_lbs INTEGER,
    team_ID TEXT,

    FOREIGN KEY (team_ID)
        REFERENCES Team(team_ID)
        ON DELETE SET NULL,
    
    CHECK (height_cm > 0 AND weight_lbs > 0 )
);

CREATE TABLE TeamSeason (
    team_ID TEXT,
    season_ID TEXT,
    wins INTEGER, 
    losses INTEGER,

    PRIMARY KEY (team_ID, season_ID),

    FOREIGN KEY (team_ID)
        REFERENCES Team(team_ID)
        ON DELETE CASCADE,
    FOREIGN KEY (season_ID)
        REFERENCES Season(season_ID)
        ON DELETE CASCADE,

    CHECK (wins >= 0 AND losses >= 0)
);

CREATE TABLE HeadCoach (
    coach_ID TEXT PRIMARY KEY, 
    name TEXT NOT NULL, 
    wins INTEGER, 
    losses INTEGER,
    team_ID TEXT UNIQUE,

    FOREIGN KEY (team_ID)
        REFERENCES Team(team_ID)
        ON DELETE SET NULL,

    CHECK (wins >= 0 AND losses >= 0)
);

CREATE TABLE DraftHistory (
    player_ID TEXT PRIMARY KEY,
    team_ID TEXT,
    season_ID TEXT,
    overall_pick INTEGER,
    college TEXT,

    UNIQUE (season_ID, overall_pick),

    FOREIGN KEY (player_ID)
        REFERENCES Player(player_ID)
        ON DELETE CASCADE,
    FOREIGN KEY (season_ID)
        REFERENCES Season(season_ID)
        ON DELETE CASCADE,
    FOREIGN KEY (team_ID)
        REFERENCES Team(team_ID)
        ON DELETE CASCADE,

    CHECK (overall_pick > 0)
);

CREATE TABLE Game (
    game_ID TEXT PRIMARY KEY,
    game_date DATE NOT NULL,
    season_ID TEXT,
    home_team_ID TEXT NOT NULL, 
    away_team_ID TEXT NOT NULL,
    winner_team_ID TEXT,

    FOREIGN KEY (season_ID)
        REFERENCES Season(season_ID),
    FOREIGN KEY (home_team_ID)
        REFERENCES Team(team_ID),
    FOREIGN KEY (away_team_ID)
        REFERENCES Team(team_ID),
    FOREIGN KEY (winner_team_ID)
        REFERENCES Team(team_ID),

    CHECK (home_team_ID != away_team_ID)
);

CREATE TABLE PlayerGameStats (
    game_ID TEXT,
    player_ID TEXT, 
    minutes_played NUMERIC,
    points INTEGER,
    rebounds INTEGER,
    assists INTEGER,
    plus_minus INTEGER,

    PRIMARY KEY (game_ID, player_ID),

    FOREIGN KEY (game_ID)
        REFERENCES Game(game_ID),
    FOREIGN KEY (player_ID)
        REFERENCES Player(player_ID),

    CHECK (minutes_played >= 0 AND points >= 0 AND rebounds >= 0 AND assists >= 0)
);

CREATE TABLE ShotMetrics (
    season_ID TEXT,
    player_ID TEXT,
    fg_pct NUMERIC, 
    three_pt_pct NUMERIC, 
    ft_pct NUMERIC,

    PRIMARY KEY (player_ID, season_ID),

    FOREIGN KEY (player_ID)
        REFERENCES Player(player_ID),
    FOREIGN KEY (season_ID)
        REFERENCES Season(season_ID),

    CHECK (fg_pct >= 0.0 AND fg_pct <= 100.0 AND three_pt_pct >= 0.0 AND three_pt_pct <= 100.0
           AND ft_pct >= 0.0 AND ft_pct <= 100.0)
);

CREATE TABLE TeamGameStats (
    team_game_stats_id TEXT PRIMARY KEY,
    team_ID TEXT NOT NULL,
    game_ID TEXT NOT NULL,
    points_scored INTEGER, 
    total_rebounds INTEGER, 
    total_assists INTEGER, 
    turnovers INTEGER, 
    result TEXT,

    UNIQUE (team_ID, game_ID),

    FOREIGN KEY (team_ID)
        REFERENCES Team(team_ID),
    FOREIGN KEY (game_ID)
        REFERENCES Game(game_ID),

    CHECK (points_scored >= 0 AND total_rebounds >= 0 AND total_assists >= 0 AND turnovers >= 0)
);
