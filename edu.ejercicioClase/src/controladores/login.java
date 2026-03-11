package controladores;

import java.awt.EventQueue;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class login extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField textField;
    private JTextField textField_1;

    private int intentos = 3; // ahora sí funciona

    Conexion db = new Conexion();
    Connection con = db.getConnection();

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    login frame = new login();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public login() {

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 450, 300);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        JLabel lblNewLabel = new JLabel("LOGIN");
        lblNewLabel.setFont(new Font("Tahoma", Font.PLAIN, 21));
        lblNewLabel.setBounds(182, 21, 100, 49);
        contentPane.add(lblNewLabel);

        textField = new JTextField();
        textField.setBounds(141, 81, 151, 32);
        contentPane.add(textField);
        textField.setColumns(10);

        textField_1 = new JTextField();
        textField_1.setColumns(10);
        textField_1.setBounds(141, 142, 151, 32);
        contentPane.add(textField_1);

        JLabel lblUsuario = new JLabel("USUARIO:");
        lblUsuario.setBounds(70, 90, 67, 14);
        contentPane.add(lblUsuario);

        JLabel lblClave = new JLabel("CLAVE:");
        lblClave.setBounds(81, 151, 67, 14);
        contentPane.add(lblClave);

        JButton btnLogin = new JButton("LOGIN");
        btnLogin.setFont(new Font("Tahoma", Font.PLAIN, 13));
        btnLogin.setBounds(171, 203, 100, 32);
        contentPane.add(btnLogin);

        btnLogin.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {

                String usuario = textField.getText();
                String contrasenia = textField_1.getText();

                String sql = "SELECT * FROM usuario WHERE nombre = ? AND contrasenia = ?";

                try {
                    PreparedStatement ps = con.prepareStatement(sql);
                    ps.setString(1, usuario);
                    ps.setString(2, contrasenia);

                    ResultSet rs = ps.executeQuery();

                    if (rs.next()) {
                        JOptionPane.showMessageDialog(null, "Bienvenido " + usuario + "!");
                        // Abrir ventana principal
                         PanelPrincipal principal = new PanelPrincipal("usuario");
                        principal.setVisible(true);
                        
                        // Cerrar ventana login
                        dispose();
                    } else {
                        intentos--;
                        if (intentos > 0) {
                            JOptionPane.showMessageDialog(null, 
                                "Usuario o contraseña incorrectos.\nTe quedan " + intentos + " intentos.");
                        } else {
                            JOptionPane.showMessageDialog(null, 
                                "Has superado el número de intentos.");
                            System.exit(0);
                        }
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
        });
    }
}
