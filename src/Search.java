import java.util.ArrayList;
import java.util.List;

public class Search {

  // 1. Search players by (partial) name, with team and draft info
  public static void SearchPlayer(NBADatabase esql){
    try{
      System.out.print("\tEnter player name (or part of it): ");
      String name = NBADatabase.in.readLine().trim();

      if(name.isEmpty()){
        System.out.println("Player name is required.\n");
        return;
      }

      String query =
        "SELECT p.player_ID, p.name, p.position, p.height_cm, p.weight_lbs, " +
        "t.team_name AS team, d.season_ID AS draft_season, d.overall_pick, d.college " +
        "FROM Player p " +
        "LEFT JOIN Team t ON t.team_ID = p.team_ID " +
        "LEFT JOIN DraftHistory d ON d.player_ID = p.player_ID " +
        "WHERE p.name ILIKE '%' || ? || '%' " +
        "ORDER BY p.name";

      int rowCount = esql.executeQueryString(query, name);
      System.out.println("Total row(s): " + rowCount + "\n");
    }catch(Exception e){
      System.err.println("Search failed: " + e.getMessage() + "\n");
    }
  }

  // 2. Search teams by name or city, with head coach and season record
  public static void SearchTeam(NBADatabase esql){
    try{
      System.out.print("\tEnter team name or city (or part of it): ");
      String team = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter season for record (e.g. 2025-26, blank = latest): ");
      String season = NBADatabase.in.readLine().trim();

      if(team.isEmpty()){
        System.out.println("Team name or city is required.\n");
        return;
      }
      if(!season.isEmpty() && !season.matches("\\d{4}-\\d{2}")){
        System.out.println("Season format 'xxxx-xx' required.\n");
        return;
      }

      // blank season -> use the most recent season that has a record for the team
      String seasonCond = season.isEmpty()
        ? "ts.season_ID = (SELECT MAX(season_ID) FROM TeamSeason WHERE team_ID = t.team_ID)"
        : "ts.season_ID = ?";

      String query =
        "SELECT t.team_ID, t.team_name, t.city, t.conference, " +
        "h.name AS head_coach, ts.season_ID AS season, ts.wins, ts.losses " +
        "FROM Team t " +
        "LEFT JOIN HeadCoach h ON h.team_ID = t.team_ID " +
        "LEFT JOIN TeamSeason ts ON ts.team_ID = t.team_ID AND " + seasonCond + " " +
        "WHERE t.team_name ILIKE '%' || ? || '%' OR t.city ILIKE '%' || ? || '%' " +
        "ORDER BY t.team_name";

      int rowCount = season.isEmpty()
        ? esql.executeQueryString(query, team, team)
        : esql.executeQueryString(query, season, team, team);
      System.out.println("Total row(s): " + rowCount + "\n");
    }catch(Exception e){
      System.err.println("Search failed: " + e.getMessage() + "\n");
    }
  }

  // 3. List the current roster of a team (by team ID or name)
  public static void TeamRoster(NBADatabase esql){
    try{
      System.out.print("\tEnter team ID or team name: ");
      String team = NBADatabase.in.readLine().trim();

      if(team.isEmpty()){
        System.out.println("Team ID or name is required.\n");
        return;
      }

      String query =
        "SELECT t.team_name AS team, p.player_ID, p.name, p.position, p.height_cm, p.weight_lbs " +
        "FROM Player p JOIN Team t ON t.team_ID = p.team_ID " +
        "WHERE t.team_ID = ? OR t.team_name ILIKE '%' || ? || '%' " +
        "ORDER BY t.team_name, p.position, p.name";

      int rowCount = esql.executeQueryString(query, team, team);
      System.out.println("Total row(s): " + rowCount + "\n");
    }catch(Exception e){
      System.err.println("Search failed: " + e.getMessage() + "\n");
    }
  }

