package controladores;


import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.border.EmptyBorder;

public class PanelPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField textFieldNombre;
    private JTextField textFieldDepartamento;
    private JTabbedPane tabbedPane;
    private String usuarioLogeado;

    private JTextPane listaEmpleadosPane; // Panel de texto para empleados
    private JButton btnAnadir;
    private JButton btnEliminar;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    PanelPrincipal frame = new PanelPrincipal("Admin"); 
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public PanelPrincipal(String usuarioLogeado) {
    	this.usuarioLogeado = usuarioLogeado;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 500, 400);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        tabbedPane = new JTabbedPane();
        tabbedPane.setBounds(10, 10, 460, 340);
        contentPane.add(tabbedPane);

        // Crear pestañas
        crearPestanaEmpleados();
        tabbedPane.addTab("Productos", makeTextPanel("Sección de productos"));
        tabbedPane.addTab("Admin", makeTextPanel("Panel de Administración"));
    }

    private void crearPestanaEmpleados() {
        JPanel panelEmpleados = new JPanel();
        panelEmpleados.setLayout(null);

        JLabel lblNombre = new JLabel("Nombre:");
        lblNombre.setBounds(10, 10, 100, 25);
        panelEmpleados.add(lblNombre);

        textFieldNombre = new JTextField();
        textFieldNombre.setBounds(120, 10, 150, 25);
        panelEmpleados.add(textFieldNombre);

        JLabel lblDepto = new JLabel("Departamento:");
        lblDepto.setBounds(10, 45, 100, 25);
        panelEmpleados.add(lblDepto);

        textFieldDepartamento = new JTextField();
        textFieldDepartamento.setBounds(120, 45, 150, 25);
        panelEmpleados.add(textFieldDepartamento);

        btnAnadir = new JButton("AÑADIR");
        btnAnadir.setBounds(10, 80, 120, 25);
        panelEmpleados.add(btnAnadir);

        btnEliminar = new JButton("ELIMINAR");
        btnEliminar.setBounds(150, 80, 120, 25);
        panelEmpleados.add(btnEliminar);
        if (usuarioLogeado == null || !usuarioLogeado.equalsIgnoreCase("Admin")) {
            btnEliminar.setEnabled(false); // Desactiva el botón si no es Admin
            btnEliminar.setToolTipText("Solo el administrador puede borrar"); 
        }
        

        listaEmpleadosPane = new JTextPane();
        listaEmpleadosPane.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(listaEmpleadosPane);
        scrollPane.setBounds(10, 120, 420, 180);
        panelEmpleados.add(scrollPane);

        

        // Acción añadir
        btnAnadir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String nom = textFieldNombre.getText();
                String dep = textFieldDepartamento.getText();
                if (!nom.isEmpty() && !dep.isEmpty()) {
                    insertarEmpleado(nom, dep);
                    actualizarListaEmpleados();
                    textFieldNombre.setText("");
                    textFieldDepartamento.setText("");
                }
            }
        });

        // Acción eliminar
        btnEliminar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String nom = textFieldNombre.getText();
                String dep = textFieldDepartamento.getText();
                if (!nom.isEmpty() && !dep.isEmpty()) {
                    eliminarEmpleado(nom, dep);
                    actualizarListaEmpleados();
                    textFieldNombre.setText("");
                    textFieldDepartamento.setText("");
                }
            }
        });

        actualizarListaEmpleados(); // carga la lista al iniciar
        tabbedPane.addTab("Empleados", panelEmpleados);
    }

    // Crear panel de texto genérico
    protected Component makeTextPanel(String texto) {
        JPanel panel = new JPanel(new BorderLayout());
        JTextPane tp = new JTextPane();
        tp.setText(texto);
        tp.setEditable(false);
        panel.add(new JScrollPane(tp), BorderLayout.CENTER);
        return panel;
    }

    // Consultar empleados de la BD
    private void actualizarListaEmpleados() {
        listaEmpleadosPane.setText(mostrarEmpleados());
    }

    // Mostrar datos de la base de datos en el panel
    private String mostrarEmpleados() {
        StringBuilder sb = new StringBuilder();
        String sql = "SELECT nombre, departamento FROM empleado ORDER BY nombre ASC"; //hacemos select d los datos a mostrar
        Conexion conexion = new Conexion();
        Connection con = conexion.getConnection(); //llamamos a la conexion
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sb.append("• ").append(rs.getString("nombre"))      
                  .append(" - ").append(rs.getString("departamento"))
                  .append("\n");
            }
        } catch (SQLException e) {
            return "Error al leer base de datos.";
        } finally {
            conexion.close();
        }
        return sb.toString().isEmpty() ? "No hay datos." : sb.toString();
    }

     /**
      * Metodo para insertar al empleado que el usuario pone y se gardan en la accion añadir, por lo cual
      * habrá que pasarle como parametro el nombre y el departamento q han puesto
      * @param nombre
      * @param departamento
      */
    private void insertarEmpleado(String nombre, String departamento) {
        String sql = "INSERT INTO empleado (nombre, departamento) VALUES (?, ?)";
        Conexion conexion = new Conexion();
        Connection con = conexion.getConnection();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
        	// Aquí abajo, los datos de los JTextFields entran en los "?" de la consulta 
            ps.setString(1, nombre);
            ps.setString(2, departamento);
            
            // Se ejecuta la orden en la base de datos
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conexion.close();
        }
    }

    /**
     * Metodo que borrara a el empleado que ponga el usuario, se guarda en el boton de eliminar, se lo pasamos
     * como parametro el nombre y dep tambien. Igual a insertar pero cambiando la consulta sql.
     * @param nombre
     * @param departamento
     */
    private void eliminarEmpleado(String nombre, String departamento) {
        String sql = "DELETE FROM empleado WHERE nombre = ? AND departamento = ?";
        Conexion conexion = new Conexion();
        Connection con = conexion.getConnection();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
        	// Aquí abajo, los datos de los JTextFields entran en los "?" de la consulta
            ps.setString(1, nombre);
            ps.setString(2, departamento);
            
         // Se ejecuta la orden en la base de datos
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conexion.close();
        }
    }
}