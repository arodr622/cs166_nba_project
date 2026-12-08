import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.io.File;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

public class NBADatabase{
  private Connection _connection = null;
  static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));

  /**
  * Creates a new instance of EmbeddedSQL
  *
  * @param hostname the MySQL or PostgreSQL server hostname
  * @param database the name of the database
  * @param username the user name used to login to the database
  * @param password the user login password
  * @throws java.sql.SQLException when failed to make a connection.
  */

  public NBADatabase(String dbname, String dbport, String user, String passwd) throws SQLException {
    System.out.print("Connecting to database...");

    try{
        String url = "jdbc:postgresql://localhost:" + dbport + "/" + dbname;
        System.out.println ("Connection URL: " + url + "\n");

        this._connection = DriverManager.getConnection(url, user, passwd);
        System.out.println("Done");
    }catch (Exception e){
        System.err.println("Error - Unable to Connect to Database: " + e.getMessage() );
        System.out.println("Make sure you started postgres on this machine");
        System.exit(-1);
    }
  }

  /**
  * Method to execute an update SQL statement.  Update SQL instructions
  * includes CREATE, INSERT, UPDATE, DELETE, and DROP.
  *
  * @param sql the input SQL string
  * @throws java.sql.SQLException when update failed
  */
  public void executeUpdate (String sql) throws SQLException {
    Statement stmt = this._connection.createStatement ();
    stmt.executeUpdate (sql);
    stmt.close ();
  }

  public void executeUpdate(String sql, Object... params) throws SQLException{
    PreparedStatement ps = this._connection.prepareStatement(sql);

    for(int i = 0; i < params.length; i++){
      ps.setObject(i+1, params[i]);
    }

    ps.executeUpdate();
    ps.close();
  }

  /**
  * Method to execute an input query SQL instruction (i.e. SELECT).  This
  * method issues the query to the DBMS and outputs the results to
  * standard out.
  *
  * @param query the input query string
  * @return the number of rows returned
  * @throws java.sql.SQLException when failed to execute the query
  */
  public int executeQuery (String query) throws SQLException {
    // creates a statement object
    Statement stmt = this._connection.createStatement ();

    // issues the query instruction
    ResultSet rs = stmt.executeQuery (query);

    int rowCount = printResult(rs);
    stmt.close ();
    return rowCount;
  }

  public int executeQuery(String query, Object... params) throws SQLException{
    PreparedStatement ps = this._connection.prepareStatement(query);

    for(int i = 0; i < params.length; i++){
      ps.setObject(i+1, params[i]);
    }

    ResultSet rs = ps.executeQuery();
    int rowCount = printResult(rs);
    ps.close();
    return rowCount;
  }

  //moved from executeQuery(string query) from lab6 to its own function
  private int printResult (ResultSet rs) throws SQLException {
    // obtains the metadata object for the returned result set.
    ResultSetMetaData rsmd = rs.getMetaData ();
    int numCol = rsmd.getColumnCount ();
    int rowCount = 0;

    // iterates through the result set and output them to standard out.
    boolean outputHeader = true;
    while (rs.next()){
      if(outputHeader){
        for(int i = 1; i <= numCol; i++){
          System.out.print(rsmd.getColumnName(i) + "\t");
        }
        System.out.println();
        outputHeader = false;
      }
      for (int i=1; i<=numCol; ++i)
        System.out.print (rs.getString (i) + "\t");
      System.out.println ();
      ++rowCount;
    }
    return rowCount;
  }

  public int executeQueryString(String query, String... params) throws SQLException {
      PreparedStatement stmt = this._connection.prepareStatement(query);
            for (int i=0; i<params.length; ++i)
                stmt.setString(i + 1, params[i]);
      ResultSet rs = stmt.executeQuery();

    // obtains the metadata object for the returned result set.
    ResultSetMetaData rsmd = rs.getMetaData ();
    int numCol = rsmd.getColumnCount ();
    int rowCount = 0;

    int[] columnWidths = new int[numCol];
    List<String[]> rows = new ArrayList<>();

    // initializes each column's minimum width to the length of its header
    for (int i = 1; i <= numCol; ++i) {
    columnWidths[i - 1] = rsmd.getColumnLabel(i).length();
    }

    // Stores result rows and calculates the maximum width of each column
    while (rs.next()) {
        String[] row = new String[numCol];

        for (int i = 1; i <= numCol; ++i) {
            String value = rs.getString(i);

            if (value == null) {
                value = "NULL";
            }

            row[i - 1] = value;

            columnWidths[i - 1] = Math.max(
                columnWidths[i - 1], value.length()
            );
        }

    rows.add(row);
    ++rowCount;
}

    if (rowCount > 0) {
        for (int i = 1; i <= numCol; ++i) {
            System.out.printf(
                "%-" + (columnWidths[i - 1] + 3) + "s",
                rsmd.getColumnLabel(i)
            );
        }
        System.out.println();

        for (int i = 0; i < numCol; ++i) {
          for (int j = 0; j < columnWidths[i] + 3; ++j) {
              System.out.print("-");
              }
        }
      System.out.println();

      for (String[] row : rows) {
        for (int i = 0; i < numCol; ++i) {
          System.out.printf(
             "%-" + (columnWidths[i] + 3) + "s",
             row[i]
         );
      }
      System.out.println();
}
    }
    stmt.close ();
    return rowCount;
  }

  /**
  * Runs a query whose first column of the first row is a number
  * (e.g. SELECT COUNT(*) ...) and returns it, without printing anything.
  */
  public int executeCount(String query, String... params) throws SQLException {
    PreparedStatement stmt = this._connection.prepareStatement(query);
    for (int i = 0; i < params.length; ++i)
      stmt.setString(i + 1, params[i]);
    ResultSet rs = stmt.executeQuery();
    int count = rs.next() ? rs.getInt(1) : 0;
    stmt.close();
    return count;
  }

   /**
  * Method to close the physical connection if it is open.
  */
  public void cleanup(){
    try{
      if (this._connection != null){
        this._connection.close ();
      }
    }catch (SQLException e){

    }
  }

  /**
  * The main execution method
  *
  * @param args the command line arguments this inclues the <dbname> <port> <user>
  */
  public static void main (String[] args) {
    if (args.length != 3) {
      System.err.println (
        "Usage: " +
        "java [-classpath <classpath>] " +
        NBADatabase.class.getName () +
        " <dbname> <port> <user>");
      return;
    }

    Greeting();
    NBADatabase esql = null;
    try{
      Class.forName ("org.postgresql.Driver").newInstance ();

      String dbname = args[0];
      String dbport = args[1];
      String user = args[2];
      esql = new NBADatabase (dbname, dbport, user, "");

      boolean keepon = true;
      while(keepon) {
        System.out.println("MAIN MENU");
        System.out.println("---------");
        System.out.println("0. Insertion");
        System.out.println("1. Search and Retrieve Records");
        System.out.println("2. Update Records");
        System.out.println("3. Delete Records");
        System.out.println("4. Meaningful SQL Queries and Reports");
        System.out.println("9. < EXIT");

        switch (readChoice()){
          case 0: InsertMenu(esql); break;
          case 1: SearchMenu(esql); break;
          case 2: UpdateMenu(esql); break;   
          case 3: DeleteMenu(esql); break;
          case 4: QueryMenu(esql); break;                       
          case 9: keepon = false; break;
          default : System.out.println("Unrecognized choice!"); break;
        }
      }
    }catch(Exception e) {
      System.err.println (e.getMessage ());
    }finally{
      try{
        if(esql != null) {
          System.out.print("Disconnecting from database...");
          esql.cleanup ();
          System.out.println("Done\n\nBye !");
        }
      }catch (Exception e) {

      }
    }
  }

  public static void Greeting(){
    System.out.println(
      "\n\n*******************************************************\n" +
      "              NBA Player Database                      \n" +
      "*******************************************************\n");
  }

  /*
  * Reads the users choice given from the keyboard
  * @int
  **/
  public static int readChoice() {
    int input;
    do {
      System.out.print("Please make your choice: ");
      try {
        input = Integer.parseInt(in.readLine());
        break;
      }catch (Exception e) {
        System.out.println("Your input is invalid!");
        continue;
      }//end try
    }while (true);
    return input;
  }

  public static void InsertMenu(NBADatabase esql){
    boolean keepon = true;
    while(keepon) {
      System.out.println("\nINSERTION MENU");
      System.out.println("--------------");
      System.out.println("0. Insert a new team");
      System.out.println("1. Insert a new player");
      System.out.println("2. Insert a new head coach");
      System.out.println("3. Insert a new game");
      System.out.println("4. List all teams");
      System.out.println("5. Return to main menu");

      switch (readChoice()){
        case 0: Insertions.InsertTeam(esql); break;
        case 1: Insertions.InsertPlayer(esql); break;
        case 2: Insertions.InsertHeadCoach(esql); break;
        case 3: Insertions.InsertGame(esql); break;
        case 4: Insertions.ListTeams(esql); break;
        case 5: keepon = false; break;
        default : System.out.println("Unrecognized choice!"); break;
      }
    }
    System.out.println();
  }

  public static void SearchRetrieveMenu(NBADatabase esqk){
    boolean keepon = true;
    while(keepon){
      System.out.println("\nSEARCH AND RETRIEVE MENU");
      System.out.println("--------------");
      System.out.println("0. Find a team");
      System.out.println("1. Find a team's roster");
      System.out.println("2. Find a player by name");
      System.out.println("3. Find games by team and/or date");
      System.out.println("4. Search head coaches ");
      System.out.println("5. Search head coaches ");
      System.out.println("6. Return to main menu");
    }
  }

  public static void SearchMenu(NBADatabase esql){
    boolean keepon = true;
    while(keepon) {
      System.out.println("\nSEARCH MENU");
      System.out.println("-----------");
      System.out.println("1. Search players by name");
      System.out.println("2. Search teams by name or city");
      System.out.println("3. View team roster");
      System.out.println("4. Search games by team and/or date range");
      System.out.println("5. Search head coaches");
      System.out.println("6. Filter players by position, height and weight");
      System.out.println("7. Return to main menu");

      switch (readChoice()){
        case 1: Search.SearchPlayer(esql); break;
        case 2: Search.SearchTeam(esql); break;
        case 3: Search.TeamRoster(esql); break;
        case 4: Search.SearchGames(esql); break;
        case 5: Search.SearchHeadCoach(esql); break;
        case 6: Search.FilterPlayers(esql); break;
        case 7: keepon = false; break;
        default : System.out.println("Unrecognized choice!"); break;
      }
    }
    System.out.println();
  }

  public static void DeleteMenu(NBADatabase esql){
    boolean keepon = true;
    while(keepon) {
      System.out.println("\nDELETE MENU");
      System.out.println("-----------");
      System.out.println("1. Delete a team");
      System.out.println("2. Delete a player");
      System.out.println("3. Delete a head coach");
      System.out.println("4. Delete a game");
      System.out.println("5. Return to main menu");

      switch (readChoice()){
        case 1: Delete.DeleteTeam(esql); break;
        case 2: Delete.DeletePlayer(esql); break;
        case 3: Delete.DeleteHeadCoach(esql); break;
        case 4: Delete.DeleteGame(esql); break;
        case 5: keepon = false; break;
        default : System.out.println("Unrecognized choice!"); break;
      }
    }
    System.out.println();
  }

  public static void QueryMenu(NBADatabase esql){
    boolean keepon = true;
  while(keepon){
      System.out.println("\nQUERY MENU");
      System.out.println("--------------");
      System.out.println("1. Individual player game statistics");
      System.out.println("2. Top 10 players by scoring average");
      System.out.println("3. Players exceeding overall scoring average");
      System.out.println("4. Undefeated home teams by month");
      System.out.println("5. Team rankings by win percentage");
      System.out.println("6. Historical player shooting percentages");
      System.out.println("7. Return to main menu");

      switch (readChoice()){
        case 1: Queries.PlayerGameStatistics(esql); break;
        case 2: Queries.TopScoringPlayers(esql); break;
        case 3: Queries.AboveAverageScorers(esql); break;
        case 4: Queries.UndefeatedHomeTeams(esql); break;
        case 5: Queries.TeamWinRankings(esql); break;
        case 6: Queries.HistoricalShootingPercentages(esql); break;
        case 7: keepon = false;
        break;
        default: System.out.println("Unrecognized choice!"); break;
      }
    }
  }

  public static void UpdateMenu(NBADatabase esql){
    boolean keepon = true;
    while(keepon) {
      System.out.println("\nUPDATE MENU");
      System.out.println("-----------");
      System.out.println("1. Move a player to another team");
      System.out.println("2. Set a game's winner");
      System.out.println("3. Update a head coach's record");
      System.out.println("4. Return to main menu");

      switch (readChoice()){
        case 1: Updates.MovePlayer(esql); break;
        case 2: Updates.SetGameWinner(esql); break;
        case 3: Updates.UpdateCoachRecord(esql); break;
        case 4: keepon = false; break;
        default : System.out.println("Unrecognized choice!"); break;
      }
    }
    System.out.println();
  }
}
