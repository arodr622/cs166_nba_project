public class Queries {
    public static void PlayerGameStatistics(NBADatabase esql){
        try {

        System.out.print("\tEnter player name: ");
        String name = NBADatabase.in.readLine().trim();
        System.out.print("\tEnter Season: ");
        String season = NBADatabase.in.readLine().trim();

        if(name.isEmpty()){
            System.out.println("Player name is required.\n");
            return;
        }
        if(!season.matches("\\d{4}-\\d{2}")) {
            System.out.println("Season format 'xxxx-xx' required.\n");
            return;            
        }

        String query = "SELECT p.name, g.game_date, g.season_id, " +
                "pgs.minutes_played, pgs.points, pgs.rebounds, " +
                "pgs.assists, pgs.plus_minus " +
                "FROM playergamestats pgs, player p, game g " +
                "WHERE g.season_id = ? AND g.game_id = pgs.game_id " +
                "AND pgs.player_id = p.player_id AND LOWER(p.name) = LOWER(?) " +
                "ORDER BY g.game_date DESC";

        int rowCount = esql.executeQueryString(query, season, name);
        System.out.println("Total row(s): " + rowCount + "\n");

        } catch(Exception e) {
                System.err.println("Query failed: " + e.getMessage());
            }
    }

    public static void TopScoringPlayers(NBADatabase esql){
        try {

        System.out.print("\tEnter Season: ");
        String season = NBADatabase.in.readLine().trim();

        if(!season.matches("\\d{4}-\\d{2}")) {
            System.out.println("Season format 'xxxx-xx' required.\n");
            return;            
        }

        String query = "SELECT p.name, ROUND(AVG(points),2) AS avg_points, ROUND(AVG(rebounds),2) AS avg_rebounds, " +
                        "ROUND(AVG(assists),2) AS avg_assists " +
                        "FROM playergamestats pgs, player p, game g " +
                        "WHERE g.season_id = ? AND g.game_id = pgs.game_id AND pgs.player_id = p.player_id " +
                        "GROUP BY p.name, p.player_id " +
                        "ORDER BY avg_points DESC NULLS LAST LIMIT 10 ";

        int rowCount = esql.executeQueryString(query, season);
        System.out.println("Total row(s): " + rowCount + "\n");

        } catch(Exception e) {
                System.err.println("Query failed: " + e.getMessage());
            }
    }

    public static void AboveAverageScorers(NBADatabase esql){
        try {

        System.out.print("\tEnter Season: ");
        String season = NBADatabase.in.readLine().trim();

        if(!season.matches("\\d{4}-\\d{2}")) {
            System.out.println("Season format 'xxxx-xx' required.\n");
            return;            
        }

        String query = "SELECT p.name, ROUND(AVG(points),2) AS avg_points " +
            "FROM playergamestats pgs, player p, game g  " +
            "WHERE g.season_id = ? AND g.game_id = pgs.game_id AND pgs.player_id = p.player_id " +
            "GROUP by p.name, p.player_id " +
            "HAVING AVG(pgs.points) > (SELECT AVG(points) " +
                                      "FROM playergamestats pgs2, game g2 " +
                                      "WHERE pgs2.game_id = g2.game_id AND g2.season_id = ? ) " +
            "ORDER BY avg_points DESC NULLS LAST ";

        int rowCount = esql.executeQueryString(query, season, season);
        System.out.println("Total row(s): " + rowCount + "\n");

        } catch(Exception e) {
                System.err.println("Query failed: " + e.getMessage());
            }
    }

    public static void UndefeatedHomeTeams(NBADatabase esql){
        try {

        System.out.print("\tEnter Season: ");
        String season = NBADatabase.in.readLine().trim();

        System.out.print("\tEnter Month (1-12): ");
        String month = NBADatabase.in.readLine().trim();

        System.out.print("\tEnter Year (xxxx): ");
        String year = NBADatabase.in.readLine().trim();

        if(!season.matches("\\d{4}-\\d{2}")) {
            System.out.println("Season format 'xxxx-xx' required.\n");
            return;            
        }
        if(!month.matches("([1-9]|1[0-2])")) {
            System.out.println("Month (1-12) required.\n");
            return;            
        }
        if(!year.matches("\\d{4}")) {
            System.out.println("Year format 'xxxx' required.\n");
            return;            
        }

        String query = "SELECT DISTINCT t.team_name " +
                "FROM team t, game g " +
                "WHERE g.season_id = ? AND EXTRACT(MONTH FROM g.game_date) = CAST(? AS INTEGER) AND " +
                "EXTRACT(YEAR FROM g.game_date) = CAST(? AS INTEGER) AND t.team_id = g.home_team_id AND " +
                "g.winner_team_id IS NOT NULL AND NOT EXISTS ( " +
               " SELECT 1 FROM game g2 " +
                "WHERE g2.season_id = ? AND EXTRACT(MONTH FROM g2.game_date) = CAST(? AS INTEGER) " +
                   " AND EXTRACT(YEAR FROM g2.game_date) = CAST(? AS INTEGER) AND g2.winner_team_id IS NOT NULL " +
                    "AND g2.home_team_id = t.team_id AND g2.home_team_id != g2.winner_team_id ) ";

        int rowCount = esql.executeQueryString(query, season, month, year, season, month, year);
        System.out.println("Total row(s): " + rowCount + "\n");

        } catch(Exception e) {
                System.err.println("Query failed: " + e.getMessage());
            }
    }

    public static void TeamWinRankings(NBADatabase esql){
        try {

        System.out.print("\tEnter Season: ");
        String season = NBADatabase.in.readLine().trim();

        if(!season.matches("\\d{4}-\\d{2}")) {
            System.out.println("Season format 'xxxx-xx' required.\n");
            return;            
        }

        String query = "SELECT t.team_name, ts.wins, ts.losses, " +
           " RANK() OVER (ORDER BY (100.0 * ts.wins / (ts.wins + ts.losses)) DESC) AS ranking, " +
           " ROUND((100.0 * ts.wins) / (ts.wins + ts.losses), 2) AS win_pct " +
            "FROM team t, teamseason ts WHERE (wins + losses) != 0 AND ts.season_id = ? " +
           " AND t.team_id = ts.team_id ORDER BY ranking LIMIT 10";

        int rowCount = esql.executeQueryString(query, season);
        System.out.println("Total row(s): " + rowCount + "\n");

        } catch(Exception e) {
                System.err.println("Query failed: " + e.getMessage());
            }
    }

    public static void HistoricalShootingPercentages(NBADatabase esql){
        try {

        System.out.print("\tEnter player name: ");
        String name = NBADatabase.in.readLine().trim();

        if(name.isEmpty()){
            System.out.println("Player name is required.\n");
            return;
        }

        String query = "SELECT p.name, sm.season_id, sm.fg_pct, sm.three_pt_pct, sm.ft_pct " +
                "FROM player p, shotmetrics sm WHERE LOWER(p.name) = LOWER(?) " +
               " AND p.player_id = sm.player_id ORDER BY sm.season_id DESC LIMIT 10 ";

        int rowCount = esql.executeQueryString(query, name);
        System.out.println("Total row(s): " + rowCount + "\n");

        } catch(Exception e) {
                System.err.println("Query failed: " + e.getMessage());
            }
    }
}