import csv
import time

from nba_api.stats.static import teams
from nba_api.stats.endpoints import (
    commonteamroster,
    drafthistory,
    leaguedashplayerstats,
    leaguegamelog,
    leaguestandingsv3,
    playerindex,
)

FIRST_YEAR = 2017        
CURRENT_YEAR = 2026      
OLDEST_YEAR = 1946     
SEASON_TYPE = "Regular Season"
OUT = "nba_data/"        

def season_id(year):
    return str(year) + "-" + str(year + 1)[2:]

def get_rows(response, table=0):
    time.sleep(1)    
    return list(response.get_normalized_dict().values())[table]

def to_int(value):
    if value is None or value == "":
        return None
    return int(float(value))

def to_decimal(value, scale=1):
    if value is None or value == "":
        return None
    return round(float(value) * scale, 1)

def height_cm(height):
    if height is None or "-" not in height:
        return None
    feet, inches = height.split("-")
    return round((int(feet) * 12 + int(inches)) * 2.54)

def write(name, table_rows):
    with open(OUT + name + ".txt", "w", newline="", encoding="utf-8") as f:
        csv.writer(f, delimiter="|", lineterminator="\n").writerows(table_rows)
    print("  " + name + ".txt: " + str(len(table_rows)) + " rows")

def main():
    seasons = []
    for year in range(FIRST_YEAR, CURRENT_YEAR + 1):
        seasons.append(season_id(year))
    current = season_id(CURRENT_YEAR)

    nba_teams = teams.get_teams()
    team_ids = set()
    for t in nba_teams:
        team_ids.add(str(t["id"]))

    team_season_rows = []
    conference = {}        
    current_record = {}
    for sid in seasons:
        response = leaguestandingsv3.LeagueStandingsV3(
            season=sid, season_type=SEASON_TYPE, timeout=60)
        for r in get_rows(response):
            tid = str(r["TeamID"])
            if tid not in team_ids:
                continue
            wins = to_int(r["WINS"])
            losses = to_int(r["LOSSES"])
            team_season_rows.append([tid, sid, wins, losses])
            if r["Conference"].startswith("East"):
                conference[tid] = "Eastern"
            else:
                conference[tid] = "Western"
            if sid == current:
                current_record[tid] = (wins, losses)

    team_rows = []
    for t in nba_teams:
        tid = str(t["id"])
        team_rows.append([tid, t["full_name"], t["city"], conference.get(tid)])

    season_rows = []
    for year in range(OLDEST_YEAR, CURRENT_YEAR + 1):
        season_rows.append([season_id(year), year, year + 1])

    game_rows = []
    team_game_rows = []
    game_ids = set()
    for sid in seasons:
        response = leaguegamelog.LeagueGameLog(
            season=sid, season_type_all_star=SEASON_TYPE,
            player_or_team_abbreviation="T", timeout=60)

        home = {}
        away = {}
        for r in get_rows(response):
            if " vs. " in r["MATCHUP"]:
                home[r["GAME_ID"]] = r
            else:
                away[r["GAME_ID"]] = r

        for gid in home:
            if gid not in away:
                continue
            h = home[gid]
            a = away[gid]
            home_id = str(h["TEAM_ID"])
            away_id = str(a["TEAM_ID"])
            if home_id not in team_ids or away_id not in team_ids:
                continue

            winner = None
            if h["WL"] == "W":
                winner = home_id
            elif a["WL"] == "W":
                winner = away_id
            game_rows.append([gid, h["GAME_DATE"][:10], sid, home_id, away_id, winner])
            game_ids.add(gid)

            for r in (h, a):
                tid = str(r["TEAM_ID"])
                team_game_rows.append([gid + "-" + tid, tid, gid,
                                       to_int(r["PTS"]), to_int(r["REB"]),
                                       to_int(r["AST"]), to_int(r["TOV"]),
                                       r["WL"]])

    player_game_rows = []
    seen = set()    
    names = {}     
    for sid in seasons:
        response = leaguegamelog.LeagueGameLog(
            season=sid, season_type_all_star=SEASON_TYPE,
            player_or_team_abbreviation="P", timeout=60)
        for r in get_rows(response):
            gid = r["GAME_ID"]
            pid = str(r["PLAYER_ID"])
            if gid not in game_ids or (gid, pid) in seen:
                continue
            seen.add((gid, pid))
            names[pid] = r["PLAYER_NAME"]
            player_game_rows.append([gid, pid, to_decimal(r["MIN"]),
                                     to_int(r["PTS"]), to_int(r["REB"]),
                                     to_int(r["AST"]), to_int(r["PLUS_MINUS"])])

    shot_rows = []
    for sid in seasons:
        response = leaguedashplayerstats.LeagueDashPlayerStats(
            season=sid, season_type_all_star=SEASON_TYPE,
            per_mode_detailed="Totals", timeout=60)
        for r in get_rows(response):
            pid = str(r["PLAYER_ID"])
            if pid not in names:
                names[pid] = r["PLAYER_NAME"]
            shot_rows.append([sid, pid, to_decimal(r["FG_PCT"], 100),
                              to_decimal(r["FG3_PCT"], 100),
                              to_decimal(r["FT_PCT"], 100)])

    player_team = {}   
    coach_rows = []
    for tid in team_ids:
        response = commonteamroster.CommonTeamRoster(
            team_id=tid, season=current, timeout=60)

        for r in get_rows(response, 0):        
            pid = str(r["PLAYER_ID"])
            player_team[pid] = tid
            if pid not in names:
                names[pid] = r["PLAYER"]

        for c in get_rows(response, 1):         
            if c["COACH_TYPE"] == "Head Coach" or c["COACH_TYPE"] == "Interim Head Coach":
                wins, losses = current_record.get(tid, (None, None))
                coach_rows.append([str(c["COACH_ID"]), c["COACH_NAME"], wins, losses, tid])
                break    # only one head coach per team (UNIQUE team_ID)

    response = playerindex.PlayerIndex(
        league_id="00", season=current, historical_nullable="1", timeout=60)
    info = {}    
    for r in get_rows(response):
        info[str(r["PERSON_ID"])] = r

    player_rows = []
    for pid in names:
        position = "N/A"
        height = None
        weight = None
        if pid in info:
            p = info[pid]
            if p["POSITION"]:
                position = p["POSITION"]
            height = height_cm(p["HEIGHT"])
            weight = to_int(p["WEIGHT"])
        player_rows.append([pid, names[pid], position, height, weight,
                            player_team.get(pid)])

    response = drafthistory.DraftHistory(league_id="00", timeout=60)
    draft_rows = []
    drafted = set()    
    picks = set()      
    for r in get_rows(response):
        pid = str(r["PERSON_ID"])
        pick = to_int(r["OVERALL_PICK"])
        year = to_int(r["SEASON"])
        if pid not in names or pick is None or pick <= 0 or year is None:
            continue
        if year < OLDEST_YEAR or year > CURRENT_YEAR:
            continue
        sid = season_id(year)
        if pid in drafted or (sid, pick) in picks:
            continue
        drafted.add(pid)
        picks.add((sid, pick))

        tid = str(r["TEAM_ID"])
        if tid not in team_ids:
            tid = None
        draft_rows.append([pid, tid, sid, pick, r["ORGANIZATION"]])

    print("Writing nba_data/:")
    write("team", team_rows)
    write("season", season_rows)
    write("player", player_rows)
    write("team_season", team_season_rows)
    write("head_coach", coach_rows)
    write("draft_history", draft_rows)
    write("game", game_rows)
    write("player_game_stats", player_game_rows)
    write("shot_metrics", shot_rows)
    write("team_game_stats", team_game_rows)

    print("Done. Now rebuild the database with create_tables.sql and load_data.sql.")


if __name__ == "__main__":
    main()