import java.sql.SQLException;

public class Updates{
  public static void MovePlayer(NBADatabase esql){
    try{
      System.out.print("\tEnter player ID: ");
      String playerId = NBADatabase.in.readLine().trim();

      if(playerId.isEmpty()){
        System.out.println("Player ID is required.\n");
        return;
      }

      String showQuery =
        "SELECT p.player_ID, p.name, p.team_ID, t.team_name " +
        "FROM Player p LEFT JOIN Team t ON t.team_ID = p.team_ID " +
        "WHERE p.player_ID = ?";

      System.out.println("Current record:");
      if(esql.executeQueryString(showQuery, playerId) == 0){
        System.out.println("No player with ID " + playerId + ".\n");
        return;
      }

      System.out.print("\tEnter new team ID (or press Enter for no team): ");
      String teamId = NBADatabase.in.readLine().trim();

      // blank team ID makes the player a free agent (NULL)
      String teamVal = teamId.isEmpty() ? null : teamId;

      esql.executeUpdate("UPDATE Player SET team_ID = ? WHERE player_ID = ?", teamVal, playerId);

      System.out.println("Player updated:");
      esql.executeQueryString(showQuery, playerId);
      System.out.println();
    }catch(SQLException e){
      // 23503 = foreign key violation: the new team ID doesn't exist
      if("23503".equals(e.getSQLState()))
        System.out.println("Update failed: there is no team with that ID.\n");
      else
        System.err.println("Update failed: " + e.getMessage() + "\n");
    }catch(Exception e){
      System.err.println("Update failed: " + e.getMessage() + "\n");
    }
  }

  public static void SetGameWinner(NBADatabase esql){
    try{
      System.out.print("\tEnter game ID (10 digits, e.g. 0022600001): ");
      String gameId = NBADatabase.in.readLine().trim();

      if(!gameId.matches("\\d{10}")){
        System.out.println("Game ID must be 10 digits, e.g. 0022600001.\n");
        return;
      }

      String showQuery =
        "SELECT g.game_ID, g.game_date, h.team_name AS home_team, a.team_name AS away_team, " +
        "w.team_name AS winner " +
        "FROM Game g " +
        "JOIN Team h ON h.team_ID = g.home_team_ID " +
        "JOIN Team a ON a.team_ID = g.away_team_ID " +
        "LEFT JOIN Team w ON w.team_ID = g.winner_team_ID " +
        "WHERE g.game_ID = ?";

      System.out.println("Current record:");
      if(esql.executeQueryString(showQuery, gameId) == 0){
        System.out.println("No game with ID " + gameId + ".\n");
        return;
      }

      System.out.print("\tNew winner? H = home, A = away, N = not played yet: ");
      String winner = NBADatabase.in.readLine().trim().toUpperCase();

      if(!winner.matches("H|A|N")){
        System.out.println("Winner must be H, A or N.\n");
        return;
      }

      // CASE picks this game's own home/away team ID; N falls through to NULL
      String query =
        "UPDATE Game SET winner_team_ID = " +
        "CASE ? WHEN 'H' THEN home_team_ID WHEN 'A' THEN away_team_ID ELSE NULL END " +
        "WHERE game_ID = ?";
      esql.executeUpdate(query, winner, gameId);

      System.out.println("Game updated:");
      esql.executeQueryString(showQuery, gameId);
      System.out.println();
    }catch(Exception e){
      System.err.println("Update failed: " + e.getMessage() + "\n");
    }
  }

  public static void UpdateCoachRecord(NBADatabase esql){
    try{
      System.out.print("\tEnter coach ID: ");
      String coachId = NBADatabase.in.readLine().trim();

      if(coachId.isEmpty()){
        System.out.println("Coach ID is required.\n");
        return;
      }

      String showQuery =
        "SELECT h.coach_ID, h.name, t.team_name, h.wins, h.losses " +
        "FROM HeadCoach h LEFT JOIN Team t ON t.team_ID = h.team_ID " +
        "WHERE h.coach_ID = ?";

      System.out.println("Current record:");
      if(esql.executeQueryString(showQuery, coachId) == 0){
        System.out.println("No head coach with ID " + coachId + ".\n");
        return;
      }

      System.out.print("\tEnter new wins: ");
      int wins = Integer.parseInt(NBADatabase.in.readLine().trim());
      System.out.print("\tEnter new losses: ");
      int losses = Integer.parseInt(NBADatabase.in.readLine().trim());

      if(wins < 0 || losses < 0){
        System.out.println("Wins and losses can't be negative.\n");
        return;
      }

      esql.executeUpdate("UPDATE HeadCoach SET wins = ?, losses = ? WHERE coach_ID = ?",
                         wins, losses, coachId);

      System.out.println("Head coach updated:");
      esql.executeQueryString(showQuery, coachId);
      System.out.println();
    }catch(NumberFormatException e){
      System.out.println("Wins and losses must be whole numbers.\n");
    }catch(SQLException e){
      System.err.println("Update failed: " + e.getMessage() + "\n");
    }catch(Exception e){
      System.err.println("Update failed: " + e.getMessage() + "\n");
    }
  }
}