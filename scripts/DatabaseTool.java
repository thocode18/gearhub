import java.sql.*;
/** Local-only portable PostgreSQL bootstrap. Never drops or overwrites a database. */
class DatabaseTool {
 public static void main(String[] args) throws Exception {
  try(var connection=DriverManager.getConnection("jdbc:postgresql://127.0.0.1:55432/postgres","gearhub","")) {
   for(String name:new String[]{"gearhub","gearhub_test"}) {
    try(var statement=connection.createStatement()){statement.executeUpdate("create database "+name);System.out.println("Created "+name);}
    catch(SQLException e){if(!"42P04".equals(e.getSQLState()))throw e;System.out.println(name+" already exists");}
   }
  }
 }
}
