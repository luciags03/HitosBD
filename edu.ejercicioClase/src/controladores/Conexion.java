package controladores;

// Código conexión BD:
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
   
//Variables importantes
   private static String driver="com.mysql.jdbc.Driver";
   private static String usuario="root";
   private static String contrasena="root";
   private static String url="jdbc:mysql://localhost:3306/ejercicio1_bd";
   private Connection con =null;

   public Connection getConnection() {
try {
con = DriverManager.getConnection(url, usuario, contrasena);
System.out.println("Conectado a mysql, bienvenido ");
} catch (SQLException e) {
System.out.println("Error de conexion: " + e.getMessage());
}
return con;
}

public void close() {
try {
if (con != null) con.close();
System.out.println("Conexion cerrada");
} catch (SQLException e) {
e.printStackTrace();
}
}

}
