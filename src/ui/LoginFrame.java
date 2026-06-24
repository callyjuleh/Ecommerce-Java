package src.ui;

import src.db.DatabaseConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton btnLogin;
   
    
    private UIElements elements = new UIElements();

    public LoginFrame() {
        elements.loadFonts();
        setTitle("Login - E-Commerce");
        setSize(840, 480);
        setLayout(new GridBagLayout());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        GridBagConstraints cons = new GridBagConstraints();
        cons.fill = GridBagConstraints.BOTH;


        // ==== Left panel: Title section ====
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(null);

        ImageIcon ecommerceIcon = new ImageIcon("util/icons/ecommerce_logo.png");
        JLabel ecommerceLogo = new JLabel(ecommerceIcon);       
        leftPanel.add(ecommerceLogo);
        ecommerceLogo.setBounds(30, 100, 80, 80);

        JLabel introTxt = new JLabel("Welcome to");
        leftPanel.add(introTxt);
        introTxt.setBounds(40, 170, 250, 50);
        introTxt.setFont(elements.header2Font);

        JLabel titleTxt = new JLabel("E-Commerce Hub");
        leftPanel.add(titleTxt);
        titleTxt.setBounds(40, 200, 420, 50);
        titleTxt.setForeground(new Color(128, 0, 0));
        titleTxt.setFont(elements.headerFont);

        JSeparator line = new JSeparator();
        line.setBounds(40, 250, 400, 10);
        leftPanel.add(line);

        JLabel infoTxt = new JLabel("Your hub for products and transactions");
        leftPanel.add(infoTxt);
        infoTxt.setBounds(40, 240, 420, 50);
        infoTxt.setForeground(Color.BLACK);
        infoTxt.setFont(elements.bodyFont);

        cons.weightx = 2;
        cons.weighty = 1;
        cons.gridx = 0; cons.gridy = 0;
        add(leftPanel, cons);


        // ==== Right panel: Login area ====
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(null);
        rightPanel.setBackground(new Color(128, 0, 0));

        JLabel usernameTxt = new JLabel("Username");
        rightPanel.add(usernameTxt);
        usernameTxt.setBounds(40, 120, 200, 20);
        usernameTxt.setForeground(Color.WHITE);
        usernameTxt.setFont(elements.bodyFontBold);

        txtUser = new JTextField();
        rightPanel.add(txtUser);
        txtUser.setBounds(40, 145, 200, 30);
        txtUser.setBackground(Color.WHITE);
        txtUser.setFont(elements.bodyFont);

        JLabel passwordTxt = new JLabel("Password");
        rightPanel.add(passwordTxt);
        passwordTxt.setBounds(40, 195, 200, 20);
        passwordTxt.setForeground(Color.WHITE);
        passwordTxt.setFont(elements.bodyFontBold);

        txtPass = new JPasswordField();
        rightPanel.add(txtPass);
        txtPass.setBounds(40, 220, 200, 30);
        txtPass.setBackground(Color.WHITE);
        txtPass.setFont(elements.bodyFont);

        btnLogin = new JButton("Login");
        rightPanel.add(btnLogin);
        btnLogin.setBounds(40, 280, 200, 30);
        btnLogin.setBackground(Color.WHITE);
        btnLogin.setForeground(UIElements.Maroon);
        btnLogin.setFont(elements.bodyFontBold);

        JPanel bgCover = new JPanel();
        bgCover.setBackground(UIElements.WhiteTranslucent);
        bgCover.setBounds(0, 0, 840, 480);
        leftPanel.add(bgCover);

        ImageIcon bg = new ImageIcon("util/icons/background.png");
        JLabel background = new JLabel(bg);
        background.setBounds(0, 0, 840, 480);
        leftPanel.add(background);

        cons.weightx = 1;
        cons.weighty = 1;
        cons.gridx = 2;
        add(rightPanel, cons);

        btnLogin.addActionListener(e -> login());

        setVisible(true);
    }

    private void login() {
        String username = txtUser.getText().trim();
        String password = new String(txtPass.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.");
            return;
        }

        String sql = "SELECT * FROM users WHERE username=? AND password=?";

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Cannot connect to database!");
                return;
            }

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");
                JOptionPane.showMessageDialog(this, "Login successful! Role: " + role);
                dispose();

                if ("seller".equalsIgnoreCase(role)) {
                    new MenuFrame();   // redirect seller
                } else {
                    new MenuFrame(); // redirect customer
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
