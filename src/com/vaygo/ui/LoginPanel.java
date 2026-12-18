package com.vaygo.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.vaygo.exceptions.VaygoAuthException;
import com.vaygo.model.User;
import com.vaygo.service.AuthService;
import com.vaygo.util.AppExecutor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * VAYGO Login Panel — Modern split-screen auth with animated route hero,
 * segmented Sign In / Create Account switcher, and 1-click demo profile cards.
 */
public class LoginPanel extends JPanel {
    private final VaygoGUI mainApp;
    private final AuthService authService;

    private final CardLayout authCardLayout = new CardLayout();
    private final JPanel authCards = new JPanel(authCardLayout);
    private final AtomicBoolean authInProgress = new AtomicBoolean(false);
    private JButton btnTabSignIn, btnTabRegister;

    // Sign In fields
    private JTextField txtLoginEmail;
    private JPasswordField txtLoginPassword;
    private JLabel lblLoginStatus;

    // Register fields
    private JTextField txtRegName, txtRegEmail, txtRegPhone, txtCollege, txtStudentId;
    private JPasswordField txtRegPassword;
    private JComboBox<String> comboRole, comboGender;
    private JLabel lblRegStatus;

    public LoginPanel(VaygoGUI mainApp, AuthService authService) {
        this.mainApp = mainApp;
        this.authService = authService;
        setLayout(new GridLayout(1, 2));
        setBackground(UIUtils.BG_LIGHT);
        initComponents();
    }

    private void initComponents() {
        add(new HeroPanel());

        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(UIUtils.BG_LIGHT);
        rightPanel.setBorder(new EmptyBorder(24, 36, 24, 36));

        JPanel authContainer = UIUtils.createCardPanel(18);
        authContainer.setLayout(new BorderLayout(0, 18));
        authContainer.setPreferredSize(new Dimension(460, 560));
        authContainer.setBorder(new EmptyBorder(26, 28, 24, 28));

        // Segmented Switcher
        JPanel switcher = new JPanel(new GridLayout(1, 2, 6, 0));
        switcher.setBackground(UIUtils.BG_SECTION);
        switcher.setBorder(new EmptyBorder(4, 4, 4, 4));

        btnTabSignIn = createSwitchButton("Sign In", true);
        btnTabRegister = createSwitchButton("Create Account", false);

        btnTabSignIn.addActionListener(e -> switchTab(true));
        btnTabRegister.addActionListener(e -> switchTab(false));

        switcher.add(btnTabSignIn);
        switcher.add(btnTabRegister);
        authContainer.add(switcher, BorderLayout.NORTH);

        authCards.setOpaque(false);
        authCards.add(buildSignInForm(), "SIGNIN");
        authCards.add(buildRegisterForm(), "REGISTER");
        authContainer.add(authCards, BorderLayout.CENTER);

        rightPanel.add(authContainer);
        add(rightPanel);
    }

