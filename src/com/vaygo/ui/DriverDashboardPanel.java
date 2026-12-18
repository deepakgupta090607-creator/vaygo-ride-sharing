package com.vaygo.ui;

import com.vaygo.dao.VehicleDAO;
import com.vaygo.exceptions.BookingException;
import com.vaygo.model.*;
import com.vaygo.service.BookingService;
import com.vaygo.service.FareCalculator;
import com.vaygo.service.RideService;
import com.vaygo.util.AppExecutor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * VAYGO Driver Dashboard — Sidebar navigation, live fare/eco preview,
 * instant booking request management, ride lifecycle controls, and vehicle garage.
 */
public class DriverDashboardPanel extends JPanel {
    private final VaygoGUI mainApp;
    private final Driver driver;
    private final RideService rideService;
    private final BookingService bookingService;
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final FareCalculator fareCalculator = new FareCalculator();

    private final CardLayout viewLayout = new CardLayout();
    private final JPanel viewCards = new JPanel(viewLayout);
    private JButton navPublish, navRequests, navRides, navVehicles;

    // Publish ride form
    private JComboBox<VehicleItem> comboVehicles;
    private JComboBox<String> comboDeparturePreset;
    private JTextField txtSource, txtDestination, txtWaypoints, txtDistance, txtCustomRate;
    private JSpinner spinSeats;
    private JCheckBox chkWomenOnly;
    private JLabel lblFareTotal, lblFarePerSeat, lblEcoPreview;
    private boolean isCustomRateEdited = false;

    // Dynamic containers & stats
    private JPanel requestsPanel, ridesPanel, vehiclesPanel;
    private JLabel lblStatRides, lblStatPending, lblStatEarned, lblStatTrust;

    // Data
    private List<Booking> allBookings = new ArrayList<>();
    private List<Ride> myRides = new ArrayList<>();
    private List<Vehicle> myVehicles = new ArrayList<>();
    private Timer autoRefreshTimer;
    private final AtomicBoolean refreshing = new AtomicBoolean(false);

    public DriverDashboardPanel(VaygoGUI mainApp, Driver driver,
                                RideService rideService, BookingService bookingService) {
        this.mainApp = mainApp;
        this.driver = driver;
        this.rideService = rideService;
        this.bookingService = bookingService;

        setLayout(new BorderLayout());
        setBackground(UIUtils.BG_LIGHT);

        initComponents();
        loadVehicles();
        refreshAllData();

        autoRefreshTimer = new Timer(4000, e -> refreshAllData());
        autoRefreshTimer.start();
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        if (autoRefreshTimer != null && autoRefreshTimer.isRunning()) {
            autoRefreshTimer.stop();
        }
    }

