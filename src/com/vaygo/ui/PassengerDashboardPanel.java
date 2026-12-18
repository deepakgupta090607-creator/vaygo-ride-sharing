package com.vaygo.ui;

import com.vaygo.dao.ComplaintDAO;
import com.vaygo.dao.PaymentDAO;
import com.vaygo.dao.ReviewDAO;
import com.vaygo.dao.SafetyDAO;
import com.vaygo.exceptions.BookingException;
import com.vaygo.exceptions.RideNotFoundException;
import com.vaygo.model.*;
import com.vaygo.service.BookingService;
import com.vaygo.service.RideService;
import com.vaygo.util.AppExecutor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * VAYGO Passenger Dashboard — Sidebar navigation, smart ride search,
 * interactive booking cards, payments, reviews, and eco impact view.
 */
public class PassengerDashboardPanel extends JPanel {
    private final VaygoGUI mainApp;
    private final Passenger passenger;
    private final RideService rideService;
    private final BookingService bookingService;
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final ComplaintDAO complaintDAO = new ComplaintDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final SafetyDAO safetyDAO = new SafetyDAO();

    private final CardLayout viewLayout = new CardLayout();
    private final JPanel viewCards = new JPanel(viewLayout);
    private JButton navFind, navBookings, navEco;

    // Search & filter
    private JTextField txtPickup, txtDrop;
    private JComboBox<String> comboVehicleFilter;
    private JCheckBox chkWomenOnly;
    private String bookingFilter = "ALL";

    // Dynamic containers
    private JPanel ridesListPanel, bookingsListPanel, ecoPanelContainer;
    private JLabel lblResultsCount, lblBookingsCount;
    private JLabel lblStatBookings, lblStatSpent, lblStatCo2, lblStatTrust;

    // Data
    private List<RideMatchResult> currentMatchResults = new ArrayList<>();
    private List<Booking> currentBookings = new ArrayList<>();
    private final Set<Integer> paidBookings = new HashSet<>();
    private Timer autoRefreshTimer;
    private final AtomicBoolean refreshingBookings = new AtomicBoolean(false);

    public PassengerDashboardPanel(VaygoGUI mainApp, Passenger passenger,
                                   RideService rideService, BookingService bookingService) {
        this.mainApp = mainApp;
        this.passenger = passenger;
        this.rideService = rideService;
        this.bookingService = bookingService;

        setLayout(new BorderLayout(0, 0));
        setBackground(UIUtils.BG_LIGHT);

        initComponents();
        loadAllAvailableRides();
        refreshBookings();

        autoRefreshTimer = new Timer(4000, e -> refreshBookings());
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
        viewCards.add(buildFindRidesView(), "FIND");
        viewCards.add(buildMyBookingsView(), "BOOKINGS");
        viewCards.add(buildEcoView(), "ECO");
        mainArea.add(viewCards, BorderLayout.CENTER);

        add(mainArea, BorderLayout.CENTER);
        switchView("FIND");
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

        // Profile Card
        JPanel profile = new JPanel();
        profile.setOpaque(false);
        profile.setLayout(new BoxLayout(profile, BoxLayout.Y_AXIS));

        JPanel avatarRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        avatarRow.setOpaque(false);
        avatarRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        avatarRow.add(UIUtils.createAvatar(passenger.getName(), UIUtils.ACCENT_VIOLET, 44));

        JPanel nameCol = new JPanel(new GridLayout(2, 1));
        nameCol.setOpaque(false);
        JLabel lblName = new JLabel(passenger.getName());
        lblName.setFont(UIUtils.FONT_BOLD);
        lblName.setForeground(UIUtils.TEXT_DARK);
        JLabel lblId = new JLabel("ID: " + (passenger.getStudentId() != null ? passenger.getStudentId() : "Student"));
        lblId.setFont(UIUtils.FONT_SMALL);
        lblId.setForeground(UIUtils.TEXT_MUTED);
        nameCol.add(lblName);
        nameCol.add(lblId);
        avatarRow.add(nameCol);

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        badges.setOpaque(false);
        badges.setAlignmentX(Component.LEFT_ALIGNMENT);
        badges.add(UIUtils.createPillBadge(
                passenger.isVerified() ? "✓ Verified" : "Pending ID",
                passenger.isVerified() ? UIUtils.STATUS_SUCCESS_BG : UIUtils.STATUS_WARNING_BG,
                passenger.isVerified() ? UIUtils.STATUS_SUCCESS_FG : UIUtils.STATUS_WARNING_FG));
        badges.add(UIUtils.createPillBadge("PASSENGER", UIUtils.STATUS_INFO_BG, UIUtils.STATUS_INFO_FG));

        profile.add(avatarRow);
        profile.add(badges);
        profile.add(Box.createVerticalStrut(10));
        profile.add(UIUtils.createSeparator());
        profile.add(Box.createVerticalStrut(14));

        // Nav buttons
        navFind = UIUtils.createSidebarButton("🔍   Find Rides", UIUtils.ACCENT_TEAL);
        navBookings = UIUtils.createSidebarButton("🎫   My Bookings", UIUtils.ACCENT_VIOLET);
        navEco = UIUtils.createSidebarButton("🌿   Eco Impact", UIUtils.ACCENT_GREEN);

        navFind.addActionListener(e -> switchView("FIND"));
        navBookings.addActionListener(e -> { refreshBookings(); switchView("BOOKINGS"); });
        navEco.addActionListener(e -> { updateEcoView(); switchView("ECO"); });

        profile.add(navFind);
        profile.add(Box.createVerticalStrut(4));
        profile.add(navBookings);
        profile.add(Box.createVerticalStrut(4));
        profile.add(navEco);
        profile.add(Box.createVerticalStrut(10));

        JButton btnSos = UIUtils.createDangerButton("🆘  Women Safety & SOS");
        btnSos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnSos.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSos.addActionListener(e -> openWomenSafetySosDialog(null, "Chitkara Campus / Highway"));
        profile.add(btnSos);

        // Quick campus routes at bottom
        JPanel quickBox = new JPanel();
        quickBox.setOpaque(false);
        quickBox.setLayout(new BoxLayout(quickBox, BoxLayout.Y_AXIS));

        JLabel qTitle = new JLabel("POPULAR CAMPUS ROUTES");
        qTitle.setFont(UIUtils.FONT_BADGE);
        qTitle.setForeground(UIUtils.TEXT_MUTED);
        qTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        quickBox.add(UIUtils.createSeparator());
        quickBox.add(Box.createVerticalStrut(12));
        quickBox.add(qTitle);
        quickBox.add(Box.createVerticalStrut(8));

        quickBox.add(quickRouteButton("Rajpura → Chitkara", "Rajpura", "Chitkara University"));
        quickBox.add(Box.createVerticalStrut(4));
        quickBox.add(quickRouteButton("Zirakpur → Chitkara", "Zirakpur", "Chitkara University"));
        quickBox.add(Box.createVerticalStrut(4));
        quickBox.add(quickRouteButton("Patiala → Chitkara", "Patiala", "Chitkara University"));
        quickBox.add(Box.createVerticalStrut(4));
        quickBox.add(quickRouteButton("Chandigarh → Chitkara", "Chandigarh", "Chitkara University"));

        sidebar.add(profile, BorderLayout.NORTH);
        sidebar.add(quickBox, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton quickRouteButton(String label, String src, String dst) {
        JButton b = UIUtils.createSidebarButton("📍  " + label, UIUtils.ACCENT_TEAL);
        b.setFont(UIUtils.FONT_SMALL);
        b.addActionListener(e -> {
            txtPickup.setText(src);
            txtDrop.setText(dst);
            switchView("FIND");
            performSmartSearch();
        });
        return b;
    }

    private void switchView(String name) {
        viewLayout.show(viewCards, name);
        UIUtils.setSidebarButtonActive(navFind, "FIND".equals(name), UIUtils.ACCENT_TEAL);
        UIUtils.setSidebarButtonActive(navBookings, "BOOKINGS".equals(name), UIUtils.ACCENT_VIOLET);
        UIUtils.setSidebarButtonActive(navEco, "ECO".equals(name), UIUtils.ACCENT_GREEN);
    }

    // ─── Stats Row ───────────────────────────────────────────────────────────
    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 14, 0));
        row.setOpaque(false);