    private JButton createSwitchButton(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setFont(UIUtils.FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));
        styleSwitchButton(btn, active);
        return btn;
    }

    private void styleSwitchButton(JButton btn, boolean active) {
        btn.setBackground(active ? Color.WHITE : UIUtils.BG_SECTION);
        btn.setForeground(active ? UIUtils.PRIMARY_NAVY : UIUtils.TEXT_MUTED);
        btn.setOpaque(true);
    }

    private void switchTab(boolean signIn) {
        styleSwitchButton(btnTabSignIn, signIn);
        styleSwitchButton(btnTabRegister, !signIn);
        authCardLayout.show(authCards, signIn ? "SIGNIN" : "REGISTER");
    }

    // ─── Sign In Form ────────────────────────────────────────────────────────
    private JPanel buildSignInForm() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Welcome back");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.PRIMARY_NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Sign in with your Chitkara University credentials");
        sub.setFont(UIUtils.FONT_SMALL);
        sub.setForeground(UIUtils.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtLoginEmail = new JTextField("aarav.driver@chitkara.edu.in");
        txtLoginEmail.setFont(UIUtils.FONT_REGULAR);
        txtLoginEmail.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "name.roll@chitkara.edu.in");
        txtLoginEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtLoginEmail.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtLoginPassword = new JPasswordField("pass123");
        txtLoginPassword.setFont(UIUtils.FONT_REGULAR);
        txtLoginPassword.putClientProperty("JPasswordField.showRevealButton", true);
        txtLoginPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtLoginPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblLoginStatus = new JLabel(" ");
        lblLoginStatus.setFont(UIUtils.FONT_SMALL);
        lblLoginStatus.setForeground(UIUtils.ACCENT_ROSE);
        lblLoginStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnSignIn = UIUtils.createPrimaryButton("Sign In  →");
        btnSignIn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSignIn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnSignIn.addActionListener(e -> performLogin(txtLoginEmail.getText(), new String(txtLoginPassword.getPassword())));
        txtLoginPassword.addActionListener(e -> btnSignIn.doClick());

        // Demo Profile Cards
        JLabel demoHeader = new JLabel("INSTANT 1-CLICK DEMO ACCESS");
        demoHeader.setFont(UIUtils.FONT_BADGE);
        demoHeader.setForeground(UIUtils.TEXT_MUTED);
        demoHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel demoGrid = new JPanel(new GridLayout(1, 3, 8, 0));
        demoGrid.setOpaque(false);
        demoGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        demoGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        demoGrid.add(createDemoCard("🚗 Driver", "Aarav", "aarav.driver@chitkara.edu.in", "pass123", UIUtils.ACCENT_TEAL));
        demoGrid.add(createDemoCard("🎒 Passenger", "Rohan", "rohan.pass@chitkara.edu.in", "pass123", UIUtils.ACCENT_VIOLET));
        demoGrid.add(createDemoCard("🛡️ Admin", "Campus", "admin@chitkara.edu.in", "admin123", UIUtils.ACCENT_AMBER));

        p.add(title);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        p.add(Box.createVerticalStrut(20));

        JLabel lEmail = UIUtils.createFieldLabel("University Email");
        lEmail.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lEmail);
        p.add(Box.createVerticalStrut(6));
        p.add(txtLoginEmail);
        p.add(Box.createVerticalStrut(14));

        JLabel lPass = UIUtils.createFieldLabel("Password");
        lPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lPass);
        p.add(Box.createVerticalStrut(6));
        p.add(txtLoginPassword);
        p.add(Box.createVerticalStrut(10));

        p.add(lblLoginStatus);
        p.add(Box.createVerticalStrut(10));
        p.add(btnSignIn);
        p.add(Box.createVerticalStrut(24));
        p.add(UIUtils.createSeparator());
        p.add(Box.createVerticalStrut(16));
        p.add(demoHeader);
        p.add(Box.createVerticalStrut(10));
        p.add(demoGrid);
        p.add(Box.createVerticalGlue());

        return p;
    }

    private JButton createDemoCard(String role, String name, String email, String pass, Color accent) {
        JButton btn = new JButton("<html><center><b>" + role + "</b><br><span style='color:#64748b;font-size:10px'>" + name + "</span></center></html>");
        btn.setFont(UIUtils.FONT_SMALL);
        btn.setBackground(UIUtils.BG_LIGHT);
        btn.setForeground(UIUtils.TEXT_DARK);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 1, true),
                new EmptyBorder(6, 6, 6, 6)
        ));
        btn.addActionListener(e -> {
            txtLoginEmail.setText(email);
            txtLoginPassword.setText(pass);
            performLogin(email, pass);
        });
        return btn;
    }

    // ─── Register Form ───────────────────────────────────────────────────────
    private JPanel buildRegisterForm() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Join Campus Carpool");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.PRIMARY_NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Create your verified student account in seconds");
        sub.setFont(UIUtils.FONT_SMALL);
        sub.setForeground(UIUtils.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel grid = new JPanel(new GridLayout(4, 2, 10, 10));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));

        txtRegName = UIUtils.createTextField("Full Name");
        comboRole = new JComboBox<>(new String[]{"PASSENGER", "DRIVER", "ADMIN"});
        txtRegEmail = UIUtils.createTextField("name@chitkara.edu.in");
        txtRegPhone = UIUtils.createTextField("10-digit mobile");
        txtCollege = new JTextField("Chitkara University");
        txtStudentId = UIUtils.createTextField("e.g. 2210990123");
        txtRegPassword = new JPasswordField();
        txtRegPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Min 4 characters");
        comboGender = new JComboBox<>(new String[]{"FEMALE", "MALE", "OTHER"});

        grid.add(labeledField("Full Name", txtRegName));
        grid.add(labeledField("I want to join as", comboRole));
        grid.add(labeledField("University Email", txtRegEmail));
        grid.add(labeledField("Phone Number", txtRegPhone));
        grid.add(labeledField("College / Campus", txtCollege));
        grid.add(labeledField("Student Roll ID", txtStudentId));
        grid.add(labeledField("Password", txtRegPassword));
        grid.add(labeledField("Gender (Women Safety)", comboGender));

        lblRegStatus = new JLabel(" ");
        lblRegStatus.setFont(UIUtils.FONT_SMALL);
        lblRegStatus.setForeground(UIUtils.ACCENT_ROSE);
        lblRegStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnCreate = UIUtils.createSuccessButton("Create Account  →");
        btnCreate.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCreate.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnCreate.addActionListener(e -> performRegister());

        p.add(title);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        p.add(Box.createVerticalStrut(18));
        p.add(grid);
        p.add(Box.createVerticalStrut(10));
        p.add(lblRegStatus);
        p.add(Box.createVerticalStrut(10));
        p.add(btnCreate);
        p.add(Box.createVerticalGlue());

        return p;
    }

    private JPanel labeledField(String label, JComponent field) {
        JPanel box = new JPanel(new BorderLayout(0, 4));
        box.setOpaque(false);
        box.add(UIUtils.createFieldLabel(label), BorderLayout.NORTH);
        box.add(field, BorderLayout.CENTER);
        return box;
    }

    private void performLogin(String email, String password) {
        if (!authInProgress.compareAndSet(false, true)) return;
        lblLoginStatus.setForeground(UIUtils.TEXT_MUTED);
        lblLoginStatus.setText("Signing in...");
        AppExecutor.supplyAsync(
                () -> authService.login(email, password),
                user -> {
                    authInProgress.set(false);
                    lblLoginStatus.setForeground(UIUtils.ACCENT_ROSE);
                    lblLoginStatus.setText(" ");
                    mainApp.onUserLoggedIn(user);
                },
                ex -> {
                    authInProgress.set(false);
                    lblLoginStatus.setForeground(UIUtils.ACCENT_ROSE);
                    if (ex instanceof VaygoAuthException) {
                        lblLoginStatus.setText("✗  " + ex.getMessage());
                    } else {
                        lblLoginStatus.setText("✗  Database offline. Click 'DB Offline' in top bar to setup.");
                    }
                }
        );
    }

    private void performRegister() {
        if (!authInProgress.compareAndSet(false, true)) return;
        lblRegStatus.setForeground(UIUtils.TEXT_MUTED);
        lblRegStatus.setText("Creating account...");
        String name = txtRegName.getText().trim();
        String email = txtRegEmail.getText().trim();
        String phone = txtRegPhone.getText().trim();
        String role = (String) comboRole.getSelectedItem();
        String college = txtCollege.getText().trim();
        String studentId = txtStudentId.getText().trim();
        String pass = new String(txtRegPassword.getPassword());
        String gender = (String) comboGender.getSelectedItem();

        AppExecutor.supplyAsync(
                () -> {
                    User user = authService.register(name, email, phone, pass, role, college, studentId);
                    user.setGender(gender);
                    com.vaygo.database.DBConnection.executeUpdate("UPDATE users SET gender = ? WHERE user_id = ?", gender, user.getUserId());
                    return user;
                },
                user -> {
                    authInProgress.set(false);
                    lblRegStatus.setForeground(UIUtils.ACCENT_ROSE);
                    lblRegStatus.setText(" ");
                    UIUtils.showToast(mainApp, "Welcome to VAYGO, " + user.getName() + "!", true);
                    mainApp.onUserLoggedIn(user);
                },
                ex -> {
                    authInProgress.set(false);
                    lblRegStatus.setForeground(UIUtils.ACCENT_ROSE);
                    if (ex instanceof VaygoAuthException) {
                        lblRegStatus.setText("✗  " + ex.getMessage());
                    } else {
                        lblRegStatus.setText("✗  Registration failed: " + ex.getMessage());
                    }
                }
        );
    }

    // ─── Animated Hero Panel ─────────────────────────────────────────────────
    private static class HeroPanel extends JPanel {
        private float phase = 0f;
        private final double[][] nodes = new double[14][4];

        HeroPanel() {
            Random rand = new Random(42);
            for (int i = 0; i < nodes.length; i++) {
                nodes[i][0] = rand.nextDouble();
                nodes[i][1] = rand.nextDouble();
                nodes[i][2] = (rand.nextDouble() - 0.5) * 0.002;
                nodes[i][3] = (rand.nextDouble() - 0.5) * 0.002;
            }
            new Timer(40, e -> {
                phase += 0.03f;
                for (double[] n : nodes) {
                    n[0] += n[2]; n[1] += n[3];
                    if (n[0] < 0.05 || n[0] > 0.95) n[2] = -n[2];
                    if (n[1] < 0.05 || n[1] > 0.95) n[3] = -n[3];
                }
                repaint();
            }).start();

            setLayout(new GridBagLayout());
            setBorder(new EmptyBorder(40, 48, 40, 48));

            JPanel content = new JPanel();
            content.setOpaque(false);
            content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

            JLabel pill = UIUtils.createPillBadge("CAMPUS MOBILITY • CHITKARA UNIVERSITY",
                    new Color(6, 182, 212, 45), new Color(165, 243, 252));
            pill.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel headline = new JLabel("<html><span style='color:white;font-size:30px;font-weight:bold'>"
                    + "Share the Ride.<br>Cut the Cost.<br><span style='color:#22d3ee'>Save the Planet.</span></span></html>");
            headline.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel desc = new JLabel("<html><span style='color:#cbd5e1;font-size:13px'>"
                    + "Connect with verified classmates heading your way.<br>"
                    + "Smart route matching, transparent fare splitting, and real-time eco impact.</span></html>");
            desc.setAlignmentX(Component.LEFT_ALIGNMENT);

            content.add(pill);
            content.add(Box.createVerticalStrut(20));
            content.add(headline);
            content.add(Box.createVerticalStrut(14));
            content.add(desc);
            content.add(Box.createVerticalStrut(28));
            content.add(featureRow("🛡️", "Verified Campus Peers", "Only university students with trust scores"));
            content.add(Box.createVerticalStrut(12));
            content.add(featureRow("🛣️", "Smart Waypoint Matching", "Matches pickups along the driver's route"));
            content.add(Box.createVerticalStrut(12));
            content.add(featureRow("🌿", "Live CO₂ Impact", "Track carbon saved on every shared ride"));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            add(content, gbc);
        }

        private JPanel featureRow(String icon, String title, String sub) {
            JPanel row = new JPanel(new BorderLayout(12, 2));
            row.setOpaque(false);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(420, 46));

            JLabel ico = new JLabel(icon, SwingConstants.CENTER);
            ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
            ico.setPreferredSize(new Dimension(36, 36));

            JLabel t = new JLabel(title);
            t.setFont(UIUtils.FONT_BOLD);
            t.setForeground(Color.WHITE);

            JLabel s = new JLabel(sub);
            s.setFont(UIUtils.FONT_SMALL);
            s.setForeground(new Color(148, 163, 184));

            JPanel txt = new JPanel(new GridLayout(2, 1));
            txt.setOpaque(false);
            txt.add(t);
            txt.add(s);

            row.add(ico, BorderLayout.WEST);
            row.add(txt, BorderLayout.CENTER);
            return row;
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            GradientPaint gp = new GradientPaint(0, 0, UIUtils.PRIMARY_DARK, getWidth(), getHeight(), new Color(24, 24, 66));
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());

            // Subtle glowing route network in background
            int w = getWidth(), h = getHeight();
            g2.setStroke(new BasicStroke(1.2f));
            for (int i = 0; i < nodes.length; i++) {
                double x1 = nodes[i][0] * w, y1 = nodes[i][1] * h;
                for (int j = i + 1; j < nodes.length; j++) {
                    double x2 = nodes[j][0] * w, y2 = nodes[j][1] * h;
                    double dist = Math.hypot(x1 - x2, y1 - y2);
                    if (dist < 170) {
                        int alpha = (int) (45 * (1 - dist / 170));
                        g2.setColor(new Color(34, 211, 238, alpha));
                        g2.drawLine((int) x1, (int) y1, (int) x2, (int) y2);
                    }
                }
                g2.setColor(new Color(34, 211, 238, 70));
                g2.fill(new Ellipse2D.Double(x1 - 3, y1 - 3, 6, 6));
            }

            // Bottom subtle wave
            GeneralPath wave = new GeneralPath();
            wave.moveTo(0, h);
            for (int x = 0; x <= w; x += 6) {
                wave.lineTo(x, h - 24 - 10 * Math.sin(x * 0.012 + phase));
            }
            wave.lineTo(w, h);
            wave.closePath();
            g2.setColor(new Color(6, 182, 212, 22));
            g2.fill(wave);
            g2.dispose();
        }
    }
}