  // 4. Search games by team and/or date range (all filters optional, at least one required)
  public static void SearchGames(NBADatabase esql){
    try{
      System.out.print("\tEnter team ID or name (blank = any): ");
      String team = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter start date YYYY-MM-DD (blank = none): ");
      String start = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter end date YYYY-MM-DD (blank = none): ");
      String end = NBADatabase.in.readLine().trim();

      if(team.isEmpty() && start.isEmpty() && end.isEmpty()){
        System.out.println("Enter at least one filter (team, start date or end date).\n");
        return;
      }
      if(!start.isEmpty() && !start.matches("\\d{4}-\\d{2}-\\d{2}")){
        System.out.println("Start date must be formatted like 2026-01-01.\n");
        return;
      }
      if(!end.isEmpty() && !end.matches("\\d{4}-\\d{2}-\\d{2}")){
        System.out.println("End date must be formatted like 2026-01-01.\n");
        return;
      }

      StringBuilder query = new StringBuilder(
        "SELECT g.game_ID, g.game_date, g.season_ID, " +
        "ht.team_name AS home_team, hs.points_scored AS home_pts, " +
        "at.team_name AS away_team, aws.points_scored AS away_pts, " +
        "COALESCE(wt.team_name, 'Not played') AS winner " +
        "FROM Game g " +
        "JOIN Team ht ON ht.team_ID = g.home_team_ID " +
        "JOIN Team at ON at.team_ID = g.away_team_ID " +
        "LEFT JOIN Team wt ON wt.team_ID = g.winner_team_ID " +
        "LEFT JOIN TeamGameStats hs ON hs.game_ID = g.game_ID AND hs.team_ID = g.home_team_ID " +
        "LEFT JOIN TeamGameStats aws ON aws.game_ID = g.game_ID AND aws.team_ID = g.away_team_ID " +
        "WHERE TRUE ");
      List<String> params = new ArrayList<>();

      if(!team.isEmpty()){
        query.append("AND (g.home_team_ID = ? OR g.away_team_ID = ? " +
                     "OR ht.team_name ILIKE '%' || ? || '%' OR at.team_name ILIKE '%' || ? || '%') ");
        params.add(team); params.add(team); params.add(team); params.add(team);
      }
      if(!start.isEmpty()){
        query.append("AND g.game_date >= ?::date ");
        params.add(start);
      }
      if(!end.isEmpty()){
        query.append("AND g.game_date <= ?::date ");
        params.add(end);
      }
      query.append("ORDER BY g.game_date DESC, g.game_ID");

      int rowCount = esql.executeQueryString(query.toString(), params.toArray(new String[0]));
      System.out.println("Total row(s): " + rowCount + "\n");
    }catch(Exception e){
      System.err.println("Search failed: " + e.getMessage() + "\n");
    }
  }

  // 5. Search head coaches by coach name or team name
  public static void SearchHeadCoach(NBADatabase esql){
    try{
      System.out.print("\tEnter coach name or team name (or part of it): ");
      String input = NBADatabase.in.readLine().trim();

      if(input.isEmpty()){
        System.out.println("Coach name or team name is required.\n");
        return;
      }

      String query =
        "SELECT h.coach_ID, h.name, t.team_name AS team, h.wins, h.losses, " +
        "CASE WHEN h.wins + h.losses > 0 " +
        "THEN ROUND(h.wins::numeric / (h.wins + h.losses), 3) END AS win_pct " +
        "FROM HeadCoach h LEFT JOIN Team t ON t.team_ID = h.team_ID " +
        "WHERE h.name ILIKE '%' || ? || '%' OR t.team_name ILIKE '%' || ? || '%' " +
        "ORDER BY h.name";

      int rowCount = esql.executeQueryString(query, input, input);
      System.out.println("Total row(s): " + rowCount + "\n");
    }catch(Exception e){
      System.err.println("Search failed: " + e.getMessage() + "\n");
    }
  }

  // 6. Filter players by position, height range and weight range (all optional)
  public static void FilterPlayers(NBADatabase esql){
    try{
      System.out.print("\tEnter position (G, F, C; blank = any): ");
      String position = NBADatabase.in.readLine().trim().toUpperCase();
      System.out.print("\tEnter min height in cm (blank = none): ");
      String minH = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter max height in cm (blank = none): ");
      String maxH = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter min weight in lbs (blank = none): ");
      String minW = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter max weight in lbs (blank = none): ");
      String maxW = NBADatabase.in.readLine().trim();

      if(!position.isEmpty() && !position.matches("G|F|C")){
        System.out.println("Position must be G, F or C.\n");
        return;
      }
      for(String num : new String[]{minH, maxH, minW, maxW}){
        if(!num.isEmpty() && !num.matches("\\d+")){
          System.out.println("Height and weight must be whole numbers.\n");
          return;
        }
      }

      StringBuilder query = new StringBuilder(
        "SELECT p.player_ID, p.name, p.position, p.height_cm, p.weight_lbs, t.team_name AS team " +
        "FROM Player p LEFT JOIN Team t ON t.team_ID = p.team_ID " +
        "WHERE TRUE ");
      List<String> params = new ArrayList<>();

      // 'G' also matches hybrid positions like G-F and F-G
      if(!position.isEmpty()){ query.append("AND p.position LIKE '%' || ? || '%' "); params.add(position); }
      if(!minH.isEmpty()){ query.append("AND p.height_cm >= ?::int "); params.add(minH); }
      if(!maxH.isEmpty()){ query.append("AND p.height_cm <= ?::int "); params.add(maxH); }
      if(!minW.isEmpty()){ query.append("AND p.weight_lbs >= ?::int "); params.add(minW); }
      if(!maxW.isEmpty()){ query.append("AND p.weight_lbs <= ?::int "); params.add(maxW); }
      query.append("ORDER BY p.height_cm DESC, p.name");

      int rowCount = esql.executeQueryString(query.toString(), params.toArray(new String[0]));
      System.out.println("Total row(s): " + rowCount + "\n");
    }catch(Exception e){
      System.err.println("Search failed: " + e.getMessage() + "\n");
    }
  }
}