    private void initComponents() {
        add(buildSidebar(), BorderLayout.WEST);

        JPanel mainArea = new JPanel(new BorderLayout(0, 14));
        mainArea.setBackground(UIUtils.BG_LIGHT);
        mainArea.setBorder(new EmptyBorder(18, 22, 18, 22));

        mainArea.add(buildStatsRow(), BorderLayout.NORTH);

        viewCards.setOpaque(false);
        viewCards.add(buildPublishView(), "PUBLISH");
        viewCards.add(buildRequestsView(), "REQUESTS");
        viewCards.add(buildMyRidesView(), "RIDES");
        viewCards.add(buildVehiclesView(), "VEHICLES");
        mainArea.add(viewCards, BorderLayout.CENTER);

        add(mainArea, BorderLayout.CENTER);
        switchView("PUBLISH");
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
        avatarRow.add(UIUtils.createAvatar(driver.getName(), UIUtils.ACCENT_TEAL, 44));

        JPanel nameCol = new JPanel(new GridLayout(2, 1));
        nameCol.setOpaque(false);
        JLabel lblName = new JLabel(driver.getName());
        lblName.setFont(UIUtils.FONT_BOLD);
        lblName.setForeground(UIUtils.TEXT_DARK);
        JLabel lblId = new JLabel("ID: " + (driver.getStudentId() != null ? driver.getStudentId() : "Driver"));
        lblId.setFont(UIUtils.FONT_SMALL);
        lblId.setForeground(UIUtils.TEXT_MUTED);
        nameCol.add(lblName);
        nameCol.add(lblId);
        avatarRow.add(nameCol);

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        badges.setOpaque(false);
        badges.setAlignmentX(Component.LEFT_ALIGNMENT);
        badges.add(UIUtils.createPillBadge(
                driver.isVerified() ? "✓ Verified" : "Pending ID",
                driver.isVerified() ? UIUtils.STATUS_SUCCESS_BG : UIUtils.STATUS_WARNING_BG,
                driver.isVerified() ? UIUtils.STATUS_SUCCESS_FG : UIUtils.STATUS_WARNING_FG));
        badges.add(UIUtils.createPillBadge("DRIVER", UIUtils.STATUS_INFO_BG, UIUtils.STATUS_INFO_FG));

        top.add(avatarRow);
        top.add(badges);
        top.add(Box.createVerticalStrut(10));
        top.add(UIUtils.createSeparator());
        top.add(Box.createVerticalStrut(14));

        navPublish = UIUtils.createSidebarButton("➕   Publish Ride", UIUtils.ACCENT_TEAL);
        navRequests = UIUtils.createSidebarButton("📩   Booking Requests", UIUtils.ACCENT_AMBER);
        navRides = UIUtils.createSidebarButton("🚗   My Rides", UIUtils.ACCENT_VIOLET);
        navVehicles = UIUtils.createSidebarButton("🚙   My Vehicles", UIUtils.ACCENT_GREEN);

        navPublish.addActionListener(e -> switchView("PUBLISH"));
        navRequests.addActionListener(e -> { refreshAllData(); switchView("REQUESTS"); });
        navRides.addActionListener(e -> { refreshAllData(); switchView("RIDES"); });
        navVehicles.addActionListener(e -> { loadVehicles(); switchView("VEHICLES"); });

        top.add(navPublish);
        top.add(Box.createVerticalStrut(4));
        top.add(navRequests);
        top.add(Box.createVerticalStrut(4));
        top.add(navRides);
        top.add(Box.createVerticalStrut(4));
        top.add(navVehicles);

        sidebar.add(top, BorderLayout.NORTH);
        return sidebar;
    }

    private void switchView(String name) {
        viewLayout.show(viewCards, name);
        UIUtils.setSidebarButtonActive(navPublish, "PUBLISH".equals(name), UIUtils.ACCENT_TEAL);
        UIUtils.setSidebarButtonActive(navRequests, "REQUESTS".equals(name), UIUtils.ACCENT_AMBER);
        UIUtils.setSidebarButtonActive(navRides, "RIDES".equals(name), UIUtils.ACCENT_VIOLET);
        UIUtils.setSidebarButtonActive(navVehicles, "VEHICLES".equals(name), UIUtils.ACCENT_GREEN);
    }