        lblStatBookings = new JLabel("0");
        lblStatSpent = new JLabel("₹0");
        lblStatCo2 = new JLabel("0.0 kg");
        lblStatTrust = new JLabel(String.format("%.1f ★", passenger.getTrustScore()));

        row.add(UIUtils.createStatCard("🎫", lblStatBookings, "Active & Past Bookings", UIUtils.ACCENT_VIOLET));
        row.add(UIUtils.createStatCard("💸", lblStatSpent, "Total Shared Fare", UIUtils.ACCENT_TEAL));
        row.add(UIUtils.createStatCard("🌿", lblStatCo2, "CO₂ Saved Together", UIUtils.ACCENT_GREEN));
        row.add(UIUtils.createStatCard("⭐", lblStatTrust, "Peer Trust Score", UIUtils.ACCENT_AMBER));
        return row;
    }

    // ─── View 1: Find Rides ──────────────────────────────────────────────────
    private JPanel buildFindRidesView() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);

        // Search Card
        JPanel searchCard = UIUtils.createCardPanel(14);
        searchCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtPickup = UIUtils.createTextField("Pickup (e.g. Rajpura, Banur, Zirakpur)");
        txtDrop = UIUtils.createTextField("Destination (e.g. Chitkara University)");
        comboVehicleFilter = new JComboBox<>(new String[]{"ALL", "CAR", "BIKE"});

        JButton btnSearch = UIUtils.createPrimaryButton("🔍 Search Rides");
        JButton btnShowAll = UIUtils.createOutlinedButton("Show All", UIUtils.CARD_BORDER, UIUtils.TEXT_DARK);

        btnSearch.addActionListener(e -> performSmartSearch());
        btnShowAll.addActionListener(e -> {
            txtPickup.setText("");
            txtDrop.setText("");
            comboVehicleFilter.setSelectedIndex(0);
            chkWomenOnly.setSelected(false);
            loadAllAvailableRides();
        });
        txtDrop.addActionListener(e -> performSmartSearch());

        chkWomenOnly = new JCheckBox("🚺 Women-Only Safe Rides");
        chkWomenOnly.setFont(UIUtils.FONT_BOLD);
        chkWomenOnly.setForeground(new Color(157, 23, 77));
        chkWomenOnly.setOpaque(false);
        chkWomenOnly.addActionListener(e -> performSmartSearch());

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35; searchCard.add(UIUtils.createFieldLabel("From / Pickup"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.35; searchCard.add(UIUtils.createFieldLabel("To / Destination"), gbc);
        gbc.gridx = 2; gbc.weightx = 0.12; searchCard.add(UIUtils.createFieldLabel("Vehicle"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.18; searchCard.add(new JLabel(" "), gbc);

        gbc.gridx = 0; gbc.gridy = 1; searchCard.add(txtPickup, gbc);
        gbc.gridx = 1; searchCard.add(txtDrop, gbc);
        gbc.gridx = 2; searchCard.add(comboVehicleFilter, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btnRow.setOpaque(false);
        btnRow.add(btnShowAll);
        btnRow.add(btnSearch);
        gbc.gridx = 3; searchCard.add(btnRow, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        searchCard.add(chkWomenOnly, gbc);

        // Header + Results List
        JPanel listWrap = new JPanel(new BorderLayout(0, 10));
        listWrap.setOpaque(false);

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        hdr.add(UIUtils.createSectionHeader("Available Campus Rides", "Matched by route, waypoints, and departure time"), BorderLayout.WEST);
        lblResultsCount = UIUtils.createPillBadge("0 rides", UIUtils.STATUS_INFO_BG, UIUtils.STATUS_INFO_FG);
        hdr.add(lblResultsCount, BorderLayout.EAST);

        ridesListPanel = new JPanel();
        ridesListPanel.setLayout(new BoxLayout(ridesListPanel, BoxLayout.Y_AXIS));
        ridesListPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(ridesListPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        listWrap.add(hdr, BorderLayout.NORTH);
        listWrap.add(scroll, BorderLayout.CENTER);

        panel.add(searchCard, BorderLayout.NORTH);
        panel.add(listWrap, BorderLayout.CENTER);
        return panel;
    }

    private void loadAllAvailableRides() {
        AppExecutor.supplyAsync(
                () -> {
                    List<Ride> rides = rideService.getAllActiveRides();
                    List<RideMatchResult> results = new ArrayList<>();
                    for (Ride r : rides) {
                        results.add(new RideMatchResult(r, 100.0, 100.0, 0L, "DIRECT_MATCH", "Available Ride"));
                    }
                    return results;
                },
                results -> {
                    currentMatchResults = results;
                    renderRidesList();
                },
                e -> UIUtils.showToast(mainApp, "Could not load rides: " + e.getMessage(), false)
        );
    }

    private void performSmartSearch() {
        String pickup = txtPickup.getText().trim();
        String drop = txtDrop.getText().trim();
        String vType = (String) comboVehicleFilter.getSelectedItem();
        boolean womenOnly = chkWomenOnly != null && chkWomenOnly.isSelected();

        AppExecutor.supplyAsync(
                () -> {
                    List<RideMatchResult> matches;
                    if (pickup.isEmpty() && drop.isEmpty()) {
                        matches = new ArrayList<>();
                        for (Ride r : rideService.getAllActiveRides()) {
                            matches.add(new RideMatchResult(r, 100.0, 100.0, 0L, "DIRECT_MATCH", "Available Ride"));
                        }
                    } else {
                        matches = rideService.searchRidesSmart(pickup, drop, new Timestamp(System.currentTimeMillis()));
                    }
                    List<RideMatchResult> filtered = new ArrayList<>();
                    for (RideMatchResult m : matches) {
                        boolean typeOk = "ALL".equals(vType) || vType.equalsIgnoreCase(m.getRide().getVehicleType());
                        boolean womenOk = !womenOnly || m.getRide().isWomenOnly();
                        if (typeOk && womenOk) {
                            filtered.add(m);
                        }
                    }
                    return filtered;
                },
                filtered -> {
                    currentMatchResults = filtered;
                    renderRidesList();
                },
                e -> UIUtils.showToast(mainApp, "Search error: " + e.getMessage(), false)
        );
    }

    private void renderRidesList() {
        ridesListPanel.removeAll();
        lblResultsCount.setText(currentMatchResults.size() + " ride" + (currentMatchResults.size() == 1 ? "" : "s"));

        if (currentMatchResults.isEmpty()) {
            ridesListPanel.add(UIUtils.createEmptyState("🛣️", "No matching rides found",
                    "Try clearing filters or clicking 'Show All' to see all scheduled campus rides."));
        } else {
            for (RideMatchResult match : currentMatchResults) {
                ridesListPanel.add(createRideCard(match));
                ridesListPanel.add(Box.createVerticalStrut(10));
            }
        }
        ridesListPanel.revalidate();
        ridesListPanel.repaint();
    }

    private JPanel createRideCard(RideMatchResult match) {
        Ride r = match.getRide();
        JPanel card = UIUtils.createHoverCard(UIUtils.ACCENT_TEAL);
        card.setLayout(new BorderLayout(16, 0));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));

        // Left: Route & Driver info
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        String vIcon = "BIKE".equalsIgnoreCase(r.getVehicleType()) ? "🏍️" : "🚗";
        JLabel routeLbl = new JLabel(vIcon + "  " + r.getSourceLocation() + "  →  " + r.getDestinationLocation());
        routeLbl.setFont(UIUtils.FONT_HEADER);
        routeLbl.setForeground(UIUtils.PRIMARY_NAVY);
        topRow.add(routeLbl);

        if (r.getViaWaypoints() != null && !r.getViaWaypoints().isBlank()) {
            topRow.add(UIUtils.createPillBadge("Via: " + r.getViaWaypoints(), UIUtils.BG_SECTION, UIUtils.TEXT_MUTED));
        }
        topRow.add(UIUtils.createPillBadge(Math.round(match.getCompatibilityScore()) + "% Match", UIUtils.STATUS_SUCCESS_BG, UIUtils.STATUS_SUCCESS_FG));
        if (r.isWomenOnly()) {
            topRow.add(UIUtils.createPillBadge("🚺 Women-Only", new Color(252, 231, 243), new Color(157, 23, 77)));
        }

        String depTime = r.getDepartureTime() != null
                ? UIUtils.formatIndianDateTime(r.getDepartureTime()) : "Scheduled";
        JLabel metaLbl = new JLabel("🕒 " + depTime + "   •   🚙 " + nvl(r.getVehicleModel(), r.getVehicleType())
                + " (" + nvl(r.getLicensePlate(), "Campus") + ")   •   📏 " + String.format("%.1f km", r.getDistanceKm()));
        metaLbl.setFont(UIUtils.FONT_SMALL);
        metaLbl.setForeground(UIUtils.TEXT_MUTED);
        metaLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel driverRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        driverRow.setOpaque(false);
        driverRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        driverRow.add(UIUtils.createAvatar(nvl(r.getDriverName(), "Driver"), UIUtils.ACCENT_TEAL, 26));
        JLabel drvLbl = new JLabel(nvl(r.getDriverName(), "Driver") + "  •  ★ " + String.format("%.1f", r.getDriverTrustScore()));
        drvLbl.setFont(UIUtils.FONT_BOLD);
        drvLbl.setForeground(UIUtils.TEXT_DARK);
        driverRow.add(drvLbl);
        driverRow.add(UIUtils.createPillBadge(r.getAvailableSeats() + " / " + r.getTotalSeats() + " seats left",
                UIUtils.STATUS_INFO_BG, UIUtils.STATUS_INFO_FG));

        left.add(topRow);
        left.add(Box.createVerticalStrut(6));
        left.add(metaLbl);
        left.add(Box.createVerticalStrut(6));
        left.add(driverRow);

        // Right: Price + Book Button
        JPanel right = new JPanel(new GridLayout(2, 1, 0, 8));
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(150, 0));

        JLabel priceLbl = new JLabel("₹" + String.format("%.0f", r.getCostPerSeat()) + " / seat", SwingConstants.RIGHT);
        priceLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        priceLbl.setForeground(UIUtils.ACCENT_GREEN.darker());

        JButton btnBook = UIUtils.createPrimaryButton("Book Seat →");
        btnBook.addActionListener(e -> openBookDialog(r));

        right.add(priceLbl);
        right.add(btnBook);

        card.add(left, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);
        return card;
    }

    private void openBookDialog(Ride r) {
        JDialog dlg = new JDialog(mainApp, "Book Seat & Route Map — " + r.getSourceLocation() + " → " + r.getDestinationLocation(), true);
        dlg.setSize(600, 620);
        dlg.setLocationRelativeTo(mainApp);
        dlg.setLayout(new BorderLayout());

        RideMapPanel mapPanel = new RideMapPanel(
                r.getSourceLocation(), r.getViaWaypoints(), r.getDestinationLocation(),
                false, "BIKE".equalsIgnoreCase(r.getVehicleType()));
        mapPanel.setBorder(new EmptyBorder(12, 16, 4, 16));
        dlg.add(mapPanel, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(18, 22, 14, 22));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField fPickup = new JTextField(txtPickup.getText().isBlank() ? r.getSourceLocation() : txtPickup.getText().trim());
        JTextField fDrop = new JTextField(txtDrop.getText().isBlank() ? r.getDestinationLocation() : txtDrop.getText().trim());
        JSpinner spinSeats = new JSpinner(new SpinnerNumberModel(1, 1, Math.max(1, r.getAvailableSeats()), 1));
        JLabel lblTotal = new JLabel("Total Fare: ₹" + String.format("%.2f", r.getCostPerSeat()));
        lblTotal.setFont(UIUtils.FONT_HEADER);
        lblTotal.setForeground(UIUtils.ACCENT_GREEN.darker());

        spinSeats.addChangeListener(e -> {
            int s = (int) spinSeats.getValue();
            lblTotal.setText("Total Fare: ₹" + String.format("%.2f", r.getCostPerSeat() * s));
        });

        gbc.gridx = 0; gbc.gridy = 0; form.add(UIUtils.createFieldLabel("Pickup Point"), gbc);
        gbc.gridy = 1; form.add(fPickup, gbc);
        gbc.gridy = 2; form.add(UIUtils.createFieldLabel("Drop Point"), gbc);
        gbc.gridy = 3; form.add(fDrop, gbc);
        gbc.gridy = 4; form.add(UIUtils.createFieldLabel("Seats Requested"), gbc);
        gbc.gridy = 5; form.add(spinSeats, gbc);
        gbc.gridy = 6; form.add(lblTotal, gbc);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(UIUtils.BG_LIGHT);
        JButton btnCancel = UIUtils.createOutlinedButton("Cancel", UIUtils.CARD_BORDER, UIUtils.TEXT_DARK);
        JButton btnConfirm = UIUtils.createSuccessButton("Confirm Booking");
        btnCancel.addActionListener(e -> dlg.dispose());
        btnConfirm.addActionListener(e -> {
            try {
                int seats = (int) spinSeats.getValue();
                bookingService.requestBooking(r.getRideId(), passenger.getUserId(), seats,
                        fPickup.getText().trim(), fDrop.getText().trim());
                dlg.dispose();
                UIUtils.showToast(mainApp, "Booking request sent to " + nvl(r.getDriverName(), "driver") + "!", true);
                loadAllAvailableRides();
                refreshBookings();
            } catch (BookingException | SQLException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Booking Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        footer.add(btnCancel);
        footer.add(btnConfirm);

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ─── View 2: My Bookings ─────────────────────────────────────────────────
    private JPanel buildMyBookingsView() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        hdr.add(UIUtils.createSectionHeader("My Bookings & Trips", "Track status, pay fare, rate drivers, or manage requests"), BorderLayout.WEST);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        filters.setOpaque(false);
        for (String f : new String[]{"ALL", "PENDING", "ACCEPTED", "COMPLETED"}) {
            JButton b = UIUtils.createOutlinedButton(f, UIUtils.CARD_BORDER, UIUtils.TEXT_DARK);
            b.addActionListener(e -> {
                bookingFilter = f;
                renderBookingsList();
            });
            filters.add(b);
        }
        lblBookingsCount = UIUtils.createPillBadge("0", UIUtils.STATUS_INFO_BG, UIUtils.STATUS_INFO_FG);
        filters.add(lblBookingsCount);
        hdr.add(filters, BorderLayout.EAST);

        bookingsListPanel = new JPanel();
        bookingsListPanel.setLayout(new BoxLayout(bookingsListPanel, BoxLayout.Y_AXIS));
        bookingsListPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(bookingsListPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(hdr, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void refreshBookings() {
        if (!refreshingBookings.compareAndSet(false, true)) return;

        AppExecutor.supplyAsync(
                () -> {
                    List<Booking> bookings = bookingService.getPassengerBookings(passenger.getUserId());
                    Set<Integer> paid = new HashSet<>();
                    double spent = 0;
                    double co2 = 0;
                    for (Booking b : bookings) {
                        if ("ACCEPTED".equalsIgnoreCase(b.getStatus()) || "COMPLETED".equalsIgnoreCase(b.getStatus())) {
                            spent += b.getFareAmount();
                        }
                        if ("COMPLETED".equalsIgnoreCase(b.getStatus())) {
                            co2 += b.getDistanceKm() * 0.12;
                        }
                        try {
                            Payment p = paymentDAO.getPaymentByBookingId(b.getBookingId());
                            if (p != null && "PAID".equalsIgnoreCase(p.getPaymentStatus())) {
                                paid.add(b.getBookingId());
                            }
                        } catch (SQLException ignored) {}
                    }
                    return new Object[]{bookings, paid, spent, co2};
                },
                data -> {
                    try {
                        @SuppressWarnings("unchecked")
                        List<Booking> bookings = (List<Booking>) data[0];
                        @SuppressWarnings("unchecked")
                        Set<Integer> paid = (Set<Integer>) data[1];
                        double spent = (Double) data[2];
                        double co2 = (Double) data[3];

                        currentBookings = bookings;
                        paidBookings.clear();
                        paidBookings.addAll(paid);

                        lblStatBookings.setText(String.valueOf(currentBookings.size()));
                        lblStatSpent.setText("₹" + String.format("%.0f", spent));
                        lblStatCo2.setText(String.format("%.1f kg", co2));
                        renderBookingsList();
                    } finally {
                        refreshingBookings.set(false);
                    }
                },
                ignored -> refreshingBookings.set(false)
        );
    }

    private void renderBookingsList() {
        bookingsListPanel.removeAll();
        List<Booking> filtered = new ArrayList<>();
        for (Booking b : currentBookings) {
            if ("ALL".equals(bookingFilter) || bookingFilter.equalsIgnoreCase(b.getStatus())) {
                filtered.add(b);
            }
        }
        lblBookingsCount.setText(filtered.size() + " shown");

        if (filtered.isEmpty()) {
            bookingsListPanel.add(UIUtils.createEmptyState("🎫", "No bookings in this view",
                    "Search for a ride in 'Find Rides' to book your next campus trip."));
        } else {
            for (Booking b : filtered) {
                bookingsListPanel.add(createBookingCard(b));
                bookingsListPanel.add(Box.createVerticalStrut(10));
            }
        }
        bookingsListPanel.revalidate();
        bookingsListPanel.repaint();
    }

    private JPanel createBookingCard(Booking b) {
        JPanel card = UIUtils.createCardPanel(14);
        card.setLayout(new BorderLayout(16, 0));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("#" + b.getBookingId() + "  •  " + nvl(b.getRideSource(), "") + " → " + nvl(b.getRideDestination(), ""));
        title.setFont(UIUtils.FONT_HEADER);
        title.setForeground(UIUtils.PRIMARY_NAVY);
        top.add(title);
        top.add(UIUtils.createStatusBadge(b.getStatus()));
        if (paidBookings.contains(b.getBookingId())) {
            top.add(UIUtils.createPillBadge("PAID ✓", UIUtils.STATUS_SUCCESS_BG, UIUtils.STATUS_SUCCESS_FG));
        }

        JLabel routeInfo = new JLabel("Pickup: " + b.getPickupPoint() + "   →   Drop: " + b.getDropPoint()
                + "   •   Seats: " + b.getSeatsRequested() + "   •   Fare: ₹" + String.format("%.0f", b.getFareAmount()));
        routeInfo.setFont(UIUtils.FONT_SMALL);
        routeInfo.setForeground(UIUtils.TEXT_MUTED);
        routeInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        String driverContact = ("ACCEPTED".equalsIgnoreCase(b.getStatus()) || "COMPLETED".equalsIgnoreCase(b.getStatus()))
                ? "📞 " + nvl(b.getDriverPhone(), "N/A") : "Contact revealed after driver accepts";
        JLabel drvInfo = new JLabel("Driver: " + nvl(b.getDriverName(), "Driver") + "   •   " + driverContact
                + "   •   Vehicle: " + nvl(b.getVehicleModel(), "Car") + " (" + nvl(b.getVehiclePlate(), "") + ")");
        drvInfo.setFont(UIUtils.FONT_SMALL);
        drvInfo.setForeground(UIUtils.TEXT_DARK);
        drvInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(top);
        left.add(Box.createVerticalStrut(6));
        left.add(routeInfo);
        left.add(Box.createVerticalStrut(4));
        left.add(drvInfo);

        // Action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 18));
        actions.setOpaque(false);

        String st = b.getStatus() != null ? b.getStatus().toUpperCase() : "";
        if ("ACCEPTED".equals(st) || "PENDING".equals(st)) {
            JButton btnTrack = UIUtils.createVioletButton("📍 Track Live");
            btnTrack.addActionListener(e -> openLiveTrackingDialog(b));
            actions.add(btnTrack);
        }
        if (("ACCEPTED".equals(st) || "COMPLETED".equals(st)) && !paidBookings.contains(b.getBookingId())) {
            JButton btnPay = UIUtils.createSuccessButton("💳 Pay ₹" + String.format("%.0f", b.getFareAmount()));
            btnPay.addActionListener(e -> openPaymentDialog(b));
            actions.add(btnPay);
        }
        if ("COMPLETED".equals(st)) {
            JButton btnRate = UIUtils.createAmberButton("⭐ Rate");
            btnRate.addActionListener(e -> openReviewDialog(b));
            actions.add(btnRate);
        }
        if ("PENDING".equals(st) || "ACCEPTED".equals(st)) {
            JButton btnCancel = UIUtils.createDangerButton("Cancel");
            btnCancel.addActionListener(e -> {
                try {
                    bookingService.cancelBooking(b.getBookingId());
                    UIUtils.showToast(mainApp, "Booking #" + b.getBookingId() + " cancelled", true);
                    refreshBookings();
                    loadAllAvailableRides();
                } catch (SQLException ex) {
                    UIUtils.showToast(mainApp, ex.getMessage(), false);
                }
            });
            actions.add(btnCancel);
        }
        JButton btnReport = UIUtils.createOutlinedButton("🛡️", UIUtils.CARD_BORDER, UIUtils.TEXT_MUTED);
        btnReport.setToolTipText("Report a safety or ride issue");
        btnReport.addActionListener(e -> openComplaintDialog(b));
        actions.add(btnReport);

        card.add(left, BorderLayout.CENTER);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private void openLiveTrackingDialog(Booking b) {
        JDialog dlg = new JDialog(mainApp, "3D Live Ride Tracking — Booking #" + b.getBookingId(), true);
        dlg.setSize(740, 590);
        dlg.setLocationRelativeTo(mainApp);
        dlg.setLayout(new BorderLayout(0, 0));

        String src = nvl(b.getRideSource(), b.getPickupPoint());
        String dst = nvl(b.getRideDestination(), b.getDropPoint());
        RideMapPanel map = new RideMapPanel(src, b.getPickupPoint() + ", " + b.getDropPoint(), dst, true, false);

        // Uber-style 4-step Ride Flow Stepper
        JPanel stepper = new JPanel(new GridLayout(1, 4, 8, 0));
        stepper.setBackground(UIUtils.PRIMARY_DARK);
        stepper.setBorder(new EmptyBorder(10, 16, 10, 16));
        JLabel s1 = UIUtils.createPillBadge("1. Confirmed ✓", UIUtils.STATUS_SUCCESS_BG, UIUtils.STATUS_SUCCESS_FG);
        JLabel s2 = UIUtils.createPillBadge("2. Pickup Done", UIUtils.STATUS_INFO_BG, UIUtils.STATUS_INFO_FG);
        JLabel s3 = UIUtils.createPillBadge("3. Travelling Live", UIUtils.ACCENT_TEAL, Color.WHITE);
        JLabel s4 = UIUtils.createPillBadge("4. Arrival", UIUtils.BG_SECTION, UIUtils.TEXT_MUTED);
        stepper.add(s1); stepper.add(s2); stepper.add(s3); stepper.add(s4);

        JPanel infoBar = new JPanel(new BorderLayout(12, 8));
        infoBar.setBackground(Color.WHITE);
        infoBar.setBorder(new EmptyBorder(12, 18, 14, 18));

        JLabel lblRoute = new JLabel("🚗  " + src + " → " + dst + "   •   Driver: " + nvl(b.getDriverName(), "Driver")
                + " (" + nvl(b.getDriverPhone(), "N/A") + ")");
        lblRoute.setFont(UIUtils.FONT_BOLD);
        JLabel lblEta = new JLabel("📍 " + map.getCurrentPositionSummary());
        lblEta.setFont(UIUtils.FONT_SMALL);
        lblEta.setForeground(UIUtils.ACCENT_TEAL.darker());

        Timer etaTimer = new Timer(400, e -> {
            double prog = map.getProgress();
            int pct = (int) Math.round(prog * 100);
            int minsLeft = Math.max(1, (int) Math.round((1.0 - prog) * 22));
            lblEta.setText("📍 " + map.getCurrentPositionSummary() + "   •   " + pct + "%   •   ETA: " + minsLeft + " min");
            if (prog > 0.92) {
                s4.setText("4. Arriving Now!");
                s4.setForeground(UIUtils.STATUS_SUCCESS_FG);
            }
        });
        etaTimer.start();
        dlg.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) { etaTimer.stop(); }
        });

        JPanel textCol = new JPanel(new GridLayout(2, 1, 0, 2));
        textCol.setOpaque(false);
        textCol.add(lblRoute);
        textCol.add(lblEta);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btns.setOpaque(false);
        JButton btnCallDriver = UIUtils.createOutlinedButton("📞 Driver", UIUtils.ACCENT_TEAL, UIUtils.ACCENT_TEAL);
        btnCallDriver.addActionListener(e -> initiateEmergencyCall("Driver (" + nvl(b.getDriverName(), "Driver") + ")", nvl(b.getDriverPhone(), "9811122233"), map.getCurrentPositionSummary()));

        JButton btnCallPolice = UIUtils.createAmberButton("🚔 Police 112");
        btnCallPolice.addActionListener(e -> initiateEmergencyCall("Police Emergency", "112", map.getCurrentPositionSummary()));

        JButton btnCallFamily = UIUtils.createVioletButton("👨‍👩‍👧 Family");
        btnCallFamily.addActionListener(e -> initiateEmergencyCall("Family Contact", nvl(passenger.getEmergencyContact(), "1091"), map.getCurrentPositionSummary()));

        JButton btnSos = UIUtils.createDangerButton("🆘 SOS");
        btnSos.addActionListener(e -> openWomenSafetySosDialog(b.getRideId(), map.getCurrentPositionSummary()));

        btns.add(btnCallDriver);
        btns.add(btnCallPolice);
        btns.add(btnCallFamily);
        btns.add(btnSos);

        infoBar.add(textCol, BorderLayout.NORTH);
        infoBar.add(btns, BorderLayout.SOUTH);

        dlg.add(stepper, BorderLayout.NORTH);
        dlg.add(map, BorderLayout.CENTER);
        dlg.add(infoBar, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void openWomenSafetySosDialog(Integer rideId, String defaultLocation) {
        JDialog dlg = new JDialog(mainApp, "🆘 Women Safety & Emergency Calling Center", true);
        dlg.setSize(520, 420);
        dlg.setLocationRelativeTo(mainApp);
        dlg.setLayout(new BorderLayout(0, 12));

        JPanel body = new JPanel();
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(18, 22, 16, 22));
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Women Safety & Quick Emergency Dialer");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.ACCENT_ROSE.darker());
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Call Police, Women Helpline, or Family immediately & share your live route.");
        sub.setFont(UIUtils.FONT_SMALL);
        sub.setForeground(UIUtils.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtFamily = new JTextField(nvl(passenger.getEmergencyContact(), "1091"));
        txtFamily.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        JButton btnSaveFamily = UIUtils.createOutlinedButton("Save Contact", UIUtils.ACCENT_TEAL, UIUtils.ACCENT_TEAL);
        btnSaveFamily.addActionListener(e -> {
            String num = txtFamily.getText().trim();
            if (!num.isEmpty()) {
                passenger.setEmergencyContact(num);
                try {
                    com.vaygo.database.DBConnection.executeUpdate(
                            "UPDATE users SET emergency_contact = ? WHERE user_id = ?", num, passenger.getUserId());
                    UIUtils.showToast(mainApp, "Family emergency number saved!", true);
                } catch (SQLException ex) {
                    UIUtils.showToast(mainApp, ex.getMessage(), false);
                }
            }
        });

        JPanel famRow = new JPanel(new BorderLayout(8, 0));
        famRow.setOpaque(false);
        famRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        famRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        famRow.add(txtFamily, BorderLayout.CENTER);
        famRow.add(btnSaveFamily, BorderLayout.EAST);

        JTextField txtLoc = new JTextField(defaultLocation);
        txtLoc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtLoc.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 4 Quick Call Buttons
        JPanel callGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        callGrid.setOpaque(false);
        callGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        callGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton bPolice = UIUtils.createDangerButton("🚔 Call Police (112)");
        bPolice.addActionListener(e -> initiateEmergencyCall("Police Control Room", "112", txtLoc.getText().trim()));

        JButton bWomen = UIUtils.createVioletButton("🚺 Women Helpline (1091)");
        bWomen.addActionListener(e -> initiateEmergencyCall("National Women Helpline", "1091", txtLoc.getText().trim()));

        JButton bFamily = UIUtils.createPrimaryButton("👨‍👩‍👧 Call Family");
        bFamily.addActionListener(e -> initiateEmergencyCall("Family Emergency Contact", txtFamily.getText().trim(), txtLoc.getText().trim()));

        JButton bCampus = UIUtils.createSecondaryButton("🛡️ Campus Security");
        bCampus.addActionListener(e -> initiateEmergencyCall("Chitkara Campus Security", "1800-121-0000", txtLoc.getText().trim()));

        callGrid.add(bPolice);
        callGrid.add(bWomen);
        callGrid.add(bFamily);
        callGrid.add(bCampus);

        body.add(title);
        body.add(Box.createVerticalStrut(4));
        body.add(sub);
        body.add(Box.createVerticalStrut(14));
        body.add(UIUtils.createFieldLabel("Family / Guardian Phone Number"));
        body.add(Box.createVerticalStrut(4));
        body.add(famRow);
        body.add(Box.createVerticalStrut(12));
        body.add(UIUtils.createFieldLabel("Your Current Location / Checkpoint"));
        body.add(Box.createVerticalStrut(4));
        body.add(txtLoc);
        body.add(Box.createVerticalStrut(16));
        body.add(callGrid);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(UIUtils.BG_LIGHT);
        JButton btnClose = UIUtils.createOutlinedButton("Close", UIUtils.CARD_BORDER, UIUtils.TEXT_DARK);
        btnClose.addActionListener(e -> dlg.dispose());
        JButton btnSendSos = UIUtils.createDangerButton("🆘 Dispatch SOS Alert to Admin");
        btnSendSos.addActionListener(e -> {
            try {
                safetyDAO.triggerSosAlert(passenger.getUserId(), rideId, txtLoc.getText().trim());
                UIUtils.showToast(mainApp, "🆘 Live SOS Alert sent to Campus Admin & Security!", false);
                dlg.dispose();
            } catch (SQLException ex) {
                UIUtils.showToast(mainApp, "SOS error: " + ex.getMessage(), false);
            }
        });
        footer.add(btnClose);
        footer.add(btnSendSos);

        dlg.add(body, BorderLayout.CENTER);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void initiateEmergencyCall(String contactName, String phoneNumber, String location) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new java.net.URI("tel:" + phoneNumber.replaceAll("\\s+", "")));
            }
        } catch (Exception ignored) {}

        // Interactive live call screen
        JDialog callDlg = new JDialog(mainApp, "Calling " + contactName, true);
        callDlg.setSize(340, 260);
        callDlg.setLocationRelativeTo(mainApp);
        callDlg.setLayout(new BorderLayout());

        JPanel p = new JPanel();
        p.setBackground(UIUtils.PRIMARY_DARK);
        p.setBorder(new EmptyBorder(24, 20, 20, 20));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel ico = new JLabel("📞", SwingConstants.CENTER);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        ico.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nameLbl = new JLabel(contactName);
        nameLbl.setFont(UIUtils.FONT_HEADER);
        nameLbl.setForeground(Color.WHITE);
        nameLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel numLbl = new JLabel(phoneNumber);
        numLbl.setFont(UIUtils.FONT_REGULAR);
        numLbl.setForeground(new Color(103, 232, 249));
        numLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel statusLbl = new JLabel("Dialing... Sharing GPS: " + location);
        statusLbl.setFont(UIUtils.FONT_BADGE);
        statusLbl.setForeground(new Color(148, 163, 184));
        statusLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        final int[] secs = {0};
        Timer callTimer = new Timer(1000, e -> {
            secs[0]++;
            statusLbl.setText(String.format("Connected  %02d:%02d  •  Live GPS Shared", secs[0] / 60, secs[0] % 60));
            statusLbl.setForeground(new Color(110, 231, 183));
        });
        callTimer.start();

        JButton btnEnd = UIUtils.createDangerButton("End Call");
        btnEnd.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnEnd.addActionListener(e -> {
            callTimer.stop();
            callDlg.dispose();
        });

        p.add(ico);
        p.add(Box.createVerticalStrut(10));
        p.add(nameLbl);
        p.add(Box.createVerticalStrut(4));
        p.add(numLbl);
        p.add(Box.createVerticalStrut(10));
        p.add(statusLbl);
        p.add(Box.createVerticalStrut(20));
        p.add(btnEnd);

        callDlg.add(p, BorderLayout.CENTER);
        callDlg.setVisible(true);
    }

    private void openPaymentDialog(Booking b) {
        String[] methods = {"UPI (GPay / PhonePe)", "Cash to Driver"};
        int choice = JOptionPane.showOptionDialog(mainApp,
                "Complete fare payment of ₹" + String.format("%.2f", b.getFareAmount()) + " for Booking #" + b.getBookingId(),
                "VAYGO Payment", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, methods, methods[0]);
        if (choice < 0) return;
        String method = choice == 0 ? "UPI" : "CASH";
        String txnRef = "TXN-VAYGO-" + b.getBookingId() + "-" + (System.currentTimeMillis() % 100000);
        try {
            Payment existing = paymentDAO.getPaymentByBookingId(b.getBookingId());
            if (existing != null) {
                paymentDAO.updatePaymentStatus(existing.getPaymentId(), "PAID", txnRef);
            } else {
                Payment p = "CASH".equals(method) ? new CashPayment() : new UPIPayment();
                p.setBookingId(b.getBookingId());
                p.setAmount(b.getFareAmount());
                p.setPaymentMethod(method);
                p.setPaymentStatus("PAID");
                p.setTransactionRef(txnRef);
                paymentDAO.recordPayment(p);
            }
            UIUtils.showToast(mainApp, "Payment successful! Ref: " + txnRef, true);
            refreshBookings();
        } catch (SQLException ex) {
            UIUtils.showToast(mainApp, "Payment error: " + ex.getMessage(), false);
        }
    }

    private void openReviewDialog(Booking b) {
        JPanel p = new JPanel(new GridLayout(4, 1, 6, 6));
        JComboBox<Integer> stars = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        JTextField comment = UIUtils.createTextField("How was the ride?");
        p.add(UIUtils.createFieldLabel("Rating (1-5 Stars)"));
        p.add(stars);
        p.add(UIUtils.createFieldLabel("Comment"));
        p.add(comment);

        if (JOptionPane.showConfirmDialog(mainApp, p, "Rate " + nvl(b.getDriverName(), "Driver"),
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Ride ride = rideService.getRideById(b.getRideId());
                if (ride != null) {
                    Review rev = new Review(0, b.getRideId(), passenger.getUserId(), ride.getDriverId(),
                            (int) stars.getSelectedItem(), comment.getText().trim());
                    reviewDAO.addReview(rev);
                    UIUtils.showToast(mainApp, "Thank you for rating!", true);
                }
            } catch (SQLException | RideNotFoundException ex) {
                UIUtils.showToast(mainApp, "Review error: " + ex.getMessage(), false);
            }
        }
    }

    private void openComplaintDialog(Booking b) {
        JPanel p = new JPanel(new GridLayout(4, 1, 6, 6));
        JTextField subject = UIUtils.createTextField("e.g. Late arrival / Route issue");
        JTextField desc = UIUtils.createTextField("Describe what happened...");
        p.add(UIUtils.createFieldLabel("Subject"));
        p.add(subject);
        p.add(UIUtils.createFieldLabel("Details"));
        p.add(desc);

        if (JOptionPane.showConfirmDialog(mainApp, p, "Report Safety Issue",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION && !subject.getText().isBlank()) {
            try {
                Ride ride = rideService.getRideById(b.getRideId());
                int accusedId = ride != null ? ride.getDriverId() : passenger.getUserId();
                Complaint c = new Complaint(0, passenger.getUserId(), accusedId, b.getRideId(),
                        subject.getText().trim(), desc.getText().trim(), "OPEN", null);
                complaintDAO.fileComplaint(c);
                UIUtils.showToast(mainApp, "Safety report submitted to Campus Admin.", true);
            } catch (SQLException | RideNotFoundException ex) {
                UIUtils.showToast(mainApp, "Could not file report: " + ex.getMessage(), false);
            }
        }
    }

    // ─── View 3: Eco Impact ──────────────────────────────────────────────────
    private JPanel buildEcoView() {
        ecoPanelContainer = new JPanel(new BorderLayout());
        ecoPanelContainer.setOpaque(false);
        updateEcoView();
        return ecoPanelContainer;
    }

    private void updateEcoView() {
        if (ecoPanelContainer == null) return;
        ecoPanelContainer.removeAll();

        double co2 = 0;
        int completed = 0;
        for (Booking b : currentBookings) {
            if ("COMPLETED".equalsIgnoreCase(b.getStatus())) {
                completed++;
                co2 += b.getDistanceKm() * 0.12;
            }
        }
        int trees = (int) Math.max(0, Math.round(co2 / 21.0));

        JPanel card = UIUtils.createCardPanel(16);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(32, 36, 32, 36));

        JLabel title = new JLabel("🌿  Your Campus Eco Impact");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.PRIMARY_NAVY);

        JLabel sub = new JLabel("Every shared ride removes a solo vehicle from Chandigarh–Rajpura highways.");
        sub.setFont(UIUtils.FONT_REGULAR);
        sub.setForeground(UIUtils.TEXT_MUTED);

        JPanel grid = new JPanel(new GridLayout(1, 3, 16, 0));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        grid.add(UIUtils.createStatCard("🌍", String.format("%.2f kg", co2), "Total CO₂ Prevented", UIUtils.ACCENT_GREEN));
        grid.add(UIUtils.createStatCard("🌳", String.valueOf(trees), "Equivalent Trees / Year", UIUtils.ACCENT_TEAL));
        grid.add(UIUtils.createStatCard("🚗", String.valueOf(completed), "Shared Trips Completed", UIUtils.ACCENT_VIOLET));

        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(sub);
        card.add(Box.createVerticalStrut(24));
        card.add(grid);

        ecoPanelContainer.add(card, BorderLayout.NORTH);
        ecoPanelContainer.revalidate();
        ecoPanelContainer.repaint();
    }

    private String nvl(String s, String def) {
        return (s != null && !s.isBlank()) ? s : def;
    }
}
