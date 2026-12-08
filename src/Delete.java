import java.sql.SQLException;

public class Delete{
  public static void DeleteTeam(NBADatabase esql){
    try{
      System.out.print("\tEnter team ID: ");
      String teamId = NBADatabase.in.readLine().trim();

      if(teamId.isEmpty()){
        System.out.println("Team ID is required.\n");
        return;
      }

      String showQuery =
        "SELECT t.team_ID, t.team_name, " +
        "(SELECT COUNT(*) FROM Player p WHERE p.team_ID = t.team_ID) AS players, " +
        "(SELECT COUNT(*) FROM Game g " +
        " WHERE g.home_team_ID = t.team_ID OR g.away_team_ID = t.team_ID) AS games " +
        "FROM Team t WHERE t.team_ID = ?";

      if(esql.executeQueryString(showQuery, teamId) == 0){
        System.out.println("No team with ID " + teamId + ".\n");
        return;
      }

      System.out.println("Its players and head coach will be left without a team, " +
                         "and its season and draft records will be deleted.");
      System.out.print("\tAre you sure you want to delete this team? (Y/N): ");
      if(!NBADatabase.in.readLine().trim().equalsIgnoreCase("Y")){
        System.out.println("Delete cancelled.\n");
        return;
      }

      esql.executeUpdate("DELETE FROM Team WHERE team_ID = ?", teamId);
      System.out.println("Team deleted.\n");
    }catch(SQLException e){
      if("23503".equals(e.getSQLState()))
        System.out.println("Delete blocked: this team still has games or game stats.\n" +
                           "Only teams with no games can be deleted.\n");
      else
        System.err.println("Delete failed: " + e.getMessage() + "\n");
    }catch(Exception e){
      System.err.println("Delete failed: " + e.getMessage() + "\n");
    }
  }

  public static void DeletePlayer(NBADatabase esql){
    try{
      System.out.print("\tEnter player ID: ");
      String playerId = NBADatabase.in.readLine().trim();

      if(playerId.isEmpty()){
        System.out.println("Player ID is required.\n");
        return;
      }

      String showQuery =
        "SELECT p.player_ID, p.name, p.position, t.team_name " +
        "FROM Player p LEFT JOIN Team t ON t.team_ID = p.team_ID " +
        "WHERE p.player_ID = ?";

      if(esql.executeQueryString(showQuery, playerId) == 0){
        System.out.println("No player with ID " + playerId + ".\n");
        return;
      }

      System.out.print("\tAre you sure you want to delete this player? (Y/N): ");
      if(!NBADatabase.in.readLine().trim().equalsIgnoreCase("Y")){
        System.out.println("Delete cancelled.\n");
        return;
      }

      esql.executeUpdate("DELETE FROM Player WHERE player_ID = ?", playerId);
      System.out.println("Player deleted.\n");
    }catch(SQLException e){
      if("23503".equals(e.getSQLState()))
        System.out.println("Delete blocked: this player still has game stats or shooting records.\n" +
                           "Only players with no stats can be deleted.\n");
      else
        System.err.println("Delete failed: " + e.getMessage() + "\n");
    }catch(Exception e){
      System.err.println("Delete failed: " + e.getMessage() + "\n");
    }
  }

  public static void DeleteHeadCoach(NBADatabase esql){
    try{
      System.out.print("\tEnter coach ID: ");
      String coachId = NBADatabase.in.readLine().trim();

      if(coachId.isEmpty()){
        System.out.println("Coach ID is required.\n");
        return;
      }

      String showQuery =
        "SELECT h.coach_ID, h.name, t.team_name " +
        "FROM HeadCoach h LEFT JOIN Team t ON t.team_ID = h.team_ID " +
        "WHERE h.coach_ID = ?";

      if(esql.executeQueryString(showQuery, coachId) == 0){
        System.out.println("No head coach with ID " + coachId + ".\n");
        return;
      }

      System.out.print("\tAre you sure you want to delete this head coach? (Y/N): ");
      if(!NBADatabase.in.readLine().trim().equalsIgnoreCase("Y")){
        System.out.println("Delete cancelled.\n");
        return;
      }

      esql.executeUpdate("DELETE FROM HeadCoach WHERE coach_ID = ?", coachId);
      System.out.println("Head coach deleted.\n");
    }catch(Exception e){
      System.err.println("Delete failed: " + e.getMessage() + "\n");
    }
  }

  public static void DeleteGame(NBADatabase esql){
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

      if(esql.executeQueryString(showQuery, gameId) == 0){
        System.out.println("No game with ID " + gameId + ".\n");
        return;
      }

      System.out.print("\tAre you sure you want to delete this game? (Y/N): ");
      if(!NBADatabase.in.readLine().trim().equalsIgnoreCase("Y")){
        System.out.println("Delete cancelled.\n");
        return;
      }

      esql.executeUpdate("DELETE FROM Game WHERE game_ID = ?", gameId);
      System.out.println("Game deleted.\n");
    }catch(SQLException e){
      if("23503".equals(e.getSQLState()))
        System.out.println("Delete blocked: this game still has player or team stats.\n" +
                           "Only games with no stats can be deleted.\n");
      else
        System.err.println("Delete failed: " + e.getMessage() + "\n");
    }catch(Exception e){
      System.err.println("Delete failed: " + e.getMessage() + "\n");
    }
  }
}