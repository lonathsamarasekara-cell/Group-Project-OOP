package bms.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import bms.dao.UserDAO;
import bms.model.User;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnClear;
    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Bank Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel brand = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, UI.PRIMARY, getWidth(), getHeight(), UI.DARK));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        brand.setPreferredSize(new Dimension(320, 440));
        JPanel brandText = new JPanel(new GridLayout(0, 1, 0, 6));
        brandText.setOpaque(false);
        brandText.add(UI.label("Bank Management", Font.BOLD, 26, Color.WHITE));
        brandText.add(UI.label("System", Font.BOLD, 26, Color.WHITE));
        brandText.add(UI.label("Safe. Simple. Secure.", Font.PLAIN, 14, new Color(0xBFDBFE)));
        brand.add(brandText);

        txtUsername = new JTextField(20);
        UI.placeholder(txtUsername, "Enter your username");
        txtPassword = new JPasswordField(20);
        UI.placeholder(txtPassword, "Enter your password");
        txtPassword.putClientProperty("FlatLaf.style", "showRevealButton: true");
        btnLogin = UI.primary("Login");
        btnClear = UI.button("Clear");

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 8, 4, 8);
        form.add(UI.label("Welcome back", Font.BOLD, 24, UI.DARK), at(gbc, 0, 4));
        form.add(UI.label("Sign in to your account", Font.PLAIN, 13, UI.MUTED), at(gbc, 1, 16));
        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        UI.field(fields, "USERNAME", txtUsername, 0, 0, 1);
        UI.field(fields, "PASSWORD", txtPassword, 0, 1, 1);
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(fields, at(gbc, 2, 0));
        JPanel buttons = new JPanel(new GridLayout(2, 1, 0, 8));
        buttons.setOpaque(false);
        buttons.add(btnLogin);
        buttons.add(btnClear);
        gbc.insets = new Insets(16, 8, 0, 8);
        form.add(buttons, at(gbc, 3, 0));

        btnLogin.addActionListener(e -> btnLoginActionPerformed());
        btnClear.addActionListener(e -> {
            txtUsername.setText("");
            txtPassword.setText("");
            txtUsername.requestFocus();
        });
        getRootPane().setDefaultButton(btnLogin);

        add(brand, BorderLayout.WEST);
        add(form, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    private static GridBagConstraints at(GridBagConstraints gbc, int row, int bottom) {
        gbc.gridy = row;
        if (bottom > 0) {
            gbc.insets = new Insets(0, 8, bottom, 8);
        }
        return gbc;
    }

    private void btnLoginActionPerformed() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = userDAO.authenticate(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid username or password, or account is inactive.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                new AdminDashboardFrame(user).setVisible(true);
            } else {
                new CustomerDashboardFrame(user).setVisible(true);
            }
            this.dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    public static void main(String[] args) {
        UI.setup();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
