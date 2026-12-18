package com.vaygo.ui;

import com.vaygo.dao.BookingDAO;
import com.vaygo.dao.ComplaintDAO;
import com.vaygo.dao.RideDAO;
import com.vaygo.dao.SafetyDAO;
import com.vaygo.dao.UserDAO;
import com.vaygo.database.DBConnection;
import com.vaygo.model.Admin;
import com.vaygo.model.Booking;
import com.vaygo.model.Complaint;
import com.vaygo.model.Ride;
import com.vaygo.model.User;
import com.vaygo.util.AppExecutor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * VAYGO Campus Admin Console — Full Admin controls, Women Safety SOS Alerts,
 * student verification & role management, and built-in MySQL Database Manager.
 */
public class AdminDashboardPanel extends JPanel {
    private final VaygoGUI mainApp;
    private final Admin admin;
    private final UserDAO userDAO = new UserDAO();
    private final RideDAO rideDAO = new RideDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final ComplaintDAO complaintDAO = new ComplaintDAO();
    private final SafetyDAO safetyDAO = new SafetyDAO();

    private final CardLayout viewLayout = new CardLayout();
    private final JPanel viewCards = new JPanel(viewLayout);
    private JButton navUsers, navRides, navBookings, navDisputes, navDatabase;

    private JLabel lblStatUsers, lblStatRides, lblStatFare, lblStatCo2;

    private JTable tblUsers, tblRides, tblBookings, tblComplaints, tblSos, tblDbBrowser;
    private DefaultTableModel modelUsers, modelRides, modelBookings, modelComplaints, modelSos, modelDbBrowser;
    private TableRowSorter<DefaultTableModel> sorterUsers;
    private JTextField txtUserSearch, txtSqlQuery;
    private JComboBox<String> comboDbTables;
    private final AtomicBoolean refreshingAdmin = new AtomicBoolean(false);

    public AdminDashboardPanel(VaygoGUI mainApp, Admin admin) {
        this.mainApp = mainApp;
        this.admin = admin;

        setLayout(new BorderLayout());
        setBackground(UIUtils.BG_LIGHT);

        initComponents();
        refreshAllAdminData();
    }

    private void initComponents() {
        add(buildSidebar(), BorderLayout.WEST);

        JPanel mainArea = new JPanel(new BorderLayout(0, 14));
        mainArea.setBackground(UIUtils.BG_LIGHT);
        mainArea.setBorder(new EmptyBorder(18, 22, 18, 22));

        mainArea.add(buildStatsRow(), BorderLayout.NORTH);

        viewCards.setOpaque(false);
        viewCards.add(buildUsersView(), "USERS");
        viewCards.add(buildRidesView(), "RIDES");
        viewCards.add(buildBookingsView(), "BOOKINGS");
        viewCards.add(buildDisputesAndSosView(), "DISPUTES");
        viewCards.add(buildDatabaseManagerView(), "DATABASE");
        mainArea.add(viewCards, BorderLayout.CENTER);

        add(mainArea, BorderLayout.CENTER);
        switchView("USERS");
    }

