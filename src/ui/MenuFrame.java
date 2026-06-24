package src.ui;

import javax.swing.*;

import src.ui.seller.ProductFrame;

import java.awt.*;

public class MenuFrame extends JFrame {

    private UIElements elements = new UIElements();

    public MenuFrame() {
        elements.loadFonts();
        setTitle("Menu");
        setSize(1280, 720);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ==== Welcome screen ====
        ImageIcon user = new ImageIcon("util/icons/user.png");
        JLabel userIcon = new JLabel(user, SwingConstants.CENTER);
        userIcon.setBounds(540, 60, 200, 200);
        add(userIcon);

        JLabel lblSubHead = new JLabel("E-COMMERCE HUB", SwingConstants.CENTER);
        lblSubHead.setForeground(Color.WHITE);
        lblSubHead.setFont(elements.header2Font);
        lblSubHead.setBounds(440, 290, 400, 50);
        add(lblSubHead);

        JLabel lblMainTitle = new JLabel("Welcome, admin!", SwingConstants.CENTER);
        lblMainTitle.setForeground(Color.WHITE);
        lblMainTitle.setFont(elements.headerFont);
        lblMainTitle.setBounds(340, 315, 600, 80);
        add(lblMainTitle);

        JPanel bgCover = new JPanel();
        bgCover.setBackground(UIElements.MaroonAlpha);
        bgCover.setBounds(0, 0, 1280, 480);
        add(bgCover);

        ImageIcon bg = new ImageIcon("util/icons/background.png");
        JLabel background = new JLabel(bg);
        background.setBounds(0, 0, 1280, 480);
        add(background);

        // ==== Action buttons ====

        JButton btnProducts = new JButton("Manage Products");
        btnProducts.setForeground(Color.WHITE);
        btnProducts.setBackground(UIElements.Maroon);
        btnProducts.setFont(elements.bodyFontBold);
        btnProducts.setBounds(440, 540, 400, 45);
        add(btnProducts);

        JButton btnLogout = new JButton("Log out");
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setBackground(UIElements.Maroon);
        btnLogout.setFont(elements.bodyFontBold);
        btnLogout.setBounds(440, 600, 400, 45);
        add(btnLogout);

        // ===== Button Actions =====
        btnProducts.addActionListener(e -> {
            dispose();
            new ProductFrame();
        });

        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        setVisible(true);
    }
}