    // ─── Stats Row ───────────────────────────────────────────────────────────
    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 14, 0));
        row.setOpaque(false);

        lblStatRides = new JLabel("0");
        lblStatPending = new JLabel("0");
        lblStatEarned = new JLabel("₹0");
        lblStatTrust = new JLabel(String.format("%.1f ★", driver.getTrustScore()));

        row.add(UIUtils.createStatCard("🚗", lblStatRides, "Published Rides", UIUtils.ACCENT_TEAL));
        row.add(UIUtils.createStatCard("📩", lblStatPending, "Pending Requests", UIUtils.ACCENT_AMBER));
        row.add(UIUtils.createStatCard("💰", lblStatEarned, "Total Fare Earned", UIUtils.ACCENT_GREEN));
        row.add(UIUtils.createStatCard("⭐", lblStatTrust, "Driver Trust Score", UIUtils.ACCENT_VIOLET));
        return row;
    }

    // ─── View 1: Publish Ride ────────────────────────────────────────────────
    private JPanel buildPublishView() {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        GridBagConstraints outer = new GridBagConstraints();
        outer.fill = GridBagConstraints.BOTH;
        outer.weighty = 1.0;

        // Left: Form Card
        JPanel formCard = UIUtils.createCardPanel(14);
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;

        comboVehicles = new JComboBox<>();
        comboDeparturePreset = new JComboBox<>(new String[]{
                "In 30 minutes", "In 1 hour", "In 2 hours", "In 4 hours", "Tomorrow 9:00 AM"
        });
        txtSource = new JTextField("Rajpura");
        txtDestination = new JTextField("Chitkara University");
        txtWaypoints = UIUtils.createTextField("e.g. Liberty Chowk, Banur");
        spinSeats = new JSpinner(new SpinnerNumberModel(3, 1, 6, 1));
        txtDistance = new JTextField("18.5");
        txtCustomRate = new JTextField("100");

        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateFarePreview(); }
            public void removeUpdate(DocumentEvent e) { updateFarePreview(); }
            public void changedUpdate(DocumentEvent e) { updateFarePreview(); }
        };
        txtDistance.getDocument().addDocumentListener(dl);
        txtCustomRate.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { isCustomRateEdited = true; updateFarePreview(); }
            public void removeUpdate(DocumentEvent e) { isCustomRateEdited = true; updateFarePreview(); }
            public void changedUpdate(DocumentEvent e) { isCustomRateEdited = true; updateFarePreview(); }
        });
        spinSeats.addChangeListener(e -> updateFarePreview());
        comboVehicles.addActionListener(e -> { isCustomRateEdited = false; updateFarePreview(); });

        int r = 0;
        gbc.gridx = 0; gbc.gridy = r; gbc.gridwidth = 2;
        formCard.add(UIUtils.createSectionHeader("Publish a New Campus Ride",
                "Share your route and split fuel costs with verified students"), gbc);

        r++; gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = r; formCard.add(labeled("Select Vehicle", comboVehicles), gbc);
        gbc.gridx = 1; formCard.add(labeled("Departure Time", comboDeparturePreset), gbc);

        r++;
        gbc.gridx = 0; gbc.gridy = r; formCard.add(labeled("Starting Location", txtSource), gbc);
        gbc.gridx = 1; formCard.add(labeled("Destination", txtDestination), gbc);

        r++; gbc.gridwidth = 2;
        gbc.gridx = 0; gbc.gridy = r; formCard.add(labeled("Via Waypoints (comma-separated)", txtWaypoints), gbc);

        r++; gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = r; formCard.add(labeled("Available Seats", spinSeats), gbc);
        gbc.gridx = 1; formCard.add(labeled("Distance (km)", txtDistance), gbc);

        r++; gbc.gridwidth = 2;
        gbc.gridx = 0; gbc.gridy = r; formCard.add(labeled("Fare Per Seat (₹) — auto-calculated or custom", txtCustomRate), gbc);

        r++;
        chkWomenOnly = new JCheckBox("🚺  Mark as Women-Only Safe Ride (verified female passengers preferred)");
        chkWomenOnly.setFont(UIUtils.FONT_BOLD);
        chkWomenOnly.setForeground(new Color(157, 23, 77));
        chkWomenOnly.setOpaque(false);
        gbc.gridx = 0; gbc.gridy = r; formCard.add(chkWomenOnly, gbc);

        r++;
        JButton btnPublish = UIUtils.createPrimaryButton("🚀  Publish Ride Now");
        btnPublish.setPreferredSize(new Dimension(0, 44));
        btnPublish.addActionListener(e -> publishRide());
        gbc.gridx = 0; gbc.gridy = r; formCard.add(btnPublish, gbc);

        // Right: Live Fare & Eco Preview Card
        JPanel previewCard = UIUtils.createCardPanel(14);
        previewCard.setLayout(new BoxLayout(previewCard, BoxLayout.Y_AXIS));

        JLabel pTitle = new JLabel("Live Fare & Eco Preview");
        pTitle.setFont(UIUtils.FONT_HEADER);
        pTitle.setForeground(UIUtils.PRIMARY_NAVY);
        pTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblFarePerSeat = new JLabel("₹100 / seat");
        lblFarePerSeat.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblFarePerSeat.setForeground(UIUtils.ACCENT_TEAL);
        lblFarePerSeat.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblFareTotal = new JLabel("Potential Total: ₹300");
        lblFareTotal.setFont(UIUtils.FONT_BOLD);
        lblFareTotal.setForeground(UIUtils.TEXT_DARK);
        lblFareTotal.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblEcoPreview = new JLabel("🌿 Est. CO₂ Saved: 4.4 kg");
        lblEcoPreview.setFont(UIUtils.FONT_SMALL);
        lblEcoPreview.setForeground(UIUtils.ACCENT_GREEN.darker());
        lblEcoPreview.setAlignmentX(Component.LEFT_ALIGNMENT);

        previewCard.add(pTitle);
        previewCard.add(Box.createVerticalStrut(16));
        previewCard.add(lblFarePerSeat);
        previewCard.add(Box.createVerticalStrut(6));
        previewCard.add(lblFareTotal);
        previewCard.add(Box.createVerticalStrut(12));
        previewCard.add(UIUtils.createSeparator());
        previewCard.add(Box.createVerticalStrut(12));
        previewCard.add(lblEcoPreview);
        previewCard.add(Box.createVerticalGlue());

        outer.gridx = 0; outer.weightx = 0.68; outer.insets = new Insets(0, 0, 0, 14);
        wrap.add(formCard, outer);
        outer.gridx = 1; outer.weightx = 0.32; outer.insets = new Insets(0, 0, 0, 0);
        wrap.add(previewCard, outer);

        updateFarePreview();
        return wrap;
    }

    private JPanel labeled(String title, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.add(UIUtils.createFieldLabel(title), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private void updateFarePreview() {
        try {
            double dist = Double.parseDouble(txtDistance.getText().trim());
            int seats = (int) spinSeats.getValue();
            VehicleItem vi = (VehicleItem) comboVehicles.getSelectedItem();
            String vType = vi != null ? vi.vehicle.getVehicleType() : "CAR";

            double totalTrip = fareCalculator.calculateTripCost(dist, vType);
            double suggested = fareCalculator.splitFare(totalTrip, Math.max(1, seats) + 1, vType);
            if (!isCustomRateEdited) {
                txtCustomRate.setText(String.format("%.0f", suggested));
            }
            double perSeat = Double.parseDouble(txtCustomRate.getText().trim());
            lblFarePerSeat.setText("₹" + String.format("%.0f", perSeat) + " / seat");
            lblFareTotal.setText("Potential Total (" + seats + " seats): ₹" + String.format("%.0f", perSeat * seats));
            lblEcoPreview.setText("🌿 Est. CO₂ Saved: " + String.format("%.1f kg", dist * 0.12 * seats));
        } catch (Exception ignored) {}
    }

    private void publishRide() {
        VehicleItem vi = (VehicleItem) comboVehicles.getSelectedItem();
        if (vi == null) {
            UIUtils.showToast(mainApp, "Please add a vehicle in 'My Vehicles' first!", false);
            switchView("VEHICLES");
            return;
        }
        try {
            double dist = Double.parseDouble(txtDistance.getText().trim());
            double perSeat = Double.parseDouble(txtCustomRate.getText().trim());
            int seats = (int) spinSeats.getValue();

            LocalDateTime dt = switch (comboDeparturePreset.getSelectedIndex()) {
                case 0 -> LocalDateTime.now().plusMinutes(30);
                case 1 -> LocalDateTime.now().plusHours(1);
                case 2 -> LocalDateTime.now().plusHours(2);
                case 3 -> LocalDateTime.now().plusHours(4);
                default -> LocalDateTime.now().plusDays(1).withHour(9).withMinute(0);
            };

            Ride ride = "BIKE".equalsIgnoreCase(vi.vehicle.getVehicleType()) ? new BikeRide() : new CarRide();
            ride.setDriverId(driver.getUserId());
            ride.setVehicleId(vi.vehicle.getVehicleId());
            ride.setSourceLocation(txtSource.getText().trim());
            ride.setDestinationLocation(txtDestination.getText().trim());
            ride.setViaWaypoints(txtWaypoints.getText().trim());
            ride.setDepartureTime(Timestamp.valueOf(dt));
            ride.setTotalSeats(seats);
            ride.setAvailableSeats(seats);
            ride.setCostPerSeat(perSeat);
            ride.setTotalEstimatedCost(perSeat * seats);
            ride.setVehicleType(vi.vehicle.getVehicleType());
            ride.setStatus("SCHEDULED");
            ride.setDistanceKm(dist);
            ride.setWomenOnly(chkWomenOnly.isSelected());

            rideService.publishRide(ride);
            UIUtils.showToast(mainApp, "Ride published successfully!", true);
            refreshAllData();
            switchView("RIDES");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(mainApp, "Could not publish ride: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ─── View 2: Booking Requests ────────────────────────────────────────────
    private JPanel buildRequestsView() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.add(UIUtils.createSectionHeader("Incoming Booking Requests",
                "Accept or reject passenger seat requests (uses ACID row-locking)"), BorderLayout.NORTH);

        requestsPanel = new JPanel();
        requestsPanel.setLayout(new BoxLayout(requestsPanel, BoxLayout.Y_AXIS));
        requestsPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(requestsPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // ─── View 3: My Rides ────────────────────────────────────────────────────
    private JPanel buildMyRidesView() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.add(UIUtils.createSectionHeader("My Published Rides",
                "Start, complete, or cancel your scheduled campus trips"), BorderLayout.NORTH);

        ridesPanel = new JPanel();
        ridesPanel.setLayout(new BoxLayout(ridesPanel, BoxLayout.Y_AXIS));
        ridesPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(ridesPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // ─── View 4: My Vehicles ─────────────────────────────────────────────────
    private JPanel buildVehiclesView() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setOpaque(false);

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        hdr.add(UIUtils.createSectionHeader("My Registered Vehicles", "Manage cars and bikes used for rides"), BorderLayout.WEST);
        JButton btnAdd = UIUtils.createPrimaryButton("+ Add Vehicle");
        btnAdd.addActionListener(e -> openAddVehicleDialog());
        hdr.add(btnAdd, BorderLayout.EAST);

        vehiclesPanel = new JPanel();
        vehiclesPanel.setLayout(new BoxLayout(vehiclesPanel, BoxLayout.Y_AXIS));
        vehiclesPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(vehiclesPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        p.add(hdr, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private void openAddVehicleDialog() {
        JPanel p = new JPanel(new GridLayout(6, 2, 8, 8));
        JComboBox<String> type = new JComboBox<>(new String[]{"CAR", "BIKE"});
        JTextField model = UIUtils.createTextField("e.g. Swift Dzire");
        JTextField plate = UIUtils.createTextField("e.g. PB-11-XY-9999");
        JSpinner cap = new JSpinner(new SpinnerNumberModel(4, 1, 7, 1));
        JComboBox<String> fuel = new JComboBox<>(new String[]{"PETROL", "DIESEL", "CNG", "ELECTRIC"});
        JTextField color = UIUtils.createTextField("e.g. White");

        p.add(UIUtils.createFieldLabel("Type")); p.add(type);
        p.add(UIUtils.createFieldLabel("Model Name")); p.add(model);
        p.add(UIUtils.createFieldLabel("License Plate")); p.add(plate);
        p.add(UIUtils.createFieldLabel("Seat Capacity")); p.add(cap);
        p.add(UIUtils.createFieldLabel("Fuel Type")); p.add(fuel);
        p.add(UIUtils.createFieldLabel("Color")); p.add(color);

        if (JOptionPane.showConfirmDialog(mainApp, p, "Register New Vehicle",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION && !model.getText().isBlank()) {
            try {
                Vehicle v = new Vehicle(0, driver.getUserId(), (String) type.getSelectedItem(),
                        model.getText().trim(), plate.getText().trim().toUpperCase(),
                        (int) cap.getValue(), (String) fuel.getSelectedItem(), color.getText().trim());
                vehicleDAO.addVehicle(v);
                UIUtils.showToast(mainApp, "Vehicle added!", true);
                loadVehicles();
            } catch (SQLException ex) {
                UIUtils.showToast(mainApp, "Error: " + ex.getMessage(), false);
            }
        }
    }

    // ─── Data Loading & Rendering ────────────────────────────────────────────
    private void loadVehicles() {
        AppExecutor.supplyAsync(
                () -> vehicleDAO.getVehiclesByDriverId(driver.getUserId()),
                vehicles -> {
                    myVehicles = vehicles;
                    comboVehicles.removeAllItems();
                    for (Vehicle v : myVehicles) {
                        comboVehicles.addItem(new VehicleItem(v));
                    }
                    renderVehicles();
                },
                err -> {}
        );
    }

    private void refreshAllData() {
        if (!refreshing.compareAndSet(false, true)) return;

        CompletableFuture<List<Ride>> ridesFuture = CompletableFuture.supplyAsync(() -> {
            try {
                return rideService.getRidesByDriver(driver.getUserId());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }, AppExecutor.getPool());

        CompletableFuture<List<Booking>> bookingsFuture = CompletableFuture.supplyAsync(() -> {
            try {
                return bookingService.getDriverIncomingBookings(driver.getUserId());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }, AppExecutor.getPool());

        ridesFuture.thenCombine(bookingsFuture, (rides, bookings) -> new Object[]{rides, bookings})
                .whenComplete((data, err) -> SwingUtilities.invokeLater(() -> {
                    try {
                        if (err != null || data == null) return;
                        @SuppressWarnings("unchecked")
                        List<Ride> rides = (List<Ride>) data[0];
                        @SuppressWarnings("unchecked")
                        List<Booking> bookings = (List<Booking>) data[1];

                        myRides = rides;
                        allBookings = bookings;

                        int pendingCount = 0;
                        double earned = 0;
                        for (Booking b : allBookings) {
                            if ("PENDING".equalsIgnoreCase(b.getStatus())) pendingCount++;
                            if ("ACCEPTED".equalsIgnoreCase(b.getStatus()) || "COMPLETED".equalsIgnoreCase(b.getStatus())) {
                                earned += b.getFareAmount();
                            }
                        }

                        lblStatRides.setText(String.valueOf(myRides.size()));
                        lblStatPending.setText(String.valueOf(pendingCount));
                        lblStatEarned.setText("₹" + String.format("%.0f", earned));
                        navRequests.setText(pendingCount > 0 ? "📩   Requests (" + pendingCount + ")" : "📩   Booking Requests");

                        renderRequests();
                        renderRides();
                    } finally {
                        refreshing.set(false);
                    }
                }));
    }

    private void renderRequests() {
        requestsPanel.removeAll();
        if (allBookings.isEmpty()) {
            requestsPanel.add(UIUtils.createEmptyState("📩", "No booking requests yet",
                    "Once passengers book your published rides, their requests will appear here."));
        } else {
            for (Booking b : allBookings) {
                requestsPanel.add(createRequestCard(b));
                requestsPanel.add(Box.createVerticalStrut(10));
            }
        }
        requestsPanel.revalidate();
        requestsPanel.repaint();
    }

    private JPanel createRequestCard(Booking b) {
        JPanel card = UIUtils.createCardPanel(14);
        card.setLayout(new BorderLayout(16, 0));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(UIUtils.createAvatar(b.getPassengerName(), UIUtils.ACCENT_VIOLET, 26));
        JLabel name = new JLabel(b.getPassengerName() + "  (★ " + String.format("%.1f", b.getPassengerTrustScore()) + ")");
        name.setFont(UIUtils.FONT_HEADER);
        top.add(name);
        top.add(UIUtils.createStatusBadge(b.getStatus()));

        JLabel detail = new JLabel("Route: " + b.getPickupPoint() + " → " + b.getDropPoint()
                + "   •   Seats: " + b.getSeatsRequested() + "   •   Fare: ₹" + String.format("%.0f", b.getFareAmount())
                + "   •   📞 " + (b.getPassengerPhone() != null ? b.getPassengerPhone() : ""));
        detail.setFont(UIUtils.FONT_SMALL);
        detail.setForeground(UIUtils.TEXT_MUTED);
        detail.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(top);
        left.add(Box.createVerticalStrut(8));
        left.add(detail);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 16));
        actions.setOpaque(false);
        if ("PENDING".equalsIgnoreCase(b.getStatus())) {
            JButton btnAccept = UIUtils.createSuccessButton("✓ Accept");
            JButton btnReject = UIUtils.createDangerButton("✕ Reject");
            btnAccept.addActionListener(e -> {
                try {
                    bookingService.acceptBooking(b.getBookingId());
                    UIUtils.showToast(mainApp, "Booking #" + b.getBookingId() + " accepted!", true);
                    refreshAllData();
                } catch (BookingException | SQLException ex) {
                    JOptionPane.showMessageDialog(mainApp, ex.getMessage(), "Cannot Accept", JOptionPane.WARNING_MESSAGE);
                }
            });
            btnReject.addActionListener(e -> {
                try {
                    bookingService.rejectBooking(b.getBookingId());
                    UIUtils.showToast(mainApp, "Booking #" + b.getBookingId() + " rejected", true);
                    refreshAllData();
                } catch (SQLException ex) {
                    UIUtils.showToast(mainApp, ex.getMessage(), false);
                }
            });
            actions.add(btnAccept);
            actions.add(btnReject);
        }

        card.add(left, BorderLayout.CENTER);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private void renderRides() {
        ridesPanel.removeAll();
        if (myRides.isEmpty()) {
            ridesPanel.add(UIUtils.createEmptyState("🚗", "No rides published yet",
                    "Head to 'Publish Ride' to share your next campus commute."));
        } else {
            for (Ride r : myRides) {
                ridesPanel.add(createRideCard(r));
                ridesPanel.add(Box.createVerticalStrut(10));
            }
        }
        ridesPanel.revalidate();
        ridesPanel.repaint();
    }

    private JPanel createRideCard(Ride r) {
        JPanel card = UIUtils.createCardPanel(14);
        card.setLayout(new BorderLayout(16, 0));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 126));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel route = new JLabel("#" + r.getRideId() + "  •  " + r.getSourceLocation() + " → " + r.getDestinationLocation());
        route.setFont(UIUtils.FONT_HEADER);
        top.add(route);
        top.add(UIUtils.createStatusBadge(r.getStatus()));
        if (r.isWomenOnly()) {
            top.add(UIUtils.createPillBadge("🚺 Women-Only", new Color(252, 231, 243), new Color(157, 23, 77)));
        }

        String dt = r.getDepartureTime() != null ? UIUtils.formatIndianDateTime(r.getDepartureTime()) : "";
        int filled = Math.max(0, r.getTotalSeats() - r.getAvailableSeats());
        JLabel info = new JLabel("🕒 " + dt + "   •   ₹" + String.format("%.0f", r.getCostPerSeat()) + "/seat   •   "
                + filled + "/" + r.getTotalSeats() + " seats booked");
        info.setFont(UIUtils.FONT_SMALL);
        info.setForeground(UIUtils.TEXT_MUTED);
        info.setAlignmentX(Component.LEFT_ALIGNMENT);

        JProgressBar bar = UIUtils.createStyledProgressBar(filled, Math.max(1, r.getTotalSeats()), UIUtils.ACCENT_TEAL);
        bar.setMaximumSize(new Dimension(240, 8));
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(top);
        left.add(Box.createVerticalStrut(6));
        left.add(info);
        left.add(Box.createVerticalStrut(8));
        left.add(bar);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 18));
        actions.setOpaque(false);
        if ("SCHEDULED".equalsIgnoreCase(r.getStatus())) {
            JButton btnStart = UIUtils.createPrimaryButton("▶ Start");
            btnStart.addActionListener(e -> updateRideStatus(r.getRideId(), "ACTIVE"));
            actions.add(btnStart);
        }
        if ("SCHEDULED".equalsIgnoreCase(r.getStatus()) || "ACTIVE".equalsIgnoreCase(r.getStatus())) {
            JButton btnDone = UIUtils.createSuccessButton("✓ Complete");
            btnDone.addActionListener(e -> {
                try {
                    rideService.completeRide(r.getRideId());
                    UIUtils.showToast(mainApp, "Ride #" + r.getRideId() + " completed!", true);
                    refreshAllData();
                } catch (SQLException ex) {
                    UIUtils.showToast(mainApp, ex.getMessage(), false);
                }
            });
            JButton btnCancel = UIUtils.createDangerButton("Cancel");
            btnCancel.addActionListener(e -> updateRideStatus(r.getRideId(), "CANCELLED"));
            actions.add(btnDone);
            actions.add(btnCancel);
        }

        card.add(left, BorderLayout.CENTER);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private void updateRideStatus(int rideId, String status) {
        try {
            if ("CANCELLED".equalsIgnoreCase(status)) {
                rideService.cancelRide(rideId);
            } else {
                new com.vaygo.dao.RideDAO().updateStatus(rideId, status);
            }
            UIUtils.showToast(mainApp, "Ride #" + rideId + " marked " + status, true);
            refreshAllData();
        } catch (SQLException ex) {
            UIUtils.showToast(mainApp, ex.getMessage(), false);
        }
    }

    private void renderVehicles() {
        vehiclesPanel.removeAll();
        if (myVehicles.isEmpty()) {
            vehiclesPanel.add(UIUtils.createEmptyState("🚙", "No vehicles registered",
                    "Click '+ Add Vehicle' above to register your car or bike."));
        } else {
            for (Vehicle v : myVehicles) {
                JPanel card = UIUtils.createCardPanel(14);
                card.setLayout(new BorderLayout());
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
                String icon = "BIKE".equalsIgnoreCase(v.getVehicleType()) ? "🏍️" : "🚗";
                JLabel title = new JLabel(icon + "  " + v.getModelName() + "  •  " + v.getLicensePlate());
                title.setFont(UIUtils.FONT_HEADER);
                JLabel sub = new JLabel(v.getVehicleType() + "  •  " + v.getCapacity() + " seats  •  "
                        + v.getFuelType() + "  •  " + (v.getColor() != null ? v.getColor() : ""));
                sub.setFont(UIUtils.FONT_SMALL);
                sub.setForeground(UIUtils.TEXT_MUTED);
                JPanel txt = new JPanel(new GridLayout(2, 1, 0, 4));
                txt.setOpaque(false);
                txt.add(title);
                txt.add(sub);
                card.add(txt, BorderLayout.CENTER);
                card.add(UIUtils.createPillBadge(v.getFuelType(), UIUtils.STATUS_INFO_BG, UIUtils.STATUS_INFO_FG), BorderLayout.EAST);
                vehiclesPanel.add(card);
                vehiclesPanel.add(Box.createVerticalStrut(10));
            }
        }
        vehiclesPanel.revalidate();
        vehiclesPanel.repaint();
    }

    private record VehicleItem(Vehicle vehicle) {
        @Override public String toString() {
            return vehicle.getModelName() + " (" + vehicle.getLicensePlate() + " • " + vehicle.getVehicleType() + ")";
        }
    }
}