    // ─── Sidebar ─────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, UIUtils.CARD_BORDER),
                new EmptyBorder(18, 14, 18, 14)
        ));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel avatarRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        avatarRow.setOpaque(false);
        avatarRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        avatarRow.add(UIUtils.createAvatar(admin.getName(), UIUtils.ACCENT_AMBER, 44));

        JPanel nameCol = new JPanel(new GridLayout(2, 1));
        nameCol.setOpaque(false);
        JLabel lblName = new JLabel(admin.getName());
        lblName.setFont(UIUtils.FONT_BOLD);
        lblName.setForeground(UIUtils.TEXT_DARK);
        JLabel lblCampus = new JLabel(admin.getCollegeName());
        lblCampus.setFont(UIUtils.FONT_SMALL);
        lblCampus.setForeground(UIUtils.TEXT_MUTED);
        nameCol.add(lblName);
        nameCol.add(lblCampus);
        avatarRow.add(nameCol);

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        badges.setOpaque(false);
        badges.setAlignmentX(Component.LEFT_ALIGNMENT);
        badges.add(UIUtils.createPillBadge("CAMPUS ADMIN", UIUtils.STATUS_WARNING_BG, UIUtils.STATUS_WARNING_FG));

        top.add(avatarRow);
        top.add(badges);
        top.add(Box.createVerticalStrut(10));
        top.add(UIUtils.createSeparator());
        top.add(Box.createVerticalStrut(14));

        navUsers = UIUtils.createSidebarButton("👥   Users & Roles", UIUtils.ACCENT_VIOLET);
        navRides = UIUtils.createSidebarButton("🛣️   All Rides", UIUtils.ACCENT_TEAL);
        navBookings = UIUtils.createSidebarButton("🎫   All Bookings", UIUtils.ACCENT_GREEN);
        navDisputes = UIUtils.createSidebarButton("🆘   Safety & SOS", UIUtils.ACCENT_ROSE);
        navDatabase = UIUtils.createSidebarButton("🗄️   Database Manager", UIUtils.ACCENT_AMBER);

        navUsers.addActionListener(e -> switchView("USERS"));
        navRides.addActionListener(e -> switchView("RIDES"));
        navBookings.addActionListener(e -> switchView("BOOKINGS"));
        navDisputes.addActionListener(e -> switchView("DISPUTES"));
        navDatabase.addActionListener(e -> { loadSelectedDbTable(); switchView("DATABASE"); });

        top.add(navUsers);
        top.add(Box.createVerticalStrut(4));
        top.add(navRides);
        top.add(Box.createVerticalStrut(4));
        top.add(navBookings);
        top.add(Box.createVerticalStrut(4));
        top.add(navDisputes);
        top.add(Box.createVerticalStrut(4));
        top.add(navDatabase);

        JPanel bottom = new JPanel(new GridLayout(2, 1, 0, 8));
        bottom.setOpaque(false);
        JButton btnEco = UIUtils.createOutlinedButton("🌿 Eco Summary", UIUtils.ACCENT_GREEN, UIUtils.ACCENT_GREEN.darker());
        btnEco.addActionListener(e -> showEcoSummaryDialog());
        JButton btnRefresh = UIUtils.createSecondaryButton("⟳ Refresh Data");
        btnRefresh.addActionListener(e -> {
            refreshAllAdminData();
            UIUtils.showToast(mainApp, "Platform data refreshed", true);
        });
        bottom.add(btnEco);
        bottom.add(btnRefresh);

        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private void switchView(String name) {
        viewLayout.show(viewCards, name);
        UIUtils.setSidebarButtonActive(navUsers, "USERS".equals(name), UIUtils.ACCENT_VIOLET);
        UIUtils.setSidebarButtonActive(navRides, "RIDES".equals(name), UIUtils.ACCENT_TEAL);
        UIUtils.setSidebarButtonActive(navBookings, "BOOKINGS".equals(name), UIUtils.ACCENT_GREEN);
        UIUtils.setSidebarButtonActive(navDisputes, "DISPUTES".equals(name), UIUtils.ACCENT_ROSE);
        UIUtils.setSidebarButtonActive(navDatabase, "DATABASE".equals(name), UIUtils.ACCENT_AMBER);
    }

    // ─── Stats Row ───────────────────────────────────────────────────────────
    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 14, 0));
        row.setOpaque(false);

        lblStatUsers = new JLabel("0");
        lblStatRides = new JLabel("0");
        lblStatFare = new JLabel("₹0");
        lblStatCo2 = new JLabel("0.0 kg");

        row.add(UIUtils.createStatCard("👥", lblStatUsers, "Registered Users", UIUtils.ACCENT_VIOLET));
        row.add(UIUtils.createStatCard("🚗", lblStatRides, "Completed Rides", UIUtils.ACCENT_TEAL));
        row.add(UIUtils.createStatCard("💰", lblStatFare, "Total Fare Shared", UIUtils.ACCENT_AMBER));
        row.add(UIUtils.createStatCard("🌿", lblStatCo2, "Total CO₂ Saved", UIUtils.ACCENT_GREEN));
        return row;
    }

    // ─── View 1: Users & Roles ───────────────────────────────────────────────
    private JPanel buildUsersView() {
        JPanel card = UIUtils.createCardPanel(14);
        card.setLayout(new BorderLayout(0, 12));

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        top.add(UIUtils.createSectionHeader("Student, Driver & Admin Directory",
                "Verify student IDs, promote users to Admin, or remove accounts"), BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        controls.setOpaque(false);
        txtUserSearch = UIUtils.createTextField("Search name, email, role...");
        txtUserSearch.setPreferredSize(new Dimension(200, 34));
        txtUserSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterUsers(); }
            public void removeUpdate(DocumentEvent e) { filterUsers(); }
            public void changedUpdate(DocumentEvent e) { filterUsers(); }
        });

        JButton btnToggleVerify = UIUtils.createPrimaryButton("✓ Verify");
        btnToggleVerify.addActionListener(e -> toggleSelectedUserVerification());
        JButton btnMakeAdmin = UIUtils.createVioletButton("👑 Make Admin");
        btnMakeAdmin.addActionListener(e -> promoteSelectedUserToAdmin());
        JButton btnDeleteUser = UIUtils.createDangerButton("🗑️ Delete");
        btnDeleteUser.addActionListener(e -> deleteSelectedUser());

        controls.add(txtUserSearch);
        controls.add(btnToggleVerify);
        controls.add(btnMakeAdmin);
        controls.add(btnDeleteUser);
        top.add(controls, BorderLayout.EAST);

        modelUsers = new DefaultTableModel(
                new String[]{"ID", "Name", "Email", "Role", "Gender", "Student ID", "Trust", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblUsers = new JTable(modelUsers);
        UIUtils.styleTable(tblUsers);
        sorterUsers = new TableRowSorter<>(modelUsers);
        tblUsers.setRowSorter(sorterUsers);
        tblUsers.getColumnModel().getColumn(3).setCellRenderer(new UIUtils.StatusBadgeRenderer());
        tblUsers.getColumnModel().getColumn(7).setCellRenderer(new UIUtils.StatusBadgeRenderer());
        UIUtils.autoFitTableColumns(tblUsers, new int[]{45, 140, 200, 95, 80, 105, 65, 95});

        card.add(top, BorderLayout.NORTH);
        card.add(new JScrollPane(tblUsers), BorderLayout.CENTER);
        return card;
    }

    // ─── View 2: Rides ───────────────────────────────────────────────────────
    private JPanel buildRidesView() {
        JPanel card = UIUtils.createCardPanel(14);
        card.setLayout(new BorderLayout(0, 12));
        card.add(UIUtils.createSectionHeader("Platform Ride Audit Log",
                "All scheduled, active, completed, and cancelled rides"), BorderLayout.NORTH);

        modelRides = new DefaultTableModel(
                new String[]{"Ride ID", "Driver", "Route", "Departure", "Vehicle", "Seats", "Fare", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblRides = new JTable(modelRides);
        UIUtils.styleTable(tblRides);
        tblRides.getColumnModel().getColumn(7).setCellRenderer(new UIUtils.StatusBadgeRenderer());
        UIUtils.autoFitTableColumns(tblRides, new int[]{60, 130, 220, 130, 120, 70, 80, 110});

        card.add(new JScrollPane(tblRides), BorderLayout.CENTER);
        return card;
    }

    // ─── View 3: Bookings ────────────────────────────────────────────────────
    private JPanel buildBookingsView() {
        JPanel card = UIUtils.createCardPanel(14);
        card.setLayout(new BorderLayout(0, 12));
        card.add(UIUtils.createSectionHeader("All Seat Bookings",
                "Complete history of campus ride bookings"), BorderLayout.NORTH);

        modelBookings = new DefaultTableModel(
                new String[]{"ID", "Passenger", "Driver", "Pickup → Drop", "Seats", "Fare", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblBookings = new JTable(modelBookings);
        UIUtils.styleTable(tblBookings);
        tblBookings.getColumnModel().getColumn(6).setCellRenderer(new UIUtils.StatusBadgeRenderer());
        UIUtils.autoFitTableColumns(tblBookings, new int[]{50, 140, 140, 230, 60, 80, 110});

        card.add(new JScrollPane(tblBookings), BorderLayout.CENTER);
        return card;
    }

    // ─── View 4: Women Safety SOS & Disputes ─────────────────────────────────
    private JPanel buildDisputesAndSosView() {
        JPanel split = new JPanel(new GridLayout(2, 1, 0, 12));
        split.setOpaque(false);

        // Top: SOS Alerts
        JPanel sosCard = UIUtils.createCardPanel(14);
        sosCard.setLayout(new BorderLayout(0, 10));
        JPanel sosTop = new JPanel(new BorderLayout());
        sosTop.setOpaque(false);
        sosTop.add(UIUtils.createSectionHeader("🆘 Live Women Safety & SOS Alerts",
                "Emergency alerts triggered by students during rides"), BorderLayout.WEST);
        JButton btnResolveSos = UIUtils.createSuccessButton("✓ Mark SOS Resolved");
        btnResolveSos.addActionListener(e -> resolveSelectedSos());
        sosTop.add(btnResolveSos, BorderLayout.EAST);

        modelSos = new DefaultTableModel(
                new String[]{"Alert ID", "Student", "Phone", "Ride ID", "Location / Route", "Status", "Time"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblSos = new JTable(modelSos);
        UIUtils.styleTable(tblSos);
        tblSos.getColumnModel().getColumn(5).setCellRenderer(new UIUtils.StatusBadgeRenderer());
        sosCard.add(sosTop, BorderLayout.NORTH);
        sosCard.add(new JScrollPane(tblSos), BorderLayout.CENTER);

        // Bottom: Complaints
        JPanel compCard = UIUtils.createCardPanel(14);
        compCard.setLayout(new BorderLayout(0, 10));
        JPanel compTop = new JPanel(new BorderLayout());
        compTop.setOpaque(false);
        compTop.add(UIUtils.createSectionHeader("🛡️ Complaints & Dispute Moderation",
                "Review student complaints and update resolution status"), BorderLayout.WEST);
        JButton btnResolve = UIUtils.createPrimaryButton("⚖️ Resolve Complaint");
        btnResolve.addActionListener(e -> resolveSelectedComplaint());
        compTop.add(btnResolve, BorderLayout.EAST);

        modelComplaints = new DefaultTableModel(
                new String[]{"ID", "Filed By", "Accused", "Subject", "Description", "Status", "Admin Notes"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblComplaints = new JTable(modelComplaints);
        UIUtils.styleTable(tblComplaints);
        tblComplaints.getColumnModel().getColumn(5).setCellRenderer(new UIUtils.StatusBadgeRenderer());
        compCard.add(compTop, BorderLayout.NORTH);
        compCard.add(new JScrollPane(tblComplaints), BorderLayout.CENTER);

        split.add(sosCard);
        split.add(compCard);
        return split;
    }

    // ─── View 5: Built-in Database Manager ───────────────────────────────────
    private JPanel buildDatabaseManagerView() {
        JPanel card = UIUtils.createCardPanel(14);
        card.setLayout(new BorderLayout(0, 12));

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(UIUtils.createSectionHeader("🗄️ MySQL Database Manager",
                "Browse any table, run SQL queries, configure MySQL, or re-seed vaygo.sql"), BorderLayout.NORTH);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);
        comboDbTables = new JComboBox<>(new String[]{
                "users", "vehicles", "rides", "bookings", "payments", "reviews", "complaints", "sos_alerts"
        });
        comboDbTables.addActionListener(e -> loadSelectedDbTable());

        JButton btnLoadTable = UIUtils.createPrimaryButton("Browse Table");
        btnLoadTable.addActionListener(e -> loadSelectedDbTable());
        JButton btnDbConfig = UIUtils.createOutlinedButton("⚙️ MySQL Config", UIUtils.PRIMARY_NAVY, UIUtils.PRIMARY_NAVY);
        btnDbConfig.addActionListener(e -> mainApp.openDatabaseSetupDialog());
        JButton btnReseed = UIUtils.createDangerButton("🔄 Re-seed vaygo.sql");
        btnReseed.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(mainApp,
                    "This will reset all tables and load fresh sample data from database/vaygo.sql. Continue?",
                    "Re-seed Database", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                DBConnection.executeSqlScript(new File("database/vaygo.sql"));
                refreshAllAdminData();
                loadSelectedDbTable();
                UIUtils.showToast(mainApp, "Database re-seeded successfully!", true);
            }
        });

        bar.add(UIUtils.createFieldLabel("Table:"));
        bar.add(comboDbTables);
        bar.add(btnLoadTable);
        bar.add(btnDbConfig);
        bar.add(btnReseed);

        JPanel sqlRow = new JPanel(new BorderLayout(8, 0));
        sqlRow.setOpaque(false);
        txtSqlQuery = new JTextField("SELECT user_id, name, email, role, gender, is_verified FROM users;");
        JButton btnRunSql = UIUtils.createSuccessButton("▶ Run SQL");
        btnRunSql.addActionListener(e -> runCustomSql());
        sqlRow.add(UIUtils.createFieldLabel("SQL: "), BorderLayout.WEST);
        sqlRow.add(txtSqlQuery, BorderLayout.CENTER);
        sqlRow.add(btnRunSql, BorderLayout.EAST);

        JPanel controlsWrap = new JPanel(new GridLayout(2, 1, 0, 8));
        controlsWrap.setOpaque(false);
        controlsWrap.add(bar);
        controlsWrap.add(sqlRow);
        top.add(controlsWrap, BorderLayout.CENTER);

        modelDbBrowser = new DefaultTableModel();
        tblDbBrowser = new JTable(modelDbBrowser);
        UIUtils.styleTable(tblDbBrowser);

        card.add(top, BorderLayout.NORTH);
        card.add(new JScrollPane(tblDbBrowser), BorderLayout.CENTER);
        return card;
    }

    private void loadSelectedDbTable() {
        if (comboDbTables == null) return;
        String tbl = (String) comboDbTables.getSelectedItem();
        if (tbl == null) return;
        executeQueryToTable("SELECT * FROM " + tbl + " LIMIT 200");
    }

    private void runCustomSql() {
        String sql = txtSqlQuery.getText().trim();
        if (sql.isEmpty()) return;
        String upper = sql.toUpperCase();
        if (upper.startsWith("SELECT") || upper.startsWith("SHOW") || upper.startsWith("DESCRIBE")) {
            executeQueryToTable(sql);
        } else {
            try (Connection conn = DBConnection.getConnection();
                 Statement st = conn.createStatement()) {
                int rows = st.executeUpdate(sql);
                UIUtils.showToast(mainApp, "SQL executed! Affected rows: " + rows, true);
                refreshAllAdminData();
                loadSelectedDbTable();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(mainApp, ex.getMessage(), "SQL Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void executeQueryToTable(String sql) {
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();
            String[] colNames = new String[cols];
            for (int i = 0; i < cols; i++) colNames[i] = meta.getColumnLabel(i + 1);

            modelDbBrowser.setDataVector(new Object[0][0], colNames);
            while (rs.next()) {
                Object[] row = new Object[cols];
                for (int i = 0; i < cols; i++) row[i] = rs.getObject(i + 1);
                modelDbBrowser.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(mainApp, ex.getMessage(), "SQL Query Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ─── Actions & Data Refresh ──────────────────────────────────────────────
    private void filterUsers() {
        String q = txtUserSearch.getText().trim();
        sorterUsers.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + q));
    }

    private void toggleSelectedUserVerification() {
        int viewRow = tblUsers.getSelectedRow();
        if (viewRow < 0) { UIUtils.showToast(mainApp, "Select a user row first!", false); return; }
        int modelRow = tblUsers.convertRowIndexToModel(viewRow);
        int userId = (int) modelUsers.getValueAt(modelRow, 0);
        boolean currentlyVerified = "VERIFIED".equalsIgnoreCase(String.valueOf(modelUsers.getValueAt(modelRow, 7)));
        try {
            userDAO.setVerificationStatus(userId, !currentlyVerified);
            UIUtils.showToast(mainApp, "User #" + userId + (!currentlyVerified ? " verified!" : " unverified."), true);
            refreshAllAdminData();
        } catch (SQLException ex) {
            UIUtils.showToast(mainApp, ex.getMessage(), false);
        }
    }

    private void promoteSelectedUserToAdmin() {
        int viewRow = tblUsers.getSelectedRow();
        if (viewRow < 0) { UIUtils.showToast(mainApp, "Select a user row first!", false); return; }
        int modelRow = tblUsers.convertRowIndexToModel(viewRow);
        int userId = (int) modelUsers.getValueAt(modelRow, 0);
        try {
            userDAO.updateUserRole(userId, "ADMIN");
            UIUtils.showToast(mainApp, "User #" + userId + " promoted to ADMIN!", true);
            refreshAllAdminData();
        } catch (SQLException ex) {
            UIUtils.showToast(mainApp, ex.getMessage(), false);
        }
    }

    private void deleteSelectedUser() {
        int viewRow = tblUsers.getSelectedRow();
        if (viewRow < 0) { UIUtils.showToast(mainApp, "Select a user row first!", false); return; }
        int modelRow = tblUsers.convertRowIndexToModel(viewRow);
        int userId = (int) modelUsers.getValueAt(modelRow, 0);
        if (userId == admin.getUserId()) { UIUtils.showToast(mainApp, "Cannot delete your own active admin account!", false); return; }
        if (JOptionPane.showConfirmDialog(mainApp, "Delete user #" + userId + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                userDAO.deleteUser(userId);
                UIUtils.showToast(mainApp, "User #" + userId + " deleted.", true);
                refreshAllAdminData();
            } catch (SQLException ex) {
                UIUtils.showToast(mainApp, ex.getMessage(), false);
            }
        }
    }

    private void resolveSelectedSos() {
        int row = tblSos.getSelectedRow();
        if (row < 0) { UIUtils.showToast(mainApp, "Select an SOS alert first!", false); return; }
        int alertId = (int) modelSos.getValueAt(row, 0);
        try {
            safetyDAO.updateAlertStatus(alertId, "RESOLVED");
            UIUtils.showToast(mainApp, "SOS Alert #" + alertId + " marked RESOLVED!", true);
            refreshAllAdminData();
        } catch (SQLException ex) {
            UIUtils.showToast(mainApp, ex.getMessage(), false);
        }
    }

    private void resolveSelectedComplaint() {
        int row = tblComplaints.getSelectedRow();
        if (row < 0) { UIUtils.showToast(mainApp, "Select a complaint row first!", false); return; }
        int id = (int) modelComplaints.getValueAt(row, 0);
        JPanel p = new JPanel(new GridLayout(4, 1, 6, 6));
        JComboBox<String> status = new JComboBox<>(new String[]{"RESOLVED", "IN_INVESTIGATION", "DISMISSED", "OPEN"});
        JTextField notes = UIUtils.createTextField("Resolution notes...");
        p.add(UIUtils.createFieldLabel("New Status"));
        p.add(status);
        p.add(UIUtils.createFieldLabel("Admin Notes"));
        p.add(notes);

        if (JOptionPane.showConfirmDialog(mainApp, p, "Update Complaint #" + id,
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                complaintDAO.updateComplaintStatus(id, (String) status.getSelectedItem(), notes.getText().trim());
                UIUtils.showToast(mainApp, "Complaint #" + id + " updated!", true);
                refreshAllAdminData();
            } catch (SQLException ex) {
                UIUtils.showToast(mainApp, ex.getMessage(), false);
            }
        }
    }

    private void showEcoSummaryDialog() {
        JOptionPane.showMessageDialog(mainApp,
                "Total Completed Rides: " + lblStatRides.getText() + "\n"
                + "Total Fare Shared: " + lblStatFare.getText() + "\n"
                + "Total CO₂ Prevented: " + lblStatCo2.getText() + "\n\n"
                + "Chitkara University Campus Carpool Program",
                "VAYGO Eco Impact Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshAllAdminData() {
        if (!refreshingAdmin.compareAndSet(false, true)) return;

        CompletableFuture<List<User>> usersFuture = CompletableFuture.supplyAsync(() -> {
            try { return userDAO.getAllUsers(); } catch (SQLException e) { return List.of(); }
        }, AppExecutor.getPool());

        CompletableFuture<List<Ride>> ridesFuture = CompletableFuture.supplyAsync(() -> {
            try { return rideDAO.getAllRides(); } catch (SQLException e) { return List.of(); }
        }, AppExecutor.getPool());

        CompletableFuture<List<Booking>> bookingsFuture = CompletableFuture.supplyAsync(() -> {
            try { return bookingDAO.getAllBookings(); } catch (SQLException e) { return List.of(); }
        }, AppExecutor.getPool());

        CompletableFuture<List<Complaint>> complaintsFuture = CompletableFuture.supplyAsync(() -> {
            try { return complaintDAO.getAllComplaints(); } catch (SQLException e) { return List.of(); }
        }, AppExecutor.getPool());

        CompletableFuture<List<SafetyDAO.SosAlert>> alertsFuture = CompletableFuture.supplyAsync(() -> {
            try { return safetyDAO.getAllAlerts(); } catch (SQLException e) { return List.of(); }
        }, AppExecutor.getPool());

        CompletableFuture<double[]> summaryFuture = CompletableFuture.supplyAsync(() -> {
            try (Connection conn = DBConnection.getConnection();
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM v_platform_summary")) {
                if (rs.next()) {
                    return new double[]{
                            rs.getInt("total_completed_rides"),
                            rs.getDouble("total_fare_shared"),
                            rs.getDouble("total_co2_saved_kg")
                    };
                }
            } catch (SQLException ignored) {}
            return null;
        }, AppExecutor.getPool());

        CompletableFuture.allOf(usersFuture, ridesFuture, bookingsFuture, complaintsFuture, alertsFuture, summaryFuture)
                .whenComplete((ignored, err) -> SwingUtilities.invokeLater(() -> {
                    try {
                        List<User> users = usersFuture.join();
                        modelUsers.setRowCount(0);
                        for (User u : users) {
                            modelUsers.addRow(new Object[]{
                                    u.getUserId(), u.getName(), u.getEmail(), u.getRole(),
                                    u.getGender(), u.getStudentId(), String.format("%.1f ★", u.getTrustScore()),
                                    u.isVerified() ? "VERIFIED" : "PENDING"
                            });
                        }
                        lblStatUsers.setText(String.valueOf(users.size()));

                        List<Ride> rides = ridesFuture.join();
                        modelRides.setRowCount(0);
                        for (Ride r : rides) {
                            modelRides.addRow(new Object[]{
                                    r.getRideId(), r.getDriverName(),
                                    r.getSourceLocation() + " → " + r.getDestinationLocation(),
                                    r.getDepartureTime() != null ? UIUtils.formatIndianDateTime(r.getDepartureTime()) : "",
                                    r.getVehicleModel(), r.getAvailableSeats() + "/" + r.getTotalSeats(),
                                    "₹" + String.format("%.0f", r.getCostPerSeat()), r.getStatus()
                            });
                        }

                        List<Booking> bookings = bookingsFuture.join();
                        modelBookings.setRowCount(0);
                        for (Booking b : bookings) {
                            modelBookings.addRow(new Object[]{
                                    b.getBookingId(), b.getPassengerName(), b.getDriverName(),
                                    b.getPickupPoint() + " → " + b.getDropPoint(),
                                    b.getSeatsRequested(), "₹" + String.format("%.0f", b.getFareAmount()), b.getStatus()
                            });
                        }

                        List<Complaint> complaints = complaintsFuture.join();
                        modelComplaints.setRowCount(0);
                        for (Complaint c : complaints) {
                            modelComplaints.addRow(new Object[]{
                                    c.getComplaintId(), c.getFilerName(), c.getAccusedName(),
                                    c.getSubject(), c.getDescription(), c.getStatus(),
                                    c.getAdminNotes() != null ? c.getAdminNotes() : ""
                            });
                        }

                        List<SafetyDAO.SosAlert> alerts = alertsFuture.join();
                        modelSos.setRowCount(0);
                        int activeSos = 0;
                        for (SafetyDAO.SosAlert a : alerts) {
                            if ("ACTIVE".equalsIgnoreCase(a.status)) activeSos++;
                            modelSos.addRow(new Object[]{
                                    a.alertId, a.userName, a.userPhone,
                                    a.rideId != null ? a.rideId : "-", a.locationText, a.status,
                                    a.createdAt != null ? UIUtils.formatIndianDateTime(a.createdAt) : ""
                            });
                        }
                        navDisputes.setText(activeSos > 0 ? "🆘   Safety & SOS (" + activeSos + ")" : "🆘   Safety & SOS");

                        double[] summary = summaryFuture.join();
                        if (summary != null) {
                            lblStatRides.setText(String.valueOf((int) summary[0]));
                            lblStatFare.setText("₹" + String.format("%.0f", summary[1]));
                            lblStatCo2.setText(String.format("%.1f kg", summary[2]));
                        }
                    } finally {
                        refreshingAdmin.set(false);
                    }
                }));
    }
}
