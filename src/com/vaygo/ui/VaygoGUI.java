package com.vaygo.ui;

import com.vaygo.config.DBConfig;
import com.vaygo.database.DBConnection;
import com.vaygo.model.Admin;
import com.vaygo.model.Driver;
import com.vaygo.model.Passenger;
import com.vaygo.model.User;
import com.vaygo.service.AuthService;
import com.vaygo.service.BookingService;
import com.vaygo.service.BookingServiceImpl;
import com.vaygo.service.RideService;
import com.vaygo.service.RideServiceImpl;
import com.vaygo.util.AppExecutor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.GeneralPath;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

/**
 * VAYGO Main Application Window — Modern SaaS shell with live DB status,
 * animated header, and role-based dashboard routing.
 */
public class VaygoGUI extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardsPanel = new JPanel(cardLayout);

    private final AuthService authService = new AuthService();
    private final RideService rideService = new RideServiceImpl();
    private final BookingService bookingService = new BookingServiceImpl();

    private JLabel lblUserBadge;
    private JLabel lblGreeting;
    private JButton btnLogout;
    private JButton btnDbStatus;
    private JPanel headerPanel;
    private float headerWave = 0f;

    public VaygoGUI() {
        super("VAYGO — Smart College Ride-Sharing Platform");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1340, 840);
        setMinimumSize(new Dimension(1120, 720));
        setLocationRelativeTo(null);

        cardsPanel.setBackground(UIUtils.BG_LIGHT);
        initComponents();
        refreshDbStatus();
        showLogin();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // ── Animated Gradient Header ─────────────────────────────────────────
        headerPanel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UIUtils.PRIMARY_DARK, getWidth(), 0, new Color(17, 24, 58));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                GeneralPath wave = new GeneralPath();
                wave.moveTo(0, getHeight());
                for (int x = 0; x <= getWidth(); x += 4) {
                    double y = getHeight() - 3 - 2 * Math.sin((x * 0.02) + headerWave);
                    wave.lineTo(x, y);
                }
                wave.lineTo(getWidth(), getHeight());
                wave.closePath();
                g2.setColor(new Color(6, 182, 212, 55));
                g2.fill(wave);
                g2.dispose();
            }
        };
        headerPanel.setOpaque(false);
        headerPanel.setPreferredSize(new Dimension(0, 62));
        headerPanel.setBorder(new EmptyBorder(0, 24, 0, 24));

        // Left: Brand
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 14));
        brandPanel.setOpaque(false);

        JLabel logoLbl = new JLabel("VAYGO");
        logoLbl.setFont(UIUtils.FONT_LOGO);
        logoLbl.setForeground(Color.WHITE);

        JLabel tagLbl = new JLabel("Your Route. Your People. Your Ride.");
        tagLbl.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        tagLbl.setForeground(new Color(148, 197, 232));

        JLabel campusBadge = UIUtils.createPillBadge("Chitkara University", new Color(6, 182, 212, 48), new Color(186, 230, 253));

        brandPanel.add(logoLbl);
        brandPanel.add(tagLbl);
        brandPanel.add(campusBadge);

        // Right: DB Status + Clock + User + Logout
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 13));
        rightPanel.setOpaque(false);

        btnDbStatus = new JButton("● Checking DB...");
        btnDbStatus.setFont(UIUtils.FONT_BADGE);
        btnDbStatus.setForeground(new Color(167, 243, 208));
        btnDbStatus.setBackground(new Color(255, 255, 255, 18));
        btnDbStatus.setFocusPainted(false);
        btnDbStatus.setBorder(new EmptyBorder(5, 12, 5, 12));
        btnDbStatus.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDbStatus.setToolTipText("Click to configure or test MySQL database connection");
        btnDbStatus.addActionListener(e -> openDatabaseSetupDialog());

        JLabel timeLbl = new JLabel(UIUtils.formatIndianClockNow());
        timeLbl.setFont(UIUtils.FONT_SMALL);
        timeLbl.setForeground(new Color(148, 163, 184));
        new Timer(1000, e -> timeLbl.setText(UIUtils.formatIndianClockNow())).start();

        lblGreeting = new JLabel("");
        lblGreeting.setFont(UIUtils.FONT_SMALL);
        lblGreeting.setForeground(new Color(148, 163, 184));

        lblUserBadge = new JLabel("");
        lblUserBadge.setFont(UIUtils.FONT_BOLD);
        lblUserBadge.setForeground(Color.WHITE);

        btnLogout = UIUtils.createDangerButton("Sign Out");
        btnLogout.addActionListener(e -> confirmLogout());
        btnLogout.setVisible(false);

        rightPanel.add(btnDbStatus);
        rightPanel.add(timeLbl);
        rightPanel.add(lblGreeting);
        rightPanel.add(lblUserBadge);
        rightPanel.add(btnLogout);

        headerPanel.add(brandPanel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        new Timer(55, e -> {
            headerWave += 0.04f;
            headerPanel.repaint();
        }).start();

        LoginPanel loginPanel = new LoginPanel(this, authService);
        cardsPanel.add(loginPanel, "LOGIN");
        add(cardsPanel, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(Color.WHITE);
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UIUtils.CARD_BORDER),
                new EmptyBorder(5, 20, 5, 20)
        ));
        JLabel leftTip = new JLabel("Tip: Click the MySQL status pill in the top bar anytime to configure or re-seed the database.");
        leftTip.setFont(UIUtils.FONT_BADGE);
        leftTip.setForeground(UIUtils.TEXT_MUTED);
        JLabel versionLbl = new JLabel("VAYGO v2.0  •  Java Swing + FlatLaf + MySQL");
        versionLbl.setFont(UIUtils.FONT_BADGE);
        versionLbl.setForeground(UIUtils.TEXT_MUTED);
        statusBar.add(leftTip, BorderLayout.WEST);
        statusBar.add(versionLbl, BorderLayout.EAST);
        add(statusBar, BorderLayout.SOUTH);
    }

    public void refreshDbStatus() {
        btnDbStatus.setText("● Checking DB...");
        btnDbStatus.setForeground(new Color(167, 243, 208));
        AppExecutor.supplyAsync(
                DBConnection::testConnection,
                ok -> {
                    if (ok) {
                        btnDbStatus.setText("● MySQL Connected");
                        btnDbStatus.setForeground(new Color(110, 231, 183));
                    } else {
                        btnDbStatus.setText("● DB Offline (Setup)");
                        btnDbStatus.setForeground(new Color(253, 164, 175));
                    }
                },
                err -> {
                    btnDbStatus.setText("● DB Offline (Setup)");
                    btnDbStatus.setForeground(new Color(253, 164, 175));
                }
        );
    }

    public void openDatabaseSetupDialog() {
        JDialog dlg = new JDialog(this, "Database Connection & Setup", true);
        dlg.setSize(460, 360);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(12, 12));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 22, 16, 22));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField txtUrl = new JTextField(DBConfig.getUrl());
        JTextField txtUser = new JTextField(DBConfig.getUser());
        JPasswordField txtPass = new JPasswordField(DBConfig.getPassword());

        gbc.gridx = 0; gbc.gridy = 0; form.add(UIUtils.createFieldLabel("JDBC URL"), gbc);
        gbc.gridy = 1; form.add(txtUrl, gbc);
        gbc.gridy = 2; form.add(UIUtils.createFieldLabel("MySQL Username"), gbc);
        gbc.gridy = 3; form.add(txtUser, gbc);
        gbc.gridy = 4; form.add(UIUtils.createFieldLabel("MySQL Password"), gbc);
        gbc.gridy = 5; form.add(txtPass, gbc);

        JLabel lblTestResult = new JLabel(" ");
        lblTestResult.setFont(UIUtils.FONT_SMALL);
        gbc.gridy = 6; form.add(lblTestResult, gbc);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        actions.setBackground(UIUtils.BG_LIGHT);

        JButton btnTest = UIUtils.createOutlinedButton("Test & Save", UIUtils.ACCENT_TEAL, UIUtils.ACCENT_TEAL);
        JButton btnInit = UIUtils.createSuccessButton("Save & Load Schema");

        btnTest.addActionListener(e -> {
            saveAndApplyDbConfig(txtUrl.getText().trim(), txtUser.getText().trim(), new String(txtPass.getPassword()));
            btnTest.setEnabled(false);
            btnInit.setEnabled(false);
            lblTestResult.setText("Testing MySQL connection...");
            lblTestResult.setForeground(UIUtils.TEXT_MUTED);
            AppExecutor.supplyAsync(
                    DBConnection::testConnection,
                    ok -> {
                        btnTest.setEnabled(true);
                        btnInit.setEnabled(true);
                        refreshDbStatus();
                        lblTestResult.setText(ok ? "✓ Connected to MySQL successfully!" : "✗ Connection failed. Check MySQL service & password.");
                        lblTestResult.setForeground(ok ? UIUtils.STATUS_SUCCESS_FG : UIUtils.STATUS_DANGER_FG);
                    },
                    err -> {
                        btnTest.setEnabled(true);
                        btnInit.setEnabled(true);
                        lblTestResult.setText("✗ Connection failed: " + err.getMessage());
                        lblTestResult.setForeground(UIUtils.STATUS_DANGER_FG);
                    }
            );
        });

        btnInit.addActionListener(e -> {
            saveAndApplyDbConfig(txtUrl.getText().trim(), txtUser.getText().trim(), new String(txtPass.getPassword()));
            btnTest.setEnabled(false);
            btnInit.setEnabled(false);
            lblTestResult.setText("Connecting & loading schema...");
            lblTestResult.setForeground(UIUtils.TEXT_MUTED);
            AppExecutor.supplyAsync(
                    () -> {
                        if (!DBConnection.testConnection()) {
                            return false;
                        }
                        DBConnection.executeSqlScript(new File("database/vaygo.sql"));
                        return true;
                    },
                    ok -> {
                        btnTest.setEnabled(true);
                        btnInit.setEnabled(true);
                        if (ok) {
                            refreshDbStatus();
                            UIUtils.showToast(this, "Database schema & sample data loaded!", true);
                            dlg.dispose();
                        } else {
                            lblTestResult.setText("✗ Cannot load schema: MySQL connection failed.");
                            lblTestResult.setForeground(UIUtils.STATUS_DANGER_FG);
                        }
                    },
                    err -> {
                        btnTest.setEnabled(true);
                        btnInit.setEnabled(true);
                        lblTestResult.setText("✗ Schema load error: " + err.getMessage());
                        lblTestResult.setForeground(UIUtils.STATUS_DANGER_FG);
                    }
            );
        });

        actions.add(btnTest);
        actions.add(btnInit);
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(actions, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void saveAndApplyDbConfig(String url, String user, String pass) {
        DBConfig.setUrl(url);
        DBConfig.setUser(user);
        DBConfig.setPassword(pass);
        try {
            Properties props = new Properties();
            props.setProperty("db.url", url);
            props.setProperty("db.user", user);
            props.setProperty("db.password", pass);
            props.setProperty("db.driver", DBConfig.getDriver());
            File f = new File("resources/db.properties");
            if (f.getParentFile() != null) f.getParentFile().mkdirs();
            try (FileOutputStream out = new FileOutputStream(f)) {
                props.store(out, "VAYGO Database Configuration");
            }
        } catch (Exception ignored) {}
    }

    public void showLogin() {
        lblUserBadge.setText("");
        lblGreeting.setText("");
        btnLogout.setVisible(false);

        for (Component comp : cardsPanel.getComponents()) {
            if (comp instanceof DriverDashboardPanel || comp instanceof PassengerDashboardPanel || comp instanceof AdminDashboardPanel) {
                cardsPanel.remove(comp);
            }
        }
        cardsPanel.revalidate();
        cardsPanel.repaint();
        cardLayout.show(cardsPanel, "LOGIN");
    }

    public void onUserLoggedIn(User user) {
        user.displayDashboard();

        String trust = String.format("%.1f", user.getTrustScore());
        lblUserBadge.setText(user.getName() + "  •  " + user.getRole() + "  •  ★ " + trust);
        lblGreeting.setText(getGreeting() + ", " + user.getName().split(" ")[0] + "!");
        btnLogout.setVisible(true);

        for (Component comp : cardsPanel.getComponents()) {
            if (comp instanceof DriverDashboardPanel || comp instanceof PassengerDashboardPanel || comp instanceof AdminDashboardPanel) {
                cardsPanel.remove(comp);
            }
        }

        if (user instanceof Driver) {
            cardsPanel.add(new DriverDashboardPanel(this, (Driver) user, rideService, bookingService), "DRIVER");
            cardLayout.show(cardsPanel, "DRIVER");
        } else if (user instanceof Passenger) {
            cardsPanel.add(new PassengerDashboardPanel(this, (Passenger) user, rideService, bookingService), "PASSENGER");
            cardLayout.show(cardsPanel, "PASSENGER");
        } else if (user instanceof Admin) {
            cardsPanel.add(new AdminDashboardPanel(this, (Admin) user), "ADMIN");
            cardLayout.show(cardsPanel, "ADMIN");
        }
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    public void confirmLogout() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to sign out of VAYGO?",
                "Sign Out", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) showLogin();
    }

    public void logout() {
        confirmLogout();
    }

    public JFrame getFrame() { return this; }

    private String getGreeting() {
        int h = LocalTime.now().getHour();
        if (h < 12) return "Good morning";
        if (h < 17) return "Good afternoon";
        return "Good evening";
    }

    public static void launch() {
        UIUtils.initializeLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            VaygoGUI gui = new VaygoGUI();
            gui.setVisible(true);
            AppExecutor.supplyAsync(
                    () -> {
                        DBConnection.initializeDatabaseIfRequired();
                        return null;
                    },
                    ignored -> gui.refreshDbStatus(),
                    ignored -> gui.refreshDbStatus()
            );
        });
    }
}
