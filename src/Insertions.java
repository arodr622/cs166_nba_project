public class Insertions{
  public static void InsertTeam(NBADatabase esql){
    try{
      System.out.print("\tEnter team name: ");
      String name = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter city: ");
      String city = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter conference (Eastern/Western): ");
      String conference = NBADatabase.in.readLine().trim();

      if(name.isEmpty() || city.isEmpty()){
        System.out.println("Team name and city are required.\n");
        return;
      }

      if(!conference.equals("Eastern") && !conference.equals("Western")){
        System.out.println("Conference must be Eastern or Western.\n");
        return;
      }

      name = name.replace("'", "''");
      city = city.replace("'", "''");

      String query =
        "INSERT INTO Team (team_ID, team_name, city, conference) " +
        "SELECT COALESCE(MAX(team_ID::bigint), 0) + 1, " +
        "'" + name + "', '" + city + "', '" + conference + "' " +
        "FROM Team";
      esql.executeUpdate(query);

      System.out.println("Team added:");
      esql.executeQuery("SELECT * FROM Team WHERE team_name = '" + name + "'");
      System.out.println();
    }catch(Exception e){
      System.err.println ("Insert failed: " + e.getMessage() + "\n");
    }
  }

  public static void InsertPlayer(NBADatabase esql){
    try{
      System.out.print("\tEnter player name: ");
      String name = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter position (G, F, C, G-F, F-G, F-C, C-F): ");
      String position = NBADatabase.in.readLine().trim().toUpperCase();
      System.out.print("\tEnter height in cm: ");
      String height = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter weight in lbs: ");
      String weight = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter team ID (or press Enter for no team): ");
      String teamId = NBADatabase.in.readLine().trim();

      if(name.isEmpty()){
        System.out.println("Player name is required.\n");
        return;
      }

      if(!position.matches("G|F|C|G-F|F-G|F-C|C-F")){
        System.out.println("Position must be one of the following: G, F, C, G-F, F-G, F-C, C-F.\n");
        return;
      }
      
      if(height.isEmpty()){
        System.out.println("Player height is required.\n");
        return;
      }

      if(weight.isEmpty()){
        System.out.println("Player weight is required.\n");
        return;
      }

      if(Integer.parseInt(height) <= 0 || Integer.parseInt(weight) <= 0){
        System.out.println("Height and weight must be greater than 0.\n");
        return;
      }

      String teamSql = teamId.isEmpty() ? "NULL" : "'" + teamId.replace("'", "''") + "'";
      name = name.replace("'", "''");

      String query =
        "INSERT INTO Player (player_ID, name, position, height_cm, weight_lbs, team_ID) " +
        "SELECT COALESCE(MAX(player_ID::bigint), 0) + 1, " +
        "'" + name + "', '" + position + "', " + height + ", " + weight + ", " + teamSql + " " +
        "FROM Player";
      esql.executeUpdate(query);

      System.out.println("Player added:");
      esql.executeQuery("SELECT * FROM Player WHERE player_ID = " +
                        "(SELECT MAX(player_ID::bigint)::text FROM Player)");
      System.out.println();
    }catch(NumberFormatException e){
      System.out.println("Height and weight must be whole numbers.\n");
    }catch(Exception e){
      System.err.println("Insert failed: " + e.getMessage() + "\n");
    }
  }

  public static void InsertHeadCoach(NBADatabase esql){
    try{
      System.out.print("\tEnter coach name: ");
      String name = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter team ID: ");
      String teamId = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter wins (or press Enter to skip): ");
      String wins = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter losses (or press Enter to skip): ");
      String losses = NBADatabase.in.readLine().trim();

      if(name.isEmpty() || teamId.isEmpty()){
        System.out.println("Coach name and team ID are required.\n");
        return;
      }

      String winsSql = wins.isEmpty() ? "NULL" : String.valueOf(Integer.parseInt(wins));
      String lossesSql = losses.isEmpty() ? "NULL" : String.valueOf(Integer.parseInt(losses));
      
      if(!wins.isEmpty() && Integer.parseInt(wins) < 0 ||
          !losses.isEmpty() && Integer.parseInt(losses) < 0){
        System.out.println("Wins and losses can't be negative.\n");
        return;
      }

      name = name.replace("'", "''");
      teamId = teamId.replace("'", "''");

      // a team that already has a head coach is rejected by UNIQUE(team_ID)
      String query =
        "INSERT INTO HeadCoach (coach_ID, name, wins, losses, team_ID) " +
        "SELECT COALESCE(MAX(coach_ID::bigint), 0) + 1, " +
        "'" + name + "', " + winsSql + ", " + lossesSql + ", '" + teamId + "' " +
        "FROM HeadCoach";
      esql.executeUpdate(query);

      System.out.println("Head coach added:");
      esql.executeQuery("SELECT * FROM HeadCoach WHERE team_ID = '" + teamId + "'");
      System.out.println();
    }catch(NumberFormatException e){
      System.out.println("Wins and losses must be whole numbers.\n");
    }catch(Exception e){
      System.err.println ("Insert failed: " + e.getMessage() + "\n");
    }
  }

  public static void InsertGame(NBADatabase esql){
    try{
      System.out.print("\tEnter season (e.g. 2026-27): ");
      String season = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter game date (YYYY-MM-DD): ");
      String date = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter home team ID: ");
      String home = NBADatabase.in.readLine().trim();
      System.out.print("\tEnter away team ID: ");
      String away = NBADatabase.in.readLine().trim();
      System.out.print("\tWinner? H = home, A = away, N = not played yet: ");
      String winner = NBADatabase.in.readLine().trim().toUpperCase();

      if(!season.matches("\\d{4}-\\d{2}")){
        System.out.println("Season must be formatted like '2026-27'.\n");
        return;
      }

      if(!date.matches("\\d{4}-\\d{2}-\\d{2}")){
        System.out.println("Date must be formatted like 2026-01-01.\n");
        return;
      }

      if(home.isEmpty() || away.isEmpty()){
        System.out.println("Home and away team IDs are required.\n");
        return;
      }

      if(home.equals(away)){
        System.out.println("The home and away team must be different.\n");
        return;
      }

      home = home.replace("'", "''");
      away = away.replace("'", "''");

      String winnerSql;
      if(winner.equals("H")){
        winnerSql = "'" + home + "'";
      }
      else if(winner.equals("A")){
        winnerSql = "'" + away + "'";
      }
      else if(winner.equals("N")){ 
        winnerSql = "NULL";
      }
      else{
        System.out.println("Winner must be H, A or N.\n");
        return;
      }

      String query =
        "INSERT INTO Game (game_ID, game_date, season_ID, home_team_ID, away_team_ID, winner_team_ID) " +
        "SELECT LPAD((COALESCE(MAX(game_ID::bigint), 0) + 1)::text, 10, '0'), " +
        "'" + date + "', '" + season + "', '" + home + "', '" + away + "', " + winnerSql + " " +
        "FROM Game";
      esql.executeUpdate(query);

      System.out.println("Game added:");
      esql.executeQuery("SELECT * FROM Game WHERE game_ID = (SELECT MAX(game_ID) FROM Game)");
      System.out.println();
    }catch(Exception e){
      System.err.println("Insert failed: " + e.getMessage() + "\n");
    }
  }

  public static void ListTeams(NBADatabase esql){
    try{
      String query =
        "SELECT t.team_ID, t.team_name, t.conference, h.name AS head_coach " +
        "FROM Team t LEFT JOIN HeadCoach h ON h.team_ID = t.team_ID " +
        "ORDER BY t.team_name";

      int rowCount = esql.executeQuery(query);
      System.out.println ("total row(s): " + rowCount + "\n");
    }catch(Exception e){
      System.err.println(e.getMessage());
    }
  }
}